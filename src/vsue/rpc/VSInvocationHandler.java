package vsue.rpc;
import vsue.rmi.VSConnection;
import vsue.rmi.VSObjectConnection;

import java.io.IOException;
import java.io.Serializable;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.Socket;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.logging.Logger;

public class VSInvocationHandler implements InvocationHandler, Serializable {
    private final VSRemoteReference reference;
    private Socket socket;
    private VSObjectConnection objectConnection;
    private final long TIMEOUT = 1000;
    private final int MAX_ATTEMPT = 10;


    public VSInvocationHandler(VSRemoteReference remoteReference){
        reference = remoteReference;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        Logger logger = Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);
        logger.info("[Proxy] Methode: " + method.getName());
        if(args != null) {
            System.out.println("[Proxy] Args: " + args.length);
            // If args[i] is in the proxy map of the RemoteManager, swap it for the proxy
            for(int i = 0; i < args.length; i++) {
                args[i] = VSRemoteObjectManager.getInstance().checkForProxy(args[i]);
            }
        }

        try {
            startConnection();
        } catch (IOException e) {
            throw new RemoteException(e.getMessage());
        }
        Object[] result = null;
        UUID responseCallID;
        int responseSeqNr;
        UUID callID = UUID.randomUUID();

        // Own Callable for waiting for response
        ExecutorService service = Executors.newSingleThreadExecutor();
        ResponseHandler responseHandler = null;

        for(int currentSeqNr = 0; currentSeqNr < MAX_ATTEMPT; currentSeqNr++) { // Loop index is simultaneously sequence number
            responseHandler = new ResponseHandler(objectConnection, callID, currentSeqNr); // TODO: Terminate Thread after iteration
            logger.info("try sending stuff");

            /* Send reference to object on server, method identifier and args and semantic IDs as one packet for atomicity */
            ArrayList<Object> packet = new ArrayList<>(Arrays.asList(reference, method.toGenericString(), args, callID, currentSeqNr));
            objectConnection.sendObject(packet);
            Future<Object[]> futureResult = service.submit(responseHandler);

            /* Try to get result from future inside of timeout, if timeout expires (first catch) either try again or throw exception,
            * if result is received (is correct because responseHandler checks for this) only then the loop is left */
            try {
                logger.info("wait to receive results");
                result = futureResult.get(TIMEOUT, TimeUnit.MILLISECONDS); // If the Future doesn't yield result inside Timeout, continue with loop
                break; // Only reached if result received successfully
            } catch (TimeoutException te) {
                service.shutdownNow(); // TODO: Look if this is right method
                if(currentSeqNr < MAX_ATTEMPT - 1) {
                    logger.info("Timeout, try sending again");
                    continue;
                } else {
                    objectConnection.close();
                    throw new RemoteException("Last attempt unsuccessful, cancel remote call.");
                }
            } catch (Exception e){
                service.shutdownNow(); // TODO: Look if this is right method
                objectConnection.close();
                throw new RemoteException(e.getMessage());
            }
        }
        service.shutdownNow(); // TODO: Look if this is right method
        objectConnection.close(); // (2.1 (4))
        logger.info("finished");

        if (result != null && result[0] instanceof Throwable)
            throw (Throwable) result[0];

        return result;
    }


    // Establish connection to server (2.1 (1))
    //Note: establishing connection for every invoke is very costly for multiple 'messages' along this connection e.g. startConnection in first invoke, synchronisation
    public void startConnection() throws IOException{
        // Connect to the server
        socket = new Socket(reference.getHost(), reference.getPort());

        // Wrap the VSConnection in a VSObjectConnection
        VSConnection connection = new VSConnection(socket);
        objectConnection = new VSObjectConnection(connection);
    }


    private static class ResponseHandler implements Callable<Object[]> {

        private VSObjectConnection objectConnection;
        private UUID currentCallID;
        private int currentSeqNr;


        public ResponseHandler(VSObjectConnection objConnection, UUID callID, int currSeqNr) {
            objectConnection = objConnection;
            currentCallID = callID;
            currentSeqNr = currSeqNr;
        }

        /* Method receives ArrayList with result and ID numbers, checks if those match with the current ID numbers
        * if yes: return the result value
        * if not: try again indefinitely (eventually stopped by Timeout from call to Future) */
        @Override
        public Object[] call() throws Exception {
            // TODO: Handle Exceptions
            Object object = objectConnection.receiveObject();
            if(object instanceof InvocationTargetException)
                throw new RemoteException("Invocation Failed, the desired auction probably doesn't exist");
            ArrayList<Object> returnPacket = (ArrayList<Object>) object;
            Object response = returnPacket.get(0);
            Object responseCallID = returnPacket.get(1);
            Object responseSeqNr = returnPacket.get(2);

            while(!(responseCallID.equals(currentCallID) && (int) responseSeqNr == currentSeqNr)){
                returnPacket = (ArrayList<Object>) objectConnection.receiveObject();
                response = returnPacket.get(0);
                responseCallID = returnPacket.get(1);
                responseSeqNr = returnPacket.get(2);
            }

            return new Object[]{response};
        }
    }
}

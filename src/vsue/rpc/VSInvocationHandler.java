package vsue.rpc;
import vsue.rmi.VSConnection;
import vsue.rmi.VSObjectConnection;

import java.io.IOException;
import java.io.Serializable;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.net.Socket;
import java.util.logging.Logger;

public class VSInvocationHandler implements InvocationHandler, Serializable {
    private final VSRemoteReference reference;
    private Socket socket;
    VSObjectConnection objectConnection;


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
            e.printStackTrace();
        }

        logger.info("start sending stuff");
        // Send reference to object on server (2.1 (2)),
        //TODO: Use RemoteException to signal misbehaviour to client related to remote execution
        objectConnection.sendObject(reference);
        // Send method information to identify method
        objectConnection.sendObject(method.toGenericString());
        objectConnection.sendObject(method.getReturnType());
        objectConnection.sendObject(args);
        // TODO: Additionally, send request ID and number of this attempt to identify request for error semantic

        logger.info("wait to receive results");
        // Get function return value (2.1 (3))
        Object response = objectConnection.receiveObject();
        objectConnection.close(); // (2.1 (4))

        logger.info("finished");

        if (response instanceof Throwable) {
            throw (Throwable) response;
        }

        return response;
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
}


package vsue.rmi;

import vsue.rpc.VSRemoteObjectManager;
import vsue.rpc.VSRemoteReference;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.io.Serializable;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.UUID;
import java.util.logging.Logger;

public class VSServer {
    private final ServerSocket serverSocket;

    public VSServer(int port) throws IOException {
        serverSocket = new ServerSocket(port);
    }

    public void start() {
        new Thread(() -> {
            InetAddress localHost;
            try {
                localHost = InetAddress.getLocalHost();
            } catch(UnknownHostException e){
                System.err.println("Error: UnknownHostException");
                e.printStackTrace();
                return;
            }
            // Initialize the RemoteObjectManager with address and port
            VSRemoteObjectManager.initSingleton(
                    localHost.getHostAddress(),
                    serverSocket.getLocalPort()
            );
            while (true) {
                try {
                    // Accept incoming connections
                    Socket socket = serverSocket.accept();

                    // Spawn a new thread to handle the connection
                    new Thread(new ConnectionHandler(socket)).start();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }).start();
        try {
            Thread.sleep(200); //TODO: So that other thread has enough time to initialize RemoteObjectManager, improve
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    private static class ConnectionHandler implements Runnable {
        private final Socket socket;
        private VSObjectConnection objectConnection;
        private final Logger logger = Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);

        public ConnectionHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                // Wrap the VSConnection in a VSObjectConnection
                VSConnection connection = new VSConnection(socket);
                objectConnection = new VSObjectConnection(connection);

                logger.info("start receiving objects");

                ArrayList<Object> packet = (ArrayList<Object>) objectConnection.receiveObject();
                VSRemoteReference reference = (VSRemoteReference) packet.remove(0);
                handleRemoteInvocation(reference, packet);

                objectConnection.close();

            } catch (IOException | ClassNotFoundException e) {
                System.out.println(e.getMessage());
            }
        }

        private void handleRemoteInvocation(VSRemoteReference remoteReference, ArrayList<Object> packet) throws IOException, ClassNotFoundException {

            int objectID = remoteReference.getObjectID();
            String methodName = (String) packet.get(0);
            Object[] args = (Object[]) packet.get(1);
            UUID callID = (UUID) packet.get(2);
            int sequenceNr = (int) packet.get(3);

            Serializable returnObject;
            try {
                returnObject = (Serializable) VSRemoteObjectManager.getInstance().invokeMethod(objectID, methodName, args);
                // If you get an InvokeMethodException, extract the inner VSRemoteException to pass it to the client
            } catch (Throwable e) {
                System.out.println("Error occurred: " + e.toString());
                objectConnection.sendObject(e);
                return;
            }
            ArrayList<Object> returnPacket = new ArrayList<>(Arrays.asList(returnObject, callID, sequenceNr));
            objectConnection.sendObject(returnPacket);
        }
    }


    public static void main(String[] args) throws Exception {
        VSServer server = new VSServer(12345);
        server.start();
    }
}
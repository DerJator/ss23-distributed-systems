
package vsue.rmi;

import vsue.rpc.VSRemoteObjectManager;
import vsue.rpc.VSRemoteReference;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.io.Serializable;
import java.net.UnknownHostException;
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

                Serializable object = objectConnection.receiveObject();
                if (object.getClass() == VSRemoteReference.class) {
                    handleRemoteInvocation((VSRemoteReference) object);
                } else {
                    logger.warning("Got an object that is no remote reference: " + object);
                }

                objectConnection.close();

            } catch (IOException | ClassNotFoundException e) {
                System.out.println(e.getMessage());
            }
        }

        private void handleRemoteInvocation(VSRemoteReference remoteReference) throws IOException, ClassNotFoundException {
            String methodName = (String) objectConnection.receiveObject();
            Class<?> returnType = (Class<?>) objectConnection.receiveObject();
            Object[] args = (Object[]) objectConnection.receiveObject();

            int objectID = remoteReference.getObjectID();
            Serializable returnObject;
            try {
                returnObject = (Serializable) VSRemoteObjectManager.getInstance().invokeMethod(objectID, methodName, args);
                // If you get an InvokeMethodException, extract the inner VSRemoteException to pass it to the client
            } catch (Throwable e) {
                System.out.println("Error occurred: " + e.toString());
                objectConnection.sendObject(e);
                return;
            }
            objectConnection.sendObject(returnObject);
        }
    }


    public static void main(String[] args) throws Exception {
        VSServer server = new VSServer(12345);
        server.start();
    }
}
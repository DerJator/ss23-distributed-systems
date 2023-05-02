
package vsue.rmi;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.io.Serializable;

public class VSServer {
    private ServerSocket serverSocket;

    public VSServer(int port) throws IOException {
        serverSocket = new ServerSocket(port);
    }

    public void start() {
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
    }

    private static class ConnectionHandler implements Runnable {
        private final Socket socket;

        public ConnectionHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                // Wrap the VSConnection in a VSObjectConnection
                VSConnection connection = new VSConnection(socket);
                VSObjectConnection objectConnection = new VSObjectConnection(connection);

                // Echo incoming objects back to the client
                while (true) {
                    Serializable object = objectConnection.receiveObject();
                    objectConnection.sendObject(object);
                }
            } catch (IOException | ClassNotFoundException e) {
                System.out.println(e.getMessage());
            }
        }
    }


    public static void main(String args[]) throws Exception {
        VSServer server = new VSServer(12345);
        server.start();
    }
}
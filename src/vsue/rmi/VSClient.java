package vsue.rmi;

import java.io.IOException;
import java.net.Socket;
import java.util.*;

public class VSClient {
    private final String host;
    private final int port;
    private VSObjectConnection objectConnection;

    public VSClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void start() {
        try {
            // Connect to the server
            Socket socket = new Socket(host, port);

            // Wrap the VSConnection in a VSObjectConnection
            VSConnection connection = new VSConnection(socket);
            objectConnection = new VSObjectConnection(connection);

            // Send and receive objects
            testObjects();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    private void testObjects() throws IOException, ClassNotFoundException {
        // Test Integer object
        Integer i = new Integer(211);
        System.out.printf("Send Integer: '%d'\n", i);
        objectConnection.sendObject(i);
        Integer i2 = (Integer) objectConnection.receiveObject();
        System.out.printf("Received Integer: '%d'\n", i2);

        // Test String object
        String s = "Verteilte System aufgabe 1";
        objectConnection.sendObject(s);
        System.out.printf("Send Object: '%s'\n", s);
        String s2 = (String) objectConnection.receiveObject();
        System.out.printf("Receive Object: '%s'\n", s2);

        // Test Array object
        int[] arr = { 10, 20, 30 };
        System.out.printf("Send Array: '%s'\n", Arrays.toString(arr));
        objectConnection.sendObject(arr);
        int[] arr2 = (int[]) objectConnection.receiveObject();
        System.out.printf("Receive Array: '%s'\n", Arrays.toString(arr2));

        // Test VSAuction object
        VSAuction auction = new VSAuction("Test auction", 100);
        System.out.printf("Send Auction: '%s'\n", auction);
        objectConnection.sendObject(auction);
        VSAuction auction2 = (VSAuction) objectConnection.receiveObject();
        System.out.printf("Receive Auction: '%s'\n", auction2);
    }


    public static void main(String[] args) {
        VSClient client = new VSClient("cip2a1.cip.cs.fau.de", 12345);
        client.start();
    }
}

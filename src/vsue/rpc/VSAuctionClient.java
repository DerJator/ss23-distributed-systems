package vsue.rpc;

import vsue.rmi.VSAuctionRMIClient;
import vsue.rmi.VSAuctionService;
import vsue.rmi.VSServer;

import java.io.IOException;
import java.rmi.NotBoundException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

//TODO: Fix negative time
//TODO: Correct Error message if auction has ended / is not existent

public class VSAuctionClient extends VSAuctionRMIClient implements Remote {
    private VSRemoteObjectManager remoteObjectManager;

    public VSAuctionClient(String userName) {
        super(userName);
    }


    public void init(String registryHost, int registryPort, int clientPort) {
        try {
            VSServer server = new VSServer(clientPort);
            server.start();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        remoteObjectManager = VSRemoteObjectManager.getInstance();
        try {
            Registry registry = LocateRegistry.getRegistry(registryHost, registryPort);
            auctionService = (VSAuctionService) registry.lookup("auctionService");
            remoteObjectManager.exportObject(this); // Object proxy is added to proxyMap so that when it is passed as an argument, the proxy is passed instead
        } catch (RemoteException | NotBoundException e) {
            throw new RuntimeException(e);
        }
    }


    public static void main(String[] args) {
        checkArguments(args);
        createAndExecuteClient(args);
    }


    private static void createAndExecuteClient(String[] args) {
        String userName = args[0];
        VSAuctionClient client = new VSAuctionClient(userName);

        String registryHost = args[1];
        int registryPort = Integer.parseInt(args[2]);
        int clientPort = Integer.parseInt(args[3]);
        client.init(registryHost, registryPort, clientPort);
        client.shell();
        client.shutdown();
    }

    protected static void checkArguments(String[] args) {
        if (args.length < 4) {
            System.err.println("usage: java " + VSAuctionClient.class.getName()
                    + " <user-name> <registry_host> <registry_port> <client_port>");
            System.exit(1);
        }
    }

}

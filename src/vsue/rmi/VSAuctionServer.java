package vsue.rmi;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

public class VSAuctionServer {

    public static void main(String[] args) throws Exception {

        VSAuctionService auctionServiceImpl = new VSAuctionServiceImpl();

        VSServer server = new VSServer(12345);
        server.start();
        VSAuctionService auctionService = (VSAuctionService) VSRemoteObjectManager.getInstance().exportObject(auctionServiceImpl);

        // slide 2.3: 14
        System.setProperty("sun.rmi.registry.registryFilter", "vsue.**");

        Registry registry= LocateRegistry.createRegistry(12345);
        registry.bind("auctionService", auctionService);

        Thread.sleep(Long.MAX_VALUE);
    }
}

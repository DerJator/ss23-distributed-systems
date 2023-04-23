package vsue.rmi;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

public class VSAuctionRMIServer {

    public static void main(String[] args) throws Exception {

        VSAuctionService auctionServiceImpl = new VSAuctionServiceImpl();

        VSAuctionService auctionService = (VSAuctionService) UnicastRemoteObject.exportObject(auctionServiceImpl, 12678);

        Registry registry= LocateRegistry.createRegistry(12345);
        registry.bind("auctionService", auctionService);

        Thread.sleep(Long.MAX_VALUE);
    }

}

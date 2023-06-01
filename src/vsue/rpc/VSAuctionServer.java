package vsue.rpc;

import vsue.rmi.VSAuctionService;
import vsue.rmi.VSAuctionServiceImpl;
import vsue.rmi.VSServer;
import vsue.rpc.VSRemoteObjectManager;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.logging.Logger;

public class VSAuctionServer {

    public static void main(String[] args) throws Exception {

        Logger logger =  Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);

        VSAuctionService auctionServiceImpl = new VSAuctionServiceImpl();

        logger.info("Start server");
        VSServer server = new VSServer(12353);
        server.start();

        logger.info("Export AuctionService");
        VSAuctionService auctionService = (VSAuctionService) VSRemoteObjectManager.getInstance().exportObject(auctionServiceImpl);

        // slide 2.3: 14
        System.setProperty("sun.rmi.registry.registryFilter", "vsue.**");

        logger.info("Create Registry");
        Registry registry= LocateRegistry.createRegistry(12345);
        logger.info("bind AuctionService");
        registry.bind("auctionService", auctionService);

        Thread.sleep(Long.MAX_VALUE);
    }
}

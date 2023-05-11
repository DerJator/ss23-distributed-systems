package vsue.rmi;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;

public class VSAuctionServiceImpl implements VSAuctionService{

    private final ArrayList<VSAuction> auctionArrayList = new ArrayList<>();
    private final HashMap<String, VSAuctionEventHandler> userToClientMapping = new HashMap<>();

    @Override
    public synchronized void registerAuction(VSAuction auction, int duration, VSAuctionEventHandler handler) throws VSAuctionException, RemoteException {
        for(VSAuction a: auctionArrayList){
            if (a.getName().equals(auction.getName())){
                throw new VSAuctionException("Auction with same name is already present: " + auction.getName());
            }
        }
        new Thread(() -> awaitAuctionEnd(auction, duration, handler)).start();
        //TODO: Better: One thread handles end of all auctions (TimerTask)
        auctionArrayList.add(auction);
    }

    @Override
    public synchronized VSAuction[] getAuctions() throws RemoteException {
        System.out.println("USER REQUEST: GET AUCTIONS");
        VSAuction[] auctionArray = new VSAuction[auctionArrayList.size()];
        auctionArray = auctionArrayList.toArray(auctionArray);
        return auctionArray;
    }

    @Override
    public synchronized boolean placeBid(String userName, String auctionName, int price, VSAuctionEventHandler handler) throws VSAuctionException, RemoteException { //TODO: Remove exceptions, handle server-side
        VSAuction auction = null;
        for(VSAuction a: auctionArrayList){
            if(a.getName().equals(auctionName)){
                auction = a;
            }
        }
        if(auction == null){
            throw new VSAuctionException("There is no auction with name " + auctionName);
        }

        if (auction.getPrice() < price){
            auction.setPrice(price);
            if (!auction.getHighestBidder().equals(VSAuction.DEFAULT_HIGHEST_BIDDER)){
                userToClientMapping
                        .get(auction.getHighestBidder())
                        .handleEvent(VSAuctionEventType.HIGHER_BID, auction); //TODO: Use own thread for handleEvents, timeout; Client could implement bad code
            }
            auction.setHighestBidder(userName);
            userToClientMapping.put(userName, handler);
            return true;
        } else {
            return false;
        }
    }

    private void awaitAuctionEnd(VSAuction auction, int duration, VSAuctionEventHandler handler){
        try {
            Thread.sleep((long) duration * 1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        try {
            handler.handleEvent(VSAuctionEventType.AUCTION_END, auction);
            if (!auction.getHighestBidder().equals(VSAuction.DEFAULT_HIGHEST_BIDDER)){
                userToClientMapping
                        .get(auction.getHighestBidder())
                        .handleEvent(VSAuctionEventType.AUCTION_WON, auction);
            } else {
                handler.handleEvent(VSAuctionEventType.AUCTION_WON, auction);
            }
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
        auctionArrayList.remove(auction);
    }
}

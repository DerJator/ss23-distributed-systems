package vsue.rmi;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;

public class VSAuctionServiceImpl implements VSAuctionService{

    private final ArrayList<VSAuction> auctionArrayList = new ArrayList<>();
    private final HashMap<String, VSAuctionEventHandler> userToClientMapping = new HashMap<>();


    public void registerAuction(String auctionName, int price, int duration, VSAuctionEventHandler handler) throws VSAuctionException, RemoteException {
        VSAuction auction = new VSAuction(auctionName, price);
        registerAuction(auction, duration, handler);
    }

    @Override
    public void registerAuction(VSAuction auction, int duration, VSAuctionEventHandler handler) throws VSAuctionException, RemoteException {
        for(VSAuction a: auctionArrayList){
            if (a.getName().equals(auction.getName())){
                throw new VSAuctionException("Auction with same name is already present: " + auction.getName());
            }
        }
        new Thread(() -> awaitAuctionEnd(auction, duration, handler)).start();
        auctionArrayList.add(auction);
    }

    @Override
    public VSAuction[] getAuctions() throws RemoteException {
        System.out.println("USER REQUEST: GET AUCTIONS");
        VSAuction[] auctionArray = new VSAuction[auctionArrayList.size()];
        auctionArray = auctionArrayList.toArray(auctionArray);
        return auctionArray;
    }

    @Override
    public boolean placeBid(String userName, String auctionName, int price, VSAuctionEventHandler handler) throws VSAuctionException, RemoteException {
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
                        .handleEvent(VSAuctionEventType.HIGHER_BID, auction);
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
    }
}

package vsue.rmi;

import java.rmi.RemoteException;
import java.util.ArrayList;

public class VSAuctionServiceImpl implements VSAuctionService{

    private final ArrayList<VSAuction> auctionArrayList = new ArrayList<>();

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
            handler.handleEvent(VSAuctionEventType.HIGHER_BID, auction); // TODO stimmt das?
            auction.setPrice(price);
            auction.setHighestBidder(userName);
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
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }
}

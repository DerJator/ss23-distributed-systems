package vsue.rmi;


import java.rmi.Remote;

public class VSAuction implements Remote {

	/* The auction name. */
	private final String name;

	/* The currently highest bid for this auction. */
	private int price;
	private String highestBidder;
	public static final String DEFAULT_HIGHEST_BIDDER = "DEFAULT_HIGHEST_BIDDER";


	public VSAuction(String name, int startingPrice) {
		this.name = name;
		this.price = startingPrice;
		this.highestBidder = DEFAULT_HIGHEST_BIDDER;
	}


	public String getName() {
		return name;
	}

	public int getPrice() {
		return price;
	}

	public void setPrice(int price){
		this.price = price;
	}

	public String getHighestBidder(){
		return highestBidder;
	}

	public void setHighestBidder(String highestBidder){
		this.highestBidder = highestBidder;
	}
}

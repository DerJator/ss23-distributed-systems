package vsue.rmi;


public class VSAuction {

	/* The auction name. */
	private final String name;

	/* The currently highest bid for this auction. */
	private int price;
	private String highestBidder;


	public VSAuction(String name, int startingPrice) {
		this.name = name;
		this.price = startingPrice;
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

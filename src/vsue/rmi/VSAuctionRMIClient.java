package vsue.rmi;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.rmi.NoSuchObjectException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;


public class VSAuctionRMIClient extends VSShell implements VSAuctionEventHandler {

	// The user name provided via command line.
	private final String userName;
	private VSAuctionService auctionService;


	public VSAuctionRMIClient(String userName) {
		this.userName = userName;
	}


	// #############################
	// # INITIALIZATION & SHUTDOWN #
	// #############################

	public void init(String registryHost, int registryPort) {
		/*
		 * TODO: Implement client startup code
		 */

		try {
			Registry registry = LocateRegistry.getRegistry(registryHost, registryPort);
			auctionService = (VSAuctionService) registry.lookup("auctionService");
			UnicastRemoteObject.exportObject(this, 0);
		} catch (RemoteException | NotBoundException e) {
			throw new RuntimeException(e);
		}
	}

	public void shutdown() {
		/*
		 * TODO: Implement client shutdown code
		 */
		try {
			UnicastRemoteObject.unexportObject(this, true);
		} catch (NoSuchObjectException e) {
			throw new RuntimeException(e);
		}
	}

	private void printInShell(String text) {
		System.out.println(text);
		System.out.print("> ");
	}


	// #################
	// # EVENT HANDLER #
	// #################

	@Override
	public void handleEvent(VSAuctionEventType event, VSAuction auction) {
		/*
		 * TODO: Implement event handler
		 */
		switch (event){
			case AUCTION_END -> {
				printInShell("Auction ended: " + auction.getName());
			}
			case HIGHER_BID -> {
				printInShell("There is a higher bid for auction " + auction.getName() + " : " + auction.getPrice());
			}
			case AUCTION_WON -> {
				printInShell("You won the auction " + auction.getName());
			}
		}
	}


	// ##################
	// # CLIENT METHODS #
	// ##################

	public void register(String auctionName, int duration, int startingPrice) {
		/*
		 * TODO: Register auction
		 */

		VSAuction auction = new VSAuction(auctionName, startingPrice);
		/*try {
			UnicastRemoteObject.exportObject(auction, 0);
		} catch (RemoteException e) {
			throw new RuntimeException(e);
		}*/
		try {
			auctionService.registerAuction(auction, duration, this);
		} catch (VSAuctionException | RemoteException e) {
			throw new RuntimeException(e);
		}
		System.out.println("Auction registered: " + auctionName + ", Duration: " + duration + ", Starting Price: "+ startingPrice);
	}

	public void list() {
		/*
		 * TODO: List all auctions that are currently in progress
		 */
		VSAuction[] auctions;
		try {
			auctions = auctionService.getAuctions();
		} catch (RemoteException e) {
			throw new RuntimeException(e);
		}
		for(VSAuction auction: auctions){
			System.out.println(auction.getName() + ": " + auction.getPrice() + ", " + auction.getHighestBidder());
		}
	}

	public void bid(String auctionName, int price) {
		/*
		 * TODO: Place a new bid
		 */
		boolean successfulBid = false;
		try {
			successfulBid = auctionService.placeBid(userName, auctionName, price, this);
		} catch (VSAuctionException | RemoteException e) {
			throw new RuntimeException(e);
		}
		if (successfulBid){
			System.out.println("Successfully placed bid for auction " + auctionName + ", price: " + price);
		} else {
			System.out.println("Bid was not successful...");
		}
	}


	// #########
	// # SHELL #
	// #########

	protected boolean processCommand(String[] args) {
		switch (args[0]) {
		case "help":
		case "h":
			System.out.println("The following commands are available:\n"
					+ "  help\n"
					+ "  bid <auction-name> <price>\n"
					+ "  list\n"
					+ "  register <auction-name> <duration> [<starting-price>]\n"
					+ "  quit"
			);
			break;
		case "register":
		case "r":
			if (args.length < 3)
				throw new IllegalArgumentException("Usage: register <auction-name> <duration> [<starting-price>]");
			int duration = Integer.parseInt(args[2]);
			int startingPrice = (args.length > 3) ? Integer.parseInt(args[3]) : 0;
			register(args[1], duration, startingPrice);
			break;
		case "list":
		case "l":
			list();
			break;
		case "bid":
		case "b":
			if (args.length < 3) throw new IllegalArgumentException("Usage: bid <auction-name> <price>");
			int price = Integer.parseInt(args[2]);
			bid(args[1], price);
			break;
		case "exit":
		case "quit":
		case "x":
		case "q":
			return false;
		default:
			throw new IllegalArgumentException("Unknown command: " + args[0] + "\nUse \"help\" to list available commands");
		}
		return true;
	}


	// ########
	// # MAIN #
	// ########

	public static void main(String[] args) {
		checkArguments(args);
		createAndExecuteClient(args);
	}

	private static void checkArguments(String[] args) {
		if (args.length < 3) {
			System.err.println("usage: java " + VSAuctionRMIClient.class.getName() + " <user-name> <registry_host> <registry_port>");
			System.exit(1);
		}
	}

	private static void createAndExecuteClient(String[] args) {
		String userName = args[0];
		VSAuctionRMIClient client = new VSAuctionRMIClient(userName);

		String registryHost = args[1];
		int registryPort = Integer.parseInt(args[2]);
		client.init(registryHost, registryPort);
		client.shell();
		client.shutdown();
	}
}

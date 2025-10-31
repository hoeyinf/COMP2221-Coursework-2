import java.net.*;
import java.io.*;
import java.util.concurrent.*;

public class Server
{
	private static int[] votes;

	/**
	 * Increments the vote using its index, while ensuring synchrocity.
	 * @param index Int of the index of the votes[] to be incremented.
	 */
	private synchronized static void increment( int index )
	{
		votes[index]++;
	}


	public static void main( String[] args ) throws IOException
	{
		// Quit when less than two options 
		if ( args.length < 2 )
		{
			System.out.println("Incorrect usage: must have at least two options specified.\n"+
							   "Proper usage: java Server option1 option2...");
			System.exit(0);
		}

		// Declare/initialize vote count and socket
		votes = new int[args.length];
		ServerSocket server = null;

		// Connect to port
		try 
		{
			server = new ServerSocket(7777);
		}
		catch ( IOException e )
		{ 
			System.err.println("Error: could not listen to port 7777.");
            System.exit(1);
		}

		// Create log file (delete if it already exists)
		File file = new File("log.txt");
		if ( !file.createNewFile() )
		{
			file.delete();
			file.createNewFile();
		}

		// Create ExecutorService and boolean for while loop
		ExecutorService service = Executors.newFixedThreadPool(30);
		boolean listening = true;

		// Listen to port
		while ( listening )
		{
			// Create new thread for each client
			Socket client = server.accept();
			ClientHandler handler = new ClientHandler(client, args, votes);
			Future <?> future = service.submit(new Thread(handler));

			try
			{
				// Wait for thread to finish executing
				future.get();
				// Increment vote count when appropriate
				int index = handler.getVote();
				if ( index >= 0 )
					increment(index);
			}
			catch ( InterruptedException e ){ System.err.println("Error: thread got interrupted while processing.");}
			catch ( ExecutionException e ){ System.err.println("Error: thread ran into error while processing.");}		
		}
		service.shutdownNow();
		server.close();
	}
}


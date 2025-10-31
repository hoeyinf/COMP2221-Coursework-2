import java.io.*;
import java.net.*;
import java.util.*;

public class Client
{
	private Socket socket = null;
    private PrintWriter socketOutput = null;
    private BufferedReader socketInput = null;

	/**
	 * Validates the arguments passed by the command line. Exits program if invalid.
	 * @param args List of String of arguments.
	 */
	public static void validate( String[] args )
	{	
		String usage = "\nProper usage: java Client {list | vote option}";

		// Error when using with no parameters
		if ( args.length < 1 )
		{
			System.out.println("Incorrect usage: No parameters." + usage);
			System.exit(0);
		}

		if ( !args[0].equals("list") )
		{
			// Error when using non-existant arguments
			if ( !args[0].equals("vote") )
			{
				System.out.println("Incorrect usage: command not found." + usage);
				System.exit(0);
			}
			// Error when voting without including an option
			else if ( args.length != 2 )
			{
				System.out.println("Incorrect usage: must only have two parameters when voting." + usage);
				System.exit(0);
			}
		}
		// Error when listing with too many parameters
		else if ( args.length != 1 )
		{
			System.out.println("Incorrect usage: too many parameters." + usage);
			System.exit(0);
		}
	}


	/**
	 * Connect client to server (including I/O streams). DOES NOT FREE RESOURCES AT THE END.
	 */
	private void connect()
	{
		try 
		{
            socket = new Socket( "localhost", 7777 );
            socketOutput = new PrintWriter(socket.getOutputStream(), true);
            socketInput = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        }
        catch (UnknownHostException e) {
            System.err.println("Cannot identify hostname.\n");
            System.exit(1);
        }
        catch (IOException e) {
            System.err.println("I/O exception during execution\n");
            System.exit(1);
        }
	}


	/**
	 * Free client resources.
	 */
	private void disconnect()
	{
		try
		{
			socketInput.close();
			socketOutput.close();
			socket.close();
		}
		catch ( IOException e )
		{
            System.err.println("I/O exception during execution\n");
            System.exit(1);
		}
	}


	/**
	 * Send command to server.
	 * @param command String specifying which command.
	 */
	public void send( String command )
	{
		socketOutput.println(command);
	}


	/**
	 * Continuously receive input from server and print it to stdout until done.
	 */
	public void receive()
	{
		try
		{
			String fromServer;
			while ( (fromServer=socketInput.readLine())!=null )
			{
				System.out.println(fromServer);
			}
		}
		catch ( IOException e )
		{
			System.err.println("I/O exception during execution\n");
            System.exit(1);
		}
	}


	public static void main( String[] args )
	{
		// Validate args content and length
		validate(args);

		Client client = new Client();
		client.connect();
	
		// Send command to server
		client.send(args[0]);
		// Send vote option when appropriate
		if ( args[0].equals("vote") )
			client.send(args[1]);
		// Receive and print server response(s)
		client.receive();

		client.disconnect();
		System.exit(0);
	}
}

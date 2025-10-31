import java.net.*;
import java.io.*;
import java.util.*;
import java.time.*;

public class ClientHandler implements Runnable 
{
    private Socket socket = null;
    private String[] options;
	private int[] votes;
	private String command;
    private int vote;

	// Constructor
    public ClientHandler( Socket socket, String[] options, int[] votes )
    {
		this.socket = socket;
        this.options = options;
        this.votes = votes;
		this.vote = -1;
    }


	/**
	 * Getter for this.vote.
	 * @return index of vote from votes[] to be incremented. Returns -1 (initial value) if vote command was not used.
	 */
	public int getVote()
	{
		return vote;
	}


    public void run()
	{
		try
        {
			// I/O streams to/from the client.
			PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
			BufferedReader in = new BufferedReader(
						new InputStreamReader(
						socket.getInputStream()));
            
			// Read from client
			String inputLine;
			while( (inputLine = in.readLine())!=null )
			{
				// List command
				if ( inputLine.equals("list") )
				{
					this.command = inputLine;
					// Loop through options
					for ( int i = 0; i < options.length; i++)
					{
						// Send print statements to client
						out.println("'" + options[i] +"' has " + votes[i] + " vote(s).");
					}
					break;
				}
				// Vote command
				else
				{
					while( (inputLine = in.readLine())!=null )
					{
						this.command = "vote " + inputLine;
						// boolean missing is used to check if a valid option was submitted
						boolean missing = true;
						// Find index of the option specified
						for ( int i = 0; i < options.length; i++ )
						{
							if ( options[i].equals(inputLine) )
							{
								// Set vote
								this.vote = i;
								missing = false;
								// Send print statement to client
								out.println("Incremented the number of votes for '" + inputLine + "'.");
								break;
							}
						}
						// Send client output message for invalid vote option
						if ( missing )
							out.println("Cannot find option '" + inputLine + "'.");
						break;
					}
					break;
				}
			}

			// Logging
			FileWriter writer = new FileWriter("log.txt", true);
			InetAddress inet = socket.getInetAddress();
			String log = String.join("|", LocalDate.now().toString(), LocalTime.now().toString(), inet.getHostAddress(), command);
			writer.write(log + "\n");
			writer.close();

			// Free up resources for this connection
			out.close();
			in.close();
			socket.close();

		} catch (IOException e) {
			e.printStackTrace();
		}
    }
}
import java.net.*;
import java.io.*;
// Chapter 5, Listing 2
public class PacketSendDemo
{
	public static void main (String args[])
	{
		int argc = args.length;
		// Check for valid number of parameters
		/*if (argc != 1)
		{
			System.out.println ("Syntax :");
			System.out.println ("java PacketSendDemo hostname");
			return;
		}
		*/
		String hostname = "127.0.0.1";
		try
		{
			System.out.println ("Binding to a local port");
			// Create a datagram socket, bound to any available local port
			//Unlike the receiver demonstration, it doesn't matter which local port is being used. In fact,
			//any free port is a candidate, and you may find that running the application several times will result
			//in different port numbers. After binding to a port, the port number is displayed to demonstrate this
			DatagramSocket socket = new DatagramSocket();
			System.out.println ("Bound to local port " + socket.getLocalPort());
			// Create a message to send using a UDP packet
			//Before sending any data, we need to create a DatagramPacket. First, a
			//ByteArrayOutputStream is used to create a sequence of bytes. Once this is complete, the
			//array of bytes is passed to the DatagramPacket constructor.
			ByteArrayOutputStream bout = new ByteArrayOutputStream();
			PrintStream pout = new PrintStream (bout);
			pout.print ("Greetings!");
			// Get the contents of our message as an array of bytes
			byte[] barray = bout.toByteArray();
			// Create a datagram packet, containing our byte array
			DatagramPacket packet = new DatagramPacket(barray, barray.length);
			System.out.println ("Looking up hostname " + hostname );
			// Lookup the specified hostname, and get an InetAddress
			InetAddress remote_addr = InetAddress.getByName(hostname);
			System.out.println ("Hostname resolved as " + remote_addr.getHostAddress());
			// Address packet to sender
			packet.setAddress(remote_addr);
			// Set port number to 2000
			packet.setPort(2000);			
			// Send the packet - remember no guarantee of delivery
			//The final step, after all this work, is to send the packet. This is the easiest step of all¡Xsimply
			//invoke the send method of DatagramSocket. Again, remember: there is no guarantee of
			//delivery, so it is possible for a packet to become lost in transit. A more robust application would
			//try to read an acknowledgment and resend the message if it had become lost.
			socket.send(packet);
			System.out.println ("Packet sent!");
		}
		catch (UnknownHostException uhe)
		{
			System.err.println ("Can't find host " + hostname);
		}
		catch (IOException ioe)
		{
			System.err.println ("Error - " + ioe);
		}
	}
}
// UDP ??????{??
import java.io.*;
import java.net.*;
public class Client
{
	public static void main(String args[]) throws Exception
	{
		int portNo =5555;
		System.out.print("Please input the IP address of destination :");
		BufferedReader uip= new BufferedReader(new InputStreamReader(System.in)); 
		String ServerIP=uip.readLine();
		InetAddress addr=InetAddress.getByName(ServerIP);
		while (true) {
			System.out.print("??J?e?X???T?? :");
			String msg=uip.readLine();
			int oLength=msg.length();   
			byte buffer[]=new byte[oLength];     
			buffer=msg.getBytes();
			DatagramPacket packet= new DatagramPacket(buffer,oLength,addr,portNo); 
			DatagramSocket socket=new DatagramSocket();  
			socket.send(packet);          
			socket.close();               
		}
	}
}

// UDP Server �{��
import java.io.*;
import java.net.*;
public class Server        
{
	public static void main(String args[]) throws Exception
	{
		byte buffer[]=new byte[10];
		String msg;
		int portNo=5555;
		System.out.println("Server�ݶ}�l�����s�u�ШD!");
		for (;;)
		{	
			DatagramPacket packet = new DatagramPacket(buffer,buffer.length); 
			DatagramSocket socket=new DatagramSocket(portNo);
			socket.receive(packet); //�o��|���_�b�o�䵥��
			msg=new String(buffer,0,packet.getLength());
			System.out.println("����U�����T�� : " + msg); 
			socket.close();  
		}
    }
  }

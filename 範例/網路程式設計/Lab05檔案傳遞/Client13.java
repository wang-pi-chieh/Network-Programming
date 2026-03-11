import java.io.*;
import java.net.*;

public class Client13 {
  int i;
  Socket socket;
  static String servername;
  static int port;
  DataOutputStream  outstream;
  DataInputStream  instream;
  
  public Client13() {
     try{
         socket=new Socket(InetAddress.getByName(servername),port);
         outstream = new DataOutputStream(socket.getOutputStream());
 
         InputStreamReader isr = new InputStreamReader(System.in);
         BufferedReader br = new BufferedReader(isr);
         System.out.println("Input data from keyboard...");

         while(true) {
             i = br.read();
             outstream.writeInt(i);
         }
      }

      catch(IOException e){
         System.out.println("IOException when connecting Server!");
      }
  }

  public static void main(String args[]) {
      //if (args.length < 2){
      //   System.out.println("USAGE: java Client13 [servername] [port]");
      //   System.exit(1);
      //}

      //servername= args[0];
      servername= "localhost";
      port = 234;
      //port=Integer.parseInt(args[1]);
      Client13 ClientStart=new Client13();
  }
}

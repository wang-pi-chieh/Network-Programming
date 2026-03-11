import java.io.*;
import java.net.*;

public class Client12 {
  int i;
  Socket socket;
  static String servername;
  static int port;
  static String infilename;
  DataOutputStream  outstream;
  DataInputStream  instream;
  
  public Client12() {
     try{
         socket=new Socket(InetAddress.getByName(servername),port);
         outstream = new DataOutputStream(socket.getOutputStream());
 
         FileInputStream fis = new FileInputStream(infilename);
         while((i=fis.read()) !=-1)
              outstream.writeInt(i);
         outstream.writeInt(i);

         System.out.println("Data sent to internet successfully!");
         socket.close(); 
      }

      catch(IOException e){
         System.out.println("IOException when connecting Server!"); 
      }
  }

  public static void main(String args[]) {
      //if (args.length < 3){
      //   System.out.println("USAGE: java Client12 [servername] [port] [infilename]");	
      //   System.exit(1);
      // }

      //servername= args[0];
      //port=Integer.parseInt(args[1]);
      //infilename = args[2];
      servername= "localhost";
      port=123;
      infilename = "testinfile.doc";
      Client12 ClientStart=new Client12();
  }
}

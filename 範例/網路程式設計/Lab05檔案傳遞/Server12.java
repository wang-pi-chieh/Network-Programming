import java.net.*;
import java.io.*;
import java.util.*;

public class Server12 {
  ServerSocket  SS; 
  Socket  socket;
  static int port;
  static String outfilename;
  DataOutputStream   outstream;
  DataInputStream    instream;
  int messagein;

  public Server12() {
     try{
         SS = new ServerSocket(port);
         System.out.println("Server created.");
         System.out.println("waiting for client to connect...");

         socket = SS.accept();
         System.out.println("connected from Client " + socket.getInetAddress().getHostAddress());
         instream = new DataInputStream(socket.getInputStream());
     
         FileOutputStream fos = new FileOutputStream(outfilename);

         while(messagein != -1){
              messagein = instream.readInt();     
              fos.write(messagein);
          }
         System.out.println("Data from internet sent to file successfully!");
      }
      catch(IOException e){
           System.out.println(e.toString());
           e.printStackTrace();
           System.exit(1);
      }		
  }

  public static void main(String args[]){
         //if(args.length < 2){
         //   System.out.println("Usage: java Server12 [port] [outfilename]");
         //   System.exit(1);
         //}
         //port=Integer.parseInt(args[0]);
	     port = 123;
	     outfilename="outfile.doc";
         //outfilename = args[1];
         Server12 ServerStart=new Server12();
  }
}

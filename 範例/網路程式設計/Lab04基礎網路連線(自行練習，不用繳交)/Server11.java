package main;

import java.net.*;
import java.io.*;
import java.util.*;

public class Server11 {
  ServerSocket  SS; 
  DataOutputStream   outstream;
  DataInputStream    instream;
  Socket  socket;
  static int  port;
  static String messageout;
  static String messagein;
  Date currentDate;

  public Server11() {
     try{
         SS = new ServerSocket(port);
         currentDate = new Date();

         System.out.println("Server created.");
         System.out.println("waiting for client to connect...");
			
         while(true){
              socket = SS.accept();

              System.out.println("connected from Client " +
                                  socket.getInetAddress().getHostAddress());
              System.out.println("ClientName:" +
                                  socket.getInetAddress().getHostName());
              System.out.println("date:" + currentDate);

              instream = new DataInputStream(socket.getInputStream());
              messagein = instream.readUTF();
              System.out.println("message: " + messagein);

              System.out.println("waiting...");

              outstream = new DataOutputStream(socket.getOutputStream());
              outstream.writeUTF(messageout);
              outstream.close();
          }
      }
      catch(IOException e){
           System.out.println(e.toString());
           e.printStackTrace();
           System.exit(1);
      }		
  }

  public static void main(String args[]){
         /*if(args.length < 2){
            System.out.println("Usage: java Server11 [port] [messageout]");
            System.exit(1);
         }
         */
         port=111;
         messageout = "ppp";
         Server11 ServerStart=new Server11();
  }
}

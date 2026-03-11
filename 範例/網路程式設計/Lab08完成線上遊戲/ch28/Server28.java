import java.net.*;
import java.io.*;
import java.util.*;

public class Server28 {
  private static ServerSocket SSocket;
  private static int port;
  private Hashtable ht = new Hashtable();
  private static int playerCount = 0;
  private static int currentPlayer = 1; // 1 = 玩家1, 2 = 玩家2
  Socket socket;

  public Server28() throws IOException {
     try {
          SSocket = new ServerSocket(port);
          System.out.println("Server created.");
          System.out.println("waiting for client to connect...");
	
          while (true) {
              socket = SSocket.accept();
              System.out.println("connected from Client " +
                                socket.getInetAddress().getHostAddress());
				
              DataOutputStream outstream = new DataOutputStream(socket.getOutputStream());
              
              // 分配玩家ID
              playerCount++;
              int playerId = playerCount;
              System.out.println("Assigning Player ID: " + playerId);
              
              // 發送玩家ID給客戶端
              outstream.writeInt(playerId);
              
              ht.put(socket, outstream);
              Thread thread = new Thread(new ServerThread(socket, ht, playerId));
              thread.start();
           }
      }
      catch (IOException ex) {
           ex.printStackTrace();
      }
   }
   
   public static synchronized int getCurrentPlayer() {
       return currentPlayer;
   }
   
   public static synchronized void switchPlayer() {
       currentPlayer = (currentPlayer == 1) ? 2 : 1;
       System.out.println("Switched to Player: " + currentPlayer);
   }

  public static void main(String[] args) throws Exception {
	//if (args.length < 1) {
      //   System.out.println("Usage: java Server25 [port]");
      //   System.exit(1);
      //}

      //port=Integer.parseInt(args[0]) ;
	  port = 1235;
      Server28 ServerStart=new Server28();
  }
}

class ServerThread extends Thread implements Runnable {
  private Socket socket;
  private Hashtable ht;
  private int playerId;

  public ServerThread(Socket socket, Hashtable ht, int playerId) {
     this.socket = socket;
     this.ht = ht;
     this.playerId = playerId;
  }

  public void run() {
     DataInputStream instream;

     try {
          instream = new DataInputStream(socket.getInputStream());
			
          while (true) {
              // 先讀取玩家ID
              int senderPlayerId = instream.readInt();
              // 讀取位置訊息（X 和 Y）
              int messageX = instream.readInt();
              int messageY = instream.readInt();
              System.out.println("Message from Player " + senderPlayerId + ": X=" + messageX + ", Y=" + messageY);

              // 檢查是否輪到這個玩家
              if (senderPlayerId == Server28.getCurrentPlayer()) {
                  // 切換到下一個玩家
                  Server28.switchPlayer();
                  int nextPlayer = Server28.getCurrentPlayer();
                  
                  // 廣播訊息給所有客戶端
                  synchronized(ht) {
                       for (Enumeration e = ht.elements(); e.hasMoreElements(); ) {
                          DataOutputStream outstream = (DataOutputStream)e.nextElement();
			
                          try {
                               // 先發送當前輪到的玩家ID（切換後的）
                               outstream.writeInt(-1); // 標記：這是輪到玩家的資訊
                               outstream.writeInt(nextPlayer);
                               // 再發送位置訊息（X 和 Y）
                               outstream.writeInt(messageX);
                               outstream.writeInt(messageY);
                               System.out.println("Broadcasting: X=" + messageX + ", Y=" + messageY + ", Next player: " + nextPlayer);
                          } 
                          catch (IOException ex) {
                               ex.printStackTrace();
                          }
                       }
                  }
              } else {
                  System.out.println("Rejected: Not Player " + senderPlayerId + "'s turn. Current player: " + Server28.getCurrentPlayer());
              }
         }
     } 
     catch (IOException ex) {
     }
     finally {
           synchronized(ht) {
                 System.out.println("Remove connection: " + socket);
		
                 ht.remove(socket);
		
                 try {
                      socket.close();
                 } 
                 catch (IOException ex) {
                 }
            }
      }
  }
}
import java.net.*;
import java.io.*;
import java.util.*;

public class Server13 {
  ServerSocket SS;          // 伺服器端 socket
  Socket socket;            // 客戶端連線 socket
  static int port;          // 監聽埠號
  static String outfilename;// 輸出檔名
  DataInputStream instream; // 接收資料串流
  int messagein;            // 暫存接收資料


  public Server13() {
     try {
         // 建立伺服器並等待連線
         SS = new ServerSocket(port);
         System.out.println("Server created.");
         System.out.println("waiting for client to connect...");

         // 接受客戶端連線
         socket = SS.accept();
         System.out.println("connected from Client " +
                             socket.getInetAddress().getHostAddress());
         instream = new DataInputStream(socket.getInputStream());

         // 建立輸出檔案
         FileOutputStream fos = new FileOutputStream(outfilename);

         // 不斷接收資料直到客戶端傳 -1
         while (true) {
            messagein = instream.readInt();       // 讀取一個整數
            System.out.print((char)messagein);    // 同時印出字元
            if (messagein != -1)                  // 若不是結束符號就寫入檔案
                fos.write(messagein);
         }
      }
      catch(IOException e){
           System.out.println(e.toString());
           e.printStackTrace();
           System.exit(1);
      }		
  }

  public static void main(String args[]){
         //if(args.length < 1){
         //   System.out.println("Usage: java Server13 [port]");
         //   System.exit(1);
         //}
         //port=Integer.parseInt(args[0]);
	     port = 234;
        outfilename="test.doc";
         Server13 ServerStart=new Server13();
  }
}

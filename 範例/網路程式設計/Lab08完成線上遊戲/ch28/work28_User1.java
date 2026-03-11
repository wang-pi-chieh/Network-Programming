
import java.awt.*;
import java.awt.event.*;
import java.math.*;

import java.io.*;
import java.net.*;
import java.util.*;

public class work28_User1 extends Frame implements Runnable {

    Socket socket;
    static String servername;
    static int port;
    static String user;
    DataOutputStream  outstream;
    DataInputStream  instream;
    int pos1X, pos1Y, pos2X, pos2Y;
    int pos1X_send, pos1Y_send, pos2X_send, pos2Y_send, pos_rcv;
    int[] area_flag = new int[9];
    int i, w;
    String message="";
    int myPlayerId = 0; // 我的玩家ID
    int currentTurn = 1; // 當前輪到哪個玩家 (1 或 2)

    Image img1, img2;
    Image bufferPage=null;

    public static void main(String args[]) {
    	//if (args.length < 2){
        //   System.out.println("USAGE: java work25_User1 [servername] [port]");	
        //   System.exit(1);
        //}

        //servername= args[0];
        servername= "localhost";	
        //port=Integer.parseInt(args[1]);
        port = 1235;
      work28_User1 ClientStart=new work28_User1();
    }

    
    public work28_User1() {
        super("work28_User1");
        setSize(250, 280);

        img1 = Toolkit.getDefaultToolkit().getImage
            (getClass().getResource("Circle.gif"));
        img2 = Toolkit.getDefaultToolkit().getImage
            (getClass().getResource("Cross.gif"));
        enableEvents(AWTEvent.MOUSE_EVENT_MASK);

        setVisible(true);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {System.exit(0);}
        });

        for (i=0; i<9; i++)
           area_flag[i] = 0;

     try{
         socket=new Socket(InetAddress.getByName(servername),port);
         outstream = new DataOutputStream(socket.getOutputStream());
         instream = new DataInputStream(socket.getInputStream()); 

         this.outstream = new DataOutputStream(outstream);
         this.instream = new DataInputStream(instream);

         // 接收伺服器分配的玩家ID
         myPlayerId = instream.readInt();
         System.out.println("Assigned Player ID: " + myPlayerId);
         // 玩家1先開始
         currentTurn = 1;

         new Thread(this).start();
      }
      catch (Exception e) {
            e.printStackTrace();
      }
    }

    public void processMouseEvent(MouseEvent e) {
        if(e.getID() == MouseEvent.MOUSE_PRESSED) {
          // 檢查是否輪到自己
          if (currentTurn != myPlayerId) {
              System.out.println("Not your turn! Current turn: " + currentTurn);
              return;
          }
          
          try{
            pos1X = e.getX();
            pos1Y = e.getY();

            pos1X_send = pos1X * 100 + 0;
            pos1Y_send = pos1Y * 100 + 1;
            
            // 先發送玩家ID，再發送位置
            outstream.writeInt(myPlayerId);
            outstream.writeInt(pos1X_send);
            outstream.writeInt(pos1Y_send);
          }
          catch (Exception f) {
            f.printStackTrace();
          }
        }
    }

    public void update(Graphics g) {
         paint(g);
    }

    public void paint(Graphics g) {
        Graphics bufferg;
        if(bufferPage == null)
           bufferPage = createImage(250, 250);
        bufferg = bufferPage.getGraphics();

        bufferg.drawString(message, 20, 20);
        bufferg.drawLine(90,50,90,230);
        bufferg.drawLine(150,50,150,230);
        bufferg.drawLine(30,110,210,110);
        bufferg.drawLine(30,170,210,170);

        for (i=0; i<9; i++) {
           if (area_flag[0] == 1)
              bufferg.drawImage(img1, 42, 60, this);
           if (area_flag[1] == 1)
              bufferg.drawImage(img1, 102, 60, this);
           if (area_flag[2] == 1)
              bufferg.drawImage(img1, 164, 60, this);
           if (area_flag[3] == 1)
              bufferg.drawImage(img1, 42, 125, this);
           if (area_flag[4] == 1)
              bufferg.drawImage(img1, 102, 125, this);
           if (area_flag[5] == 1)
              bufferg.drawImage(img1, 164, 125, this);
           if (area_flag[6] == 1)
              bufferg.drawImage(img1, 42, 187, this);
           if (area_flag[7] == 1)
              bufferg.drawImage(img1, 102, 187, this);
           if (area_flag[8] == 1)
              bufferg.drawImage(img1, 164, 187, this);
         }

        for (i=0; i<9; i++) {
           if (area_flag[0] == 2)
                 bufferg.drawImage(img2, 42, 60, this);
           if (area_flag[1] == 2)
              bufferg.drawImage(img2, 102, 60, this);
           if (area_flag[2] == 2)
              bufferg.drawImage(img2, 164, 60, this);
           if (area_flag[3] == 2)
              bufferg.drawImage(img2, 42, 125, this);
           if (area_flag[4] == 2)
              bufferg.drawImage(img2, 102, 125, this);
           if (area_flag[5] == 2)
              bufferg.drawImage(img2, 164, 125, this);
           if (area_flag[6] == 2)
              bufferg.drawImage(img2, 42, 187, this);
           if (area_flag[7] == 2)
              bufferg.drawImage(img2, 102, 187, this);
           if (area_flag[8] == 2)
              bufferg.drawImage(img2, 164, 187, this);
          }
       bufferg.dispose();
       g.drawImage(bufferPage, getInsets().left, getInsets().top, this);
    }

    public void run() {
      while(true) {

        try {
             pos_rcv = instream.readInt();
             
             // 檢查是否是輪到玩家的資訊（-1 標記）
             if (pos_rcv == -1) {
                 currentTurn = instream.readInt();
                 System.out.println("Current turn: Player " + currentTurn);
                 // 讀取位置訊息（X）
                 pos_rcv = instream.readInt();
             }
             
             // 處理 X 座標
             int posX = 0, posY = 0;
             int playerMark = 0; // 1 = 玩家1(圈圈), 2 = 玩家2(叉叉)
             
             if (pos_rcv % 100 == 0) {
                // 玩家1的X座標
                pos1X = (pos_rcv - 0) / 100;
                posX = pos1X;
                playerMark = 1;
             } else if (pos_rcv % 100 == 2) {
                // 玩家2的X座標
                pos2X = (pos_rcv - 2) / 100;
                posX = pos2X;
                playerMark = 2;
             }
             
             // 讀取 Y 座標
             pos_rcv = instream.readInt();
             
             // 處理 Y 座標
             if (pos_rcv % 100 == 1) {
                // 玩家1的Y座標
                pos1Y = (pos_rcv - 1) / 100;
                posY = pos1Y;
             } else if (pos_rcv % 100 == 3) {
                // 玩家2的Y座標
                pos2Y = (pos_rcv - 3) / 100;
                posY = pos2Y;
             }
             
             // 現在我們有完整的 X 和 Y 座標，立即更新 area_flag
             // 根據座標更新對應的格子
             if((posX>30)&&(posX<90)&&(posY>70)&&(posY<130)&&(area_flag[0]==0)) {
                 area_flag[0] = playerMark;
             } else if ((posX>90)&&(posX<150)&&(posY>70)&&(posY<130)&&(area_flag[1]==0)) {
                 area_flag[1] = playerMark;
             } else if ((posX>150)&&(posX<210)&&(posY>70)&&(posY<130)&&(area_flag[2]==0)) {
                 area_flag[2] = playerMark;
             } else if((posX>30)&&(posX<90)&&(posY>130)&&(posY<190)&&(area_flag[3]==0)) {
                 area_flag[3] = playerMark;
             } else if((posX>90)&&(posX<150)&&(posY>130)&&(posY<190)&&(area_flag[4]==0)) {
                 area_flag[4] = playerMark;
             } else if((posX>150)&&(posX<210)&&(posY>130)&&(posY<190)&&(area_flag[5]==0)) {
                 area_flag[5] = playerMark;
             } else if((posX>30)&&(posX<90)&&(posY>190)&&(posY<250)&&(area_flag[6]==0)) {
                 area_flag[6] = playerMark;
             } else if((posX>90)&&(posX<150)&&(posY>190)&&(posY<250)&&(area_flag[7]==0)) {
                 area_flag[7] = playerMark;
             } else if((posX>150)&&(posX<210)&&(posY>190)&&(posY<250)&&(area_flag[8]==0)) {
                 area_flag[8] = playerMark;
             }
             
             // 立即重繪畫面
             repaint();


            if ((area_flag[0]==1)&&(area_flag[1]==1)&&(area_flag[2]==1)&&(message==""))
               message = "User1 win!!";
            else if ((area_flag[3]==1)&&(area_flag[4]==1)&&(area_flag[5]==1)&&(message==""))
               message = "User1 win!!";
            else if ((area_flag[6]==1)&&(area_flag[7]==1)&&(area_flag[8]==1)&&(message==""))
               message = "User1 win!!";
            else if ((area_flag[0]==1)&&(area_flag[3]==1)&&(area_flag[6]==1)&&(message==""))
               message = "User1 win!!";
            else if ((area_flag[1]==1)&&(area_flag[4]==1)&&(area_flag[7]==1)&&(message==""))
               message = "User1 win!!";
            else if ((area_flag[2]==1)&&(area_flag[5]==1)&&(area_flag[8]==1)&&(message==""))
               message = "User1 win!!";
            else if ((area_flag[0]==1)&&(area_flag[4]==1)&&(area_flag[8]==1)&&(message==""))
               message = "User1 win!!";
            else if ((area_flag[2]==1)&&(area_flag[4]==1)&&(area_flag[6]==1)&&(message==""))
               message = "User1 win!!";

            if ((area_flag[0]==2)&&(area_flag[1]==2)&&(area_flag[2]==2)&&(message==""))
               message = "User2 win!!";
            else if ((area_flag[3]==2)&&(area_flag[4]==2)&&(area_flag[5]==2)&&(message==""))
               message = "User2 win!!";
            else if ((area_flag[6]==2)&&(area_flag[7]==2)&&(area_flag[8]==2)&&(message==""))
               message = "User2 win!!";
            else if ((area_flag[0]==2)&&(area_flag[3]==2)&&(area_flag[6]==2)&&(message==""))
               message = "User2 win!!";
            else if ((area_flag[1]==2)&&(area_flag[4]==2)&&(area_flag[7]==2)&&(message==""))
               message = "User2 win!!";
            else if ((area_flag[2]==2)&&(area_flag[5]==2)&&(area_flag[8]==2)&&(message==""))
               message = "User2 win!!";
            else if ((area_flag[0]==2)&&(area_flag[4]==2)&&(area_flag[8]==2)&&(message==""))
               message = "User2 win!!";
            else if ((area_flag[2]==2)&&(area_flag[4]==2)&&(area_flag[6]==2)&&(message==""))
               message = "User2 win!!";               
             repaint();
        } 
        catch (Exception f) {
            f.printStackTrace();
        }
      }
    }
}






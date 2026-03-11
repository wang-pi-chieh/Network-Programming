

import java.io.*;
import java.util.Date;

class Ex7_3_1
 {
   public static void main(String args[])throws Exception
   {
	   int i;
	   /*
    	if (args.length < 0)
    	{
    		System.out.println("Usage: java Ex7_3_1 [fileName]");
    		System.exit(1);
    	}
	    */  
	   //String fileName = args[0];
   		String fileName = "testFile.txt";
   		FileInputStream fis=new FileInputStream(fileName);
   		DataInputStream dis = new DataInputStream(fis);

   		while((i=dis.read()) !=-1)
   		{
   			System.out.print((char)i);
   		}
   	}
 }


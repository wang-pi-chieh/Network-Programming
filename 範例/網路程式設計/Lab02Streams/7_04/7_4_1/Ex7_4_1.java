
import java.io.*;

class Ex7_4_1
 {
  public static void main(String args[]) throws Exception
   {
    int i;
	/*
    if (args.length < 1)
    {
    	System.out.println("Usage: java Ex7_4_1 [fileName]");
    	System.exit(1);
    }
	*/  
    //String fileName = args[0];
    String fileName = "testFile.txt";
    FileReader fr=new FileReader(fileName);
    while((i=fr.read()) !=-1)
         {
          System.out.print((char)i);
         }
	
   }
 }   
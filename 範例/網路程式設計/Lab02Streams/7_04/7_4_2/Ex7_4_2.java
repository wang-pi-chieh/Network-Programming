
import java.io.*;

class Ex7_4_2
 {
  public static void main(String args[]) throws Exception
   {
	/*  
    if (args.length < 1)
    {
    	System.out.println("Usage: java Ex7_4_2 [fileName]");
    	System.exit(1);
	}
	*/  
	//String fileName = args[0];
	  String fileName = "testoutFile.txt";
	FileWriter fw=new FileWriter(fileName);

	String line = "Test for FileWriter 測試FileWriter之中文";

        fw.write(line);
	fw.flush();
   }
 }   
import java.io.*;

public class Lab02_A1125525{

	public static void main(String[] args) throws IOException 
	{	
		//p1kbd2scr();
		//p2bufkbd2scr();
		//p3kbd2file();
		//p4file2scr("lab02unicode.txt");		
		p5file2writer("lab02big5.txt");		
	}	
	
	public static void DataOutS()
	{		
		try (FileOutputStream fin = new FileOutputStream("a.txt");
				DataOutputStream dataWrite = new DataOutputStream(fin))
		{
			short sh[] = {1,2,3,4,5};
			for(short i : sh)
			{
				dataWrite.writeShort(i);//�o�̪���k�n�f�t��ƫ��A�ϥ�
			}		
		} 
		catch (IOException e)
		{
			e.printStackTrace();
		}
	}
	
	public static void DataInS()
	{
		try(FileInputStream fin = new FileInputStream("a.txt");
				DataInputStream dataWrite = new DataInputStream(fin)
		   ) 
		{			
			short sh[] = {1,2,3,4,5};
			for(short i : sh)
			{
				System.out.println(i);
			}
		} 
		catch (IOException e) 
		{
			e.printStackTrace();
		}
	}
	
	
		
	public static void generateCharacters(OutputStream out) throws IOException 
	{
		int firstPrintableCharacter = 33;
		int numberOfPrintableCharacters = 94;
		int numberOfCharactersPerLine = 72;
		int start = firstPrintableCharacter;
		while (true)
		{ /* infinite loop */
			for (int i = start; i < start + numberOfCharactersPerLine; i++) 
			{
				out.write(((i - firstPrintableCharacter) % numberOfPrintableCharacters) + firstPrintableCharacter);
			}
			out.write('\r'); // carriage return
			out.write('\n'); // linefeed
			start = ((start + 1) - firstPrintableCharacter) % numberOfPrintableCharacters + firstPrintableCharacter;
		}
	}
	
	public static void generateCharacters2(OutputStream out) throws IOException 
	{
		int firstPrintableCharacter = 33;
		int numberOfPrintableCharacters = 94;
		int numberOfCharactersPerLine = 72;
		int start = firstPrintableCharacter;
		byte[] line = new byte[numberOfCharactersPerLine + 2];
		// the +2 is for the carriage return and linefeed
		while (true)
		{ /* infinite loop */
			for (int i = start; i < start + numberOfCharactersPerLine; i++) 
			{
				line[i - start] = (byte) ((i - firstPrintableCharacter)	% numberOfPrintableCharacters + firstPrintableCharacter);
			}
			line[72] = (byte) '\r'; // carriage return
			line[73] = (byte) '\n'; // line feed
			out.write(line);
			start = ((start + 1) - firstPrintableCharacter)	% numberOfPrintableCharacters + firstPrintableCharacter;
		}
	}
	
		
	public static void p1kbd2scr() {
		byte[] linebuf = new byte[1024]; // 宣告一個暫存緩衝區，最多可存 1024 byte
		int n; // 用來記錄讀到的資料長度

		try {
			System.out.println("Please input a string"); // 提示使用者輸入
			// 不斷讀取鍵盤輸入
			while ((n = System.in.read(linebuf)) >= 0) {
				// 將剛剛讀到的內容寫出到螢幕，長度為 n
				System.out.write(linebuf, 0, n);
			}
		} catch (Exception ex) {
			// 如果發生錯誤印出錯誤訊息
			System.err.println(ex.getMessage());
		}
	}

    public static void p2bufkbd2scr()
    {
        String linebuf;// 存每次讀到的一行字串

        try
        {
        	BufferedReader stdin = new BufferedReader( 	//  BufferedReader 搭配 InputStreamReader，讀取 System.in 
				      new InputStreamReader(System.in));
        	
            while((linebuf = stdin.readLine()) != null) // 逐行讀取輸入，只要不是 null 就輸出
            {
                System.out.println(linebuf); // 輸出到螢幕
            }
        } 
        catch(Exception ex)
        {
        	System.err.println(ex.getMessage()); // 如果發生錯誤印出錯誤訊息
        }
    }

    public static void p3kbd2file()  // 鍵盤輸入 → 寫入檔案
    {
        byte[]	linebuf = new byte[1024];        
        int	n;        
        try(FileOutputStream outfile = new FileOutputStream("out.txt")) 
        {
        	try{	    	
        		while((n = System.in.read(linebuf)) >= 0){ // 不斷讀取鍵盤輸入
        			outfile.write(linebuf, 0, n);
        		}
        	} 
        	catch(Exception ex){
        		System.err.println(ex.getMessage()); // 如果發生錯誤印出錯誤訊息
        	}
        	try{
        		outfile.close();
        	} 
        	catch(Exception ex){
        		System.err.println(ex.getMessage());
        	}
       } 
       catch(Exception ex) {
			System.err.println(ex.getMessage());
       }
    }    
	
	public static void p4file2scr(String filename) // 從檔案讀取 → 輸出到螢幕
	{
        try(FileInputStream infile = new FileInputStream(filename)) 
        {
        	try 
        	{
        		int b, n = 0;

                while((b = infile.read()) >= 0)  // 逐字元讀取檔案，直到檔案結尾
                {
                	System.out.write(b);
                	n++;
                }
                System.out.println("Total: " + n + " Bytes"); // 印出總共讀取的字元數
        	} 
        	catch(Exception ex) 
        	{
        		System.err.println(ex.getMessage());
        	}
	   
        	try 
        	{
        		infile.close();
        	} 
        	catch(Exception ex) 
        	{
        		System.err.println(ex.getMessage());
        	}
        } 
        catch(Exception ex) 
        {
        	System.err.println(ex.getMessage());
        } 
    }
	


    // 從檔案讀取 → 輸出到螢幕
public static void p5file2writer(String filename) {
    try (
        //指定以unicode編碼讀取
        BufferedReader infile = new BufferedReader(
                                   new InputStreamReader(
                                   new FileInputStream(filename), "unicode"));
        // 寫出時，指定以big5編碼輸出到System.out (螢幕)
        PrintWriter outfile = new PrintWriter(
                                new BufferedWriter(
                                new OutputStreamWriter(System.out, "big5")))
    ) {
        String linebuf;
        // 逐行讀取檔案
        while ((linebuf = infile.readLine()) != null) {
            // 以 Big5 編碼寫到螢幕
            outfile.println(linebuf);
        }
    } catch (Exception ex) {
        System.err.println(ex.getMessage());
    }
}
}
import java.io.*;

public class Hi {

	public static void main(String[] args) throws IOException 
	{
		FileOutputStream outfile = new FileOutputStream("number2.txt");
		Hi.generateCharacters(outfile);		
		Hi.generateCharacters2(outfile);		
		outfile.close();		
	}	
		
	public static void generateCharacters(OutputStream out) throws IOException //byte-by-byte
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
	
	public static void generateCharacters2(OutputStream out) throws IOException //line-by-line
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
}

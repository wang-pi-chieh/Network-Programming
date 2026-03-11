import java.io.*;
import java.nio.charset.Charset;

public class ConvertEncoding {
    public static void main(String[] args) throws IOException {
        FileInputStream fis = new FileInputStream("lab02unicode.txt");
        InputStreamReader reader = new InputStreamReader(fis, Charset.forName("UTF-8"));

        FileOutputStream fos = new FileOutputStream("big5.txt");
        OutputStreamWriter writer = new OutputStreamWriter(fos, Charset.forName("Big5"));

        char[] buffer = new char[1024];
        int len;
        while ((len = reader.read(buffer)) != -1) {
            writer.write(buffer, 0, len);
        }

        reader.close();
        writer.close();
    }
}
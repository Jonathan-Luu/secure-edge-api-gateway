import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

// data store, as long as server is running, it remembers info here
public class RedisClient {
	public static void main (String[]args) throws Exception {
		try(var socket = new Socket("127.0.0.1", 21379)) {
			socket.setSoTimeout(3000);
			
			InputStream input = socket.getInputStream();
			OutputStream output = socket.getOutputStream();
			
			String key = "test:mykey";
			String cmd = "*2\r\n$4\r\nINCR\r\n$" + key.length() + "\r\n" + key + "\r\n";
			byte[] buffer = cmd.getBytes(StandardCharsets.US_ASCII);
			
			output.write(buffer);
			output.flush();
			
			var line = new ByteArrayOutputStream();
	        while (line.size() <= 1_024) {
	            int next = input.read();
	            if (next == -1) {
	                throw new EOFException("Backend response ended inside a line");
	            }
	            if (next == '\r') {
	                break;
	            }
	            line.write(next);
	        }
	        System.out.println(line.toString(StandardCharsets.US_ASCII));
		}
	}
}
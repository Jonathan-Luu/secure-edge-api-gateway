import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

// get information from domain quickly
public class WhoisClient {
	public static void main(String[] args) throws Exception {
		try(var socket = new Socket("127.0.0.1", 21043)) {
			socket.setSoTimeout(3000);
			
			// BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
			InputStream input = socket.getInputStream();
			// PrintWriter output = new PrintWriter(socket.getOutputStream(), true);
			OutputStream output = socket.getOutputStream();
			
			if( args.length > 0 ) {
				// output.println(args[0] + "\r\n");
				output.write((args[0] + "\r\n").getBytes(java.nio.charset.StandardCharsets.US_ASCII));
				output.flush();
			} else {
				System.out.println("No args");
				return;
			}
			
			/* ByteArrayOutputStream arrayOutput = new ByteArrayOutputStream();
			int character;
			while( (character = input.read()) != -1) {
				arrayOutput.write(character);
			} */
			
			ByteArrayOutputStream buffer = new ByteArrayOutputStream();
			byte[] chunk = new byte[1024];
			int bytesRead;
			while ((bytesRead = input.read(chunk)) != -1) {
			    buffer.write(chunk, 0, bytesRead);
			    if (buffer.size() > 8192) {
			        throw new IOException("WHOIS response too large");
			    }
			}
			String response = buffer.toString(StandardCharsets.US_ASCII);
			System.out.println(response);
			
			String[] lines = response.split("\n");
			String lastLine = lines[lines.length-1];
			int lastIndex = lastLine.lastIndexOf(':');
			if( lastIndex != -1 ) {
				String tier = lastLine.substring(lastIndex);
				System.out.println("Found tier: " + tier);
			}
			
		}
	}
}
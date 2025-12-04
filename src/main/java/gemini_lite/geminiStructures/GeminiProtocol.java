package gemini_lite.geminiStructures;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;

import gemini_lite.exceptions.GeminiProtocolSyntaxException;

public class GeminiProtocol {

    private static final String CRLF = "\r\n";
    private static final int URLLENGTHLIMIT = 1024;

    // client send method
    public static void send(String uri, OutputStream outputStream) throws IOException {
        String request = uri + CRLF;
        outputStream.write(request.getBytes());
        outputStream.flush();
    }
    // server method to receive request
    public static GeminiRequest receiveRequest(InputStream inputStream)
            throws GeminiProtocolSyntaxException, IOException, MalformedURLException, URISyntaxException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        int bit;
        while (true) {
            bit = inputStream.read();

            if (bit == -1) {
                throw new GeminiProtocolSyntaxException("Header ended before CRLF", 59);
            }
            if (bit == '\n') {
                throw new GeminiProtocolSyntaxException("Single CL", 59);
            }
            if (bit == '\r') {
                bit = inputStream.read();
                if (bit == '\n') {
                    return GeminiRequestParser.parse(new String(b.toByteArray(), StandardCharsets.UTF_8));
                } else {
                    throw new GeminiProtocolSyntaxException("CL does not follow CR", 59);
                }
            }
            b.write(bit);
            // length check 
            if (b.size() > URLLENGTHLIMIT) {
                throw new GeminiProtocolSyntaxException("URL is too long", 59);
            }
        }
    }
    // server method to send response too the client
    public static void sendResponse(OutputStream outputStream, GeminiReply reply) throws IOException {
        String header = reply.getStatusCode() + " " + reply.getMetaData() + CRLF;
        outputStream.write(header.getBytes(StandardCharsets.UTF_8));
        outputStream.flush();
        if (reply.getBody() != null) {
            // use OutputStreamWriter to handle character encoding 
            OutputStreamWriter networkWriter = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);
            char[] buffer = new char[4096];
            int charsRead;
            // stream data from the source to the socket
            try (Reader fileReader = reply.getBody()) {
                while ((charsRead = fileReader.read(buffer)) != -1) {
                    networkWriter.write(buffer, 0, charsRead);
                }
                networkWriter.flush();
            }
        }
    }
}

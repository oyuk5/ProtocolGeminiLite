package gemini_lite.geminiStructures;

import java.io.BufferedReader;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.net.MalformedURLException;
import java.net.SocketException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;

import gemini_lite.exceptions.GeminiProtocolSyntaxException;

public class GeminiProtocol {

    private static final String CRLF = "\r\n";
    private static final int URLLENGTHLIMIT = 1024;

    public static void send(String uri, OutputStream out) throws IOException {
        String request = uri + CRLF;
        out.write(request.getBytes());
        out.flush();
    }

    public static GeminiRequest receiveRequest(InputStream in)
            throws GeminiProtocolSyntaxException, IOException, MalformedURLException, URISyntaxException {
        BufferedReader br = new BufferedReader(new InputStreamReader(in, "UTF-8"));
        String url = br.readLine();

        if (url == null) {
            return null;
        }
        if (url.getBytes("UTF-8").length > URLLENGTHLIMIT) {
            throw new GeminiProtocolSyntaxException("URL too long", URLLENGTHLIMIT);
        }
        try {
            return GeminiRequestParser.parse(url);
        } catch (MalformedURLException e) {
            throw new IOException(e.getMessage());
        }

    }

    public static void sendResponse(OutputStream out, GeminiReply reply) throws IOException {
        String header = reply.getStatusCode() + " " + reply.getMetaData() + CRLF;
        out.write(header.getBytes(StandardCharsets.UTF_8));
        out.flush();

        if (reply.getBody() != null) {
            OutputStreamWriter networkWriter = new OutputStreamWriter(out, StandardCharsets.UTF_8);
            char[] buffer = new char[4096];
            int charsRead;
            try (Reader fileReader = reply.getBody()) {
                while ((charsRead = fileReader.read(buffer)) != -1) {
                    networkWriter.write(buffer, 0, charsRead);
                }
                networkWriter.flush();
            } catch (Exception e) {
                System.err.println("Error sending body: " + e.getMessage());
            }
        }
    }
}

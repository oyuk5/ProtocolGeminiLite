package gemini_lite.core;

import gemini_lite.exceptions.GeminiProtocolException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.Reader;
import java.net.Socket;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;

public class GeminiClientEngine {
    private final int REDIRECTLIMIT = 5;
    private final int PORTBYDEFAULT = 1958;

    public void getResource(String initialUrl, String input)
            throws GeminiProtocolException, URISyntaxException, IOException {
        String url = initialUrl;
        int redirectCnt = 0;
        while (true) {
            if (redirectCnt > REDIRECTLIMIT) {
                throw new GeminiProtocolException("Exceeded redirect count limit", 5);
            }
            redirectCnt++;

            URI uri = GeminiUriParser.parse(url);
            String host = uri.getHost();
            int port = uri.getPort() > -1 ? uri.getPort() : PORTBYDEFAULT;
            try (final var socket = new Socket(host, port)) {
                final var inputStream = socket.getInputStream();
                final var outputStream = socket.getOutputStream();
                GeminiRequest.send(uri, outputStream);
                GeminiReply reply = GeminiReplyParser.parse(inputStream);
                int status = reply.getStatusCode();
                String meta = reply.getMetaData();

                if (status >= 10 && status <= 19) {
                    continue;
                }
                if (status >= 20 && status <= 29) {
                    handleSuccess(reply);
                    return;
                }
                if (status >= 30 && status <= 39) {
                    continue;
                }
                if (status >= 40 && status <= 59) {
                    throw new GeminiProtocolException("Server Failure: " + meta, status);
                }

            }
        }
    }

private void handleSuccess(GeminiReply reply) throws IOException {
    
    System.out.println(reply.getStatusCode() + " " + reply.getMetaData()); 
    System.out.flush(); 

    Reader bodyReader = reply.getBody(); 

    if (bodyReader != null) { 
        try (PrintWriter writer = new PrintWriter(System.out)) {
            bodyReader.transferTo(writer); 
            writer.flush();
        }
    }
}
}   

package gemini_lite.core;

import gemini_lite.exceptions.GeminiProtocolException;

import java.io.IOException;
import java.net.Socket;
import java.net.URI;
import java.net.URISyntaxException;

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

            URI uri = GeminiUriParser.parse(url);
            String host = uri.getHost();
            int port = uri.getPort() > -1 ? uri.getPort() : PORTBYDEFAULT;

            try (final var socket = new Socket(host, port)) {
                final var inputStream = socket.getInputStream();
                final var outputStream = socket.getOutputStream();
                GeminiRequest.send(uri, outputStream);
                GeminiReply reply = GeminiReplyParser.parse(inputStream);

            }
        }
    }
}

package gemini_lite.core;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;

public class GeminiRequest {
    private static final String CRLF ="\r\n";
    private URI uri;



    public static void send(URI uri, OutputStream out) throws IOException {
        String request = uri.toASCIIString() + CRLF;
        out.write(request.getBytes());
        out.flush();
    }
}

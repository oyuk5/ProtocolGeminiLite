package gemini_lite.core;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;

public class GeminiRequest {
    private final String CRLF ="\r\n";
    private URI uri;

    public GeminiRequest(URI uri){
        this.uri =uri;
    }

    public void send(OutputStream out) throws IOException {
        String requestLine = this.uri.toASCIIString() + CRLF;
        out.write(requestLine.getBytes(StandardCharsets.UTF_8));
        out.flush();
    }
}

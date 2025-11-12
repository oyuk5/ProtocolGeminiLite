package gemini_lite.core;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

public class GeminiUriParser {
    private final String SCHEME = "gemini-lite://";
    public URI parse(String url) throws URISyntaxException, IOException {
        if (url.isEmpty()){
            throw new IOException("URL cannot be null");
        }
        if (url.startsWith(SCHEME)){
            throw new IOException("URL scheme must be: " + SCHEME);
        }

        URI uri = new URI(url);
        if (uri.getHost()==null){
            throw new IOException("URL must contain a hostname");
        }
        return uri;
    }
}

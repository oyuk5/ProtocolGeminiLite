package gemini_lite.core;

import gemini_lite.exceptions.GeminiProtocolSyntaxException;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

public class GeminiUriParser {
    private static final String SCHEME = "gemini-lite://";
    public static URI parse(String url) throws URISyntaxException, IOException {
        if (url.isEmpty()){
            throw new IOException("URL cannot be null");
        }
        if (!url.startsWith(SCHEME)){
            throw new GeminiProtocolSyntaxException("URL scheme must be: " + SCHEME);
        }

        URI uri = new URI(url);
        if (uri.getHost()==null){
            throw new GeminiProtocolSyntaxException("URL must contain a hostname");
        }
        return uri;
    }
}

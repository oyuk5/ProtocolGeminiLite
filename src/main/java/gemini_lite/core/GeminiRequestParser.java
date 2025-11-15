package gemini_lite.core;

import gemini_lite.exceptions.GeminiProtocolSyntaxException;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

import gemini_lite.exceptions.GeminiProtocolException;

public class GeminiRequestParser {
    private static final String SCHEME = "gemini-lite://";
    public static URI parse(String url) throws GeminiProtocolSyntaxException, URISyntaxException {
        if (url.isEmpty()){
            throw new GeminiProtocolSyntaxException("URL cannot be null",1);
        }
        if (!url.startsWith(SCHEME)){
            throw new GeminiProtocolSyntaxException("URL scheme must be: " + SCHEME,1);
        }

        URI uri = new URI(url);
        if (uri.getHost()==null){
            throw new GeminiProtocolSyntaxException("URL must contain a hostname",1);
        }
        return uri;
    }
}

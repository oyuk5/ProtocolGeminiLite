package gemini_lite.geminiStructures;

import gemini_lite.exceptions.GeminiProtocolSyntaxException;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

public class GeminiRequestParser {
    private static final String SCHEME = "gemini-lite://";

    public static GeminiRequest parse(String url)
            throws GeminiProtocolSyntaxException, URISyntaxException, MalformedURLException {
        if (url.isEmpty()) {
            throw new GeminiProtocolSyntaxException("URL cannot be null", 1);
        }
        if (!url.startsWith(SCHEME)) {
            throw new GeminiProtocolSyntaxException("URL scheme must be: " + SCHEME, 1);
        }

        URI uri = new URI(url);
        if (uri.getHost() == null) {
            throw new GeminiProtocolSyntaxException("URL must contain a hostname", 1);
        }
        if (uri.getUserInfo() != null) {
            throw new GeminiProtocolSyntaxException("UserInfo is not allowed", 59);
        }
        if (uri.getFragment() != null) {
            throw new GeminiProtocolSyntaxException("Fragments are not allowed", 59);
        }
        String host = uri.getHost();
        String path = uri.getPath();
        try {
            path = URLDecoder.decode(path, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new GeminiProtocolSyntaxException("URL decoding error", 59);
        }
        int port = uri.getPort() < 0 ? 1958 : uri.getPort();

        return new GeminiRequest(url, path, host, port);
    }
}

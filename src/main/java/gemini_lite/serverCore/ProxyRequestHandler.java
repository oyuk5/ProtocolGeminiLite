package gemini_lite.serverCore;

import java.net.URI;

import gemini_lite.geminiStructures.GeminiReply;
import gemini_lite.geminiStructures.GeminiRequest;

public class ProxyRequestHandler implements RequestHandler {
    @Override
    public GeminiReply handleRequest(GeminiRequest request) {
        String host = request.getHost();
        int port = request.getPort();
        return null;
    }
}

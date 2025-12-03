package gemini_lite.serverCore;

import gemini_lite.clientCore.GeminiClientEngine;
import gemini_lite.geminiStructures.GeminiReply;
import gemini_lite.geminiStructures.GeminiRequest;

public class ProxyRequestHandler implements RequestHandler {
    @Override
    public GeminiReply handleRequest(GeminiRequest request) {
        try {
            GeminiClientEngine client = new GeminiClientEngine();
            return client.getResource(request.getUrl(), null,true);

        } catch (Exception e) {
            return new GeminiReply(43, "Proxy error: " + e.getMessage(), null);
        }
    }
}

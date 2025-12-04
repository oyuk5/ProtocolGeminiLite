package gemini_lite.serverCore;

import gemini_lite.clientCore.GeminiClientEngine;
import gemini_lite.geminiStructures.GeminiReply;
import gemini_lite.geminiStructures.GeminiRequest;

public class ProxyRequestHandler implements RequestHandler {
    @Override
    //process proxy request
    public GeminiReply handleRequest(GeminiRequest request) {
        try {
            //instantiate the client engine to reuse it
            GeminiClientEngine client = new GeminiClientEngine();
            // invoke the client
            return client.getResource(request.getUrl(), null,true);

        } catch (Exception e) {
            // certain situations will result in code 43
            return new GeminiReply(43, "Proxy error: " + e.getMessage(), null);
        }
    }
}

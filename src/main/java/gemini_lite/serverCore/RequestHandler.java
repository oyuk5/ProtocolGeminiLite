package gemini_lite.serverCore;

import gemini_lite.geminiStructures.GeminiReply;
import gemini_lite.geminiStructures.GeminiRequest;

// interface that helps in proxy realization
public interface RequestHandler {
    GeminiReply handleRequest(GeminiRequest request);
}

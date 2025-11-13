package gemini_lite.exceptions;

import java.io.IOException;

public class GeminiProtocolSyntaxException extends IOException {
    public GeminiProtocolSyntaxException(String message) {
        super(message);
    }

    public GeminiProtocolSyntaxException(String message, Throwable cause) {
        super(message, cause);
    }

}

package gemini_lite.core;

import java.io.IOException;

public class ProtocolSyntaxException extends IOException {
    public ProtocolSyntaxException(String message) {
        super(message);
    }

    public ProtocolSyntaxException(String message, Throwable cause) {
        super(message, cause);
    }

}

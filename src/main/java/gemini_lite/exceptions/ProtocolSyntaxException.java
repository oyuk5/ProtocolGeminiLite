package gemini_lite.exceptions;

import java.io.IOException;

public class ProtocolSyntaxException extends IOException {
    public ProtocolSyntaxException(String message) {
        super(message);
    }

    public ProtocolSyntaxException(String message, Throwable cause) {
        super(message, cause);
    }

}

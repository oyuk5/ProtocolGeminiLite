package gemini_lite.exceptions;

import java.io.IOException;

public class GeminiProtocolSyntaxException extends IOException {
    private int exitCode;
    public GeminiProtocolSyntaxException(String message,int exitCode) {
        super(message);
    }

    public GeminiProtocolSyntaxException(String message, Throwable cause) {
        super(message, cause);
    }
    public int getExitCode(){
        return exitCode;
    }
}

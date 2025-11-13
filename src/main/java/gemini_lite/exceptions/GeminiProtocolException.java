package gemini_lite.exceptions;

public class GeminiProtocolException extends Exception{
    private int exitCode;

    public GeminiProtocolException(String exceptionMessage, int exitCode){
        super(exceptionMessage);
        this.exitCode = exitCode;
    }

    public int getExitCode(){
        return exitCode;
    }
}

package gemini_lite.geminiStructures;

import java.io.Reader;

public class GeminiReply {
    private final int statusCode;
    private final String metaData;
    private final Reader bodyReader;

    public GeminiReply(int statusCode, String metaData, Reader bodyReader) {
        this.statusCode = statusCode;
        this.metaData = metaData;
        this.bodyReader = bodyReader;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getMetaData() {
        return metaData;
    }

    public Reader getBody() {
        return bodyReader;
    }

}

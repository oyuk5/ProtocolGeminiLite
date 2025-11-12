package gemini_lite.core;

import java.io.InputStream;

public class GeminiReply {
    private final int statusCode;
    private final String metaData;
    private final InputStream body;

    public GeminiReply(int statusCode, String metaData, InputStream body){
        this.statusCode =statusCode;
        this.metaData = metaData;
        this.body = body;
    }
    public int getStatusCode(){
        return statusCode;
    }
    public String getMetaData(){
        return metaData;
    }
    public InputStream getBody(){
        return body;
    }
}

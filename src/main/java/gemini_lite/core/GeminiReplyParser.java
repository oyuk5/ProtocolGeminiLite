package gemini_lite.core;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.io.BufferedReader;
import java.io.IOException;

import gemini_lite.exceptions.GeminiProtocolException;
import gemini_lite.exceptions.GeminiProtocolSyntaxException;

public class GeminiReplyParser {
    public static GeminiReply parse(InputStream inputStream) throws IOException, GeminiProtocolSyntaxException, GeminiProtocolException{
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        String headString = reader.readLine();
        if (headString==null){
            throw new GeminiProtocolException("Server closed connection", 59);
        }

        if (headString.length()<3){
            throw new GeminiProtocolSyntaxException("Length of the server reply message is too short");
        }

        if (headString.charAt(2) != ' '){
            throw new GeminiProtocolSyntaxException("Third symbol in server reply is not a space");
        }
        
            String statusString = headString.substring(0, 2);
            int status = Integer.parseInt(statusString);
            String meta = headString.substring(3);
            
            if (status < 10 || status >= 60) {
                 throw new GeminiProtocolSyntaxException("Status code is not in range from 10 to 59");
            }
            boolean hasBody = (status >= 20 && status <= 29);

            return new GeminiReply(status, meta, hasBody ? reader : null);
    }
}

package gemini_lite.core;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import gemini_lite.exceptions.GeminiProtocolException;
import gemini_lite.exceptions.GeminiProtocolSyntaxException;

public class GeminiReplyParser {
    public static GeminiReply parse(InputStream inputStream) throws IOException, GeminiProtocolSyntaxException, GeminiProtocolException{
        //checkHeadStringTerminators(inputStream);
        //BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        //String head = reader.readLine();
        String head = readAndCheckHead(inputStream);

        if (head==null){
            throw new GeminiProtocolException("Server closed connection", 59);
        }

        if (head.length()<3){
            throw new GeminiProtocolSyntaxException("Length of the server reply message is too short");
        }

        if (head.charAt(2) != ' '){
            throw new GeminiProtocolSyntaxException("Third symbol in server reply is not a space");
        }
            String statusString = head.substring(0, 2);
            int status = Integer.parseInt(statusString);
            String meta = head.substring(3);
            
            if (status < 10 || status >= 60) {
                 throw new GeminiProtocolSyntaxException("Status code is not in range from 10 to 59");
            }
            boolean hasBody = (status >= 20 && status <= 29);

            return new GeminiReply(status, meta, hasBody ? reader : null);
    }

    private static String readAndCheckHead(InputStream inputStream) throws GeminiProtocolSyntaxException, IOException{
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        int bit;
        int cnt =0;
        while (true) { 
             bit = inputStream.read();
             cnt++;
            if (cnt>1024){
                throw new GeminiProtocolSyntaxException("Header is too long, can be maliscious");
            }
            if (bit == '\r'){
                bit = inputStream.read();
                cnt++;
                if (bit == '\n') {
                    return new String(b.toByteArray(), StandardCharsets.UTF_8);
                } else {
                    throw new GeminiProtocolSyntaxException("CN Does not follow CR");
                }
            }
            b.write(bit);
        }


    }

    
}

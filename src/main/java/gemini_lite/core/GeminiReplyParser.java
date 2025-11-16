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
    public static GeminiReply parse(InputStream inputStream)
            throws IOException, GeminiProtocolSyntaxException, GeminiProtocolException {
        String head = readAndCheckHead(inputStream);

        if (head == null) {
            throw new GeminiProtocolException("Server closed connection", 59);
        }
        int status;
        String meta;
        try {
            status = Integer.parseInt(head.substring(0, 2));
            meta = head.length() > 3 ? head.substring(3) : "";
            if (status >= 50 && status <= 59 && meta.trim().isEmpty()) {
                throw new GeminiProtocolException("CRLF immediately after 5x status code", status);
            }

        } catch (NumberFormatException e) {
            throw new GeminiProtocolSyntaxException("Problem with status code", 1);
        }

        if (head.length() < 3) {
            throw new GeminiProtocolSyntaxException("Length of the server reply message is too short", 1);
        }

        if (head.charAt(2) != ' ') {
            throw new GeminiProtocolSyntaxException("Third symbol in server reply is not a space", 1);
        }

        meta = head.substring(3);
        for (char c : meta.toCharArray()) {
            if ((c >= '\u0000' && c <= '\u001F') || (c >= '\u007F' && c <= '\u009F')) {
                throw new GeminiProtocolSyntaxException("Control charachters not permitted in prompt", 1);
            }
        }
        if (meta.length() == 1024)
            throw new GeminiProtocolSyntaxException("Meta is 1024 bytes long", 50);
        if (meta.length() > 1024)
            throw new GeminiProtocolSyntaxException("Meta is too long", 1);

        if (status < 10 || status >= 60) {
            throw new GeminiProtocolSyntaxException("Status code is not in range from 10 to 59", 1);
        }
        if (status >= 20 && status <= 29 && meta.trim().isEmpty()) {
            throw new GeminiProtocolSyntaxException("Empty mimetype on success response", 1);
        }
        boolean hasBody = (status >= 20 && status <= 29);
        InputStreamReader bodyReader = hasBody ? new InputStreamReader(inputStream, StandardCharsets.UTF_8) : null;
        return new GeminiReply(status, meta, bodyReader);
    }

    private static String readAndCheckHead(InputStream inputStream) throws GeminiProtocolSyntaxException, IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        int bit;
        while (true) {
            bit = inputStream.read();

            if (bit == -1) {
                throw new GeminiProtocolSyntaxException("Header ended before CRLF", 1);
            }
            if (bit == '\r') {
                bit = inputStream.read();
                if (bit == '\n') {
                    return new String(b.toByteArray(), StandardCharsets.UTF_8);
                } else {
                    throw new GeminiProtocolSyntaxException("CL Does not follow CR", 1);
                }
            }
            b.write(bit);
            if (b.size() > 1100) {
                throw new GeminiProtocolSyntaxException("Header is too long, can be maliscious", 1);
            }
        }

    }

}

package gemini_lite.core;

import gemini_lite.exceptions.GeminiProtocolException;

import java.io.BufferedReader;
import java.io.Console;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.Reader;
import java.net.Socket;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import gemini_lite.exceptions.GeminiProtocolSyntaxException;

public class GeminiClientEngine {
    private final int REDIRECTLIMIT = 5;
    private final int PORTBYDEFAULT = 1958;

    public void getResource(String initialUrl, String input)
            throws GeminiProtocolException, URISyntaxException, IOException {
        String url = initialUrl;
        int redirectCnt = 0;
        while (true) {
            if (redirectCnt >= REDIRECTLIMIT) {
                throw new GeminiProtocolException("Exceeded redirect count limit", 5);
            }
            redirectCnt++;

            URI uri = GeminiRequestParser.parse(url);
            String host = uri.getHost();
            int port = uri.getPort() > -1 ? uri.getPort() : PORTBYDEFAULT;
            try (final var socket = new Socket(host, port)) {
                final var inputStream = socket.getInputStream();
                final var outputStream = socket.getOutputStream();
                GeminiRequest.send(uri, outputStream);
                GeminiReply reply = GeminiReplyParser.parse(inputStream);
                int status = reply.getStatusCode();
                String meta = reply.getMetaData();

                if (status >= 10 && status <= 19) {
                    url = handleInputRequest(uri, status, meta, input);
                    continue;   
                }
                if ((status >= 20 && status <= 29)) {
                    handleSuccess(reply);
                    socket.close();
                    inputStream.close();
                    outputStream.close();
                    System.exit(6);
                }
                if (status >= 30 && status <= 39) {
                    url = handleRedirect(meta, uri);
                    continue;
                }
                if (status >= 40 && status <= 59) {
                    throw new GeminiProtocolException("Server Failure: " + meta, status);
                }
                System.exit(8);

            }
        }
    }

    private String handleInputRequest(URI originalUri, int statusCode, String prompt, String inputArg)
            throws IOException {
        String input = inputArg;

        if (input == null) {
            Console console = System.console();
            if (console != null) {
                if (statusCode == 11) {
                    input = new String(console.readPassword("%s (hidden): : ", prompt));
                } else {
                    input = console.readLine("%s: ", prompt);
                }
            } else {
                System.out.print(prompt + ": ");
                try (Scanner scanner = new Scanner(System.in)) {
                    input = scanner.nextLine();
                }
            }
        }

        String encodedInput = URLEncoder.encode(input, StandardCharsets.UTF_8);
        try {
            String newQuery = encodedInput;
            return new URI(
                    originalUri.getScheme(),
                    originalUri.getUserInfo(),
                    originalUri.getHost(),
                    originalUri.getPort(),
                    originalUri.getRawPath(),
                    newQuery,
                    null).toASCIIString();

        } catch (URISyntaxException e) {
            throw new IOException("Failed to append input to URL due to syntax error: " + e.getMessage());
        }
    }

    private void handleSuccess(GeminiReply reply) throws IOException {

        System.out.println(reply.getStatusCode() + " " + reply.getMetaData());

        Reader bodyReader = reply.getBody();

        if (bodyReader != null) {
            try (PrintWriter writer = new PrintWriter(System.out)) {
                bodyReader.transferTo(writer);
                writer.flush();
            }
        }
         System.out.flush();
    }

    private String handleRedirect(String newUrl, URI oldUrl) throws GeminiProtocolSyntaxException, URISyntaxException, GeminiProtocolException {
       if (newUrl == null ) {
            throw new GeminiProtocolException("Redirect without Location", 53);
        }
        
            String target = oldUrl.resolve(newUrl).toASCIIString();
            GeminiRequestParser.parse(target);
            return target;
    }
    
}
    


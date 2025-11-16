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
    private final int SLOWDOWNLIMIT = 20;

    public void getResource(String initialUrl, String input)
            throws GeminiProtocolException, URISyntaxException, IOException {
        String url = initialUrl;
        int redirectCnt = 0;
        int slowDownCnt = 0;
        long delay = 1000;
        while (true) {
            if (redirectCnt >= REDIRECTLIMIT) {
                throw new GeminiProtocolException("Exceeded redirect count limit", 1);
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
                int statusGroup = status / 10;
                String meta = reply.getMetaData();

                if (statusGroup == 1) {
                    url = handleInputRequest(uri, input);
                    continue;
                }
                if ((statusGroup == 2)) {
                    handleSuccess(reply);
                    return;
                }
                if (statusGroup == 3) {
                    url = handleRedirect(meta, uri);
                    continue;
                }
                if (statusGroup == 4 || statusGroup == 5) {
                    //slow down
                    if (status == 44) {

                        if (++slowDownCnt>SLOWDOWNLIMIT){
                            throw new GeminiProtocolException("Maximum limit of slow down tries reached", status);
                        }
                        try {
                            Thread.sleep(delay);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            throw new IOException("Thread was interrupted during sleep", e);
                        }
                        delay = delay * 2;
                        continue;
                    }
                    throw new GeminiProtocolException("Server Failure: " + meta, status);
                }

            }
        }
    }

    private String handleInputRequest(URI originalUri, String inputArg)
            throws IOException {
        String input = inputArg;

        if (input == null) {
            try (var scanner = new java.util.Scanner(System.in)) {
                input = scanner.nextLine();
            }
        }
        String encodedInput = URLEncoder.encode(input, StandardCharsets.UTF_8).replace("+", "%20");
        StringBuilder sb = new StringBuilder();
        sb.append(originalUri.getScheme()).append("://");
        sb.append(originalUri.getAuthority());
        sb.append(originalUri.getRawPath() == null ? "" : originalUri.getRawPath());
        sb.append("?").append(encodedInput);

        return sb.toString();
    }

    private void handleSuccess(GeminiReply reply) throws IOException {
        Reader bodyReader = reply.getBody();
        if (bodyReader != null) {
            PrintWriter writer = new PrintWriter(System.out);
            bodyReader.transferTo(writer);
            writer.flush();
            System.out.flush();
        }
    }

    private String handleRedirect(String newUrl, URI oldUrl)
            throws GeminiProtocolSyntaxException, URISyntaxException, GeminiProtocolException {
        if (newUrl == null) {
            throw new GeminiProtocolException("Redirect without Location", 53);
        }

        String target = oldUrl.resolve(newUrl).toASCIIString();
        return target;
    }

}

package gemini_lite.clientCore;

import gemini_lite.exceptions.GeminiProtocolException;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.Reader;
import java.net.Socket;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import gemini_lite.exceptions.GeminiProtocolSyntaxException;
import gemini_lite.geminiStructures.GeminiProtocol;
import gemini_lite.geminiStructures.GeminiReply;
import gemini_lite.geminiStructures.GeminiReplyParser;
import gemini_lite.geminiStructures.GeminiRequest;
import gemini_lite.geminiStructures.GeminiRequestParser;

public class GeminiClientEngine {
    private final int REDIRECTLIMIT = 5;
    private final int SLOWDOWNLIMIT = 20;

    public GeminiReply getResource(String initialUrl, String input, boolean isProxy)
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

            GeminiRequest geminiRequest = GeminiRequestParser.parse(url);
            String host = geminiRequest.getHost();
            int port = geminiRequest.getPort();
            String proxyEnv = System.getenv("GEMINI_LITE_PROXY");
            if (proxyEnv != null) {
                String[] parts = proxyEnv.split(":");
                if (parts.length == 2) {
                    try {
                        host = parts[0];
                        port = Integer.parseInt(parts[1]);
                    } catch (NumberFormatException e) {
                        System.err.println("Invalid proxy port");
                    }
                }
            }
            Socket socket = new Socket(host, port);
            try {
                final var inputStream = socket.getInputStream();
                final var outputStream = socket.getOutputStream();
                GeminiProtocol.send(geminiRequest.getUrl(), outputStream);
                GeminiReply reply = GeminiReplyParser.parse(inputStream);
                int status = reply.getStatusCode();
                int statusGroup = status / 10;
                String meta = reply.getMetaData();
                URI uri = new URI(geminiRequest.getUrl());
                if (statusGroup == 1) {
                    if (!isProxy) {
                        socket.close();
                        url = handleInputRequest(uri, input);
                        continue;
                    } else {
                        return reply;
                    }
                }
                if ((statusGroup == 2)) {
                    handleSuccess(reply);
                    return reply;
                }
                if (statusGroup == 3) {
                    socket.close();
                    url = handleRedirect(meta, uri);
                    continue;
                }
                if (statusGroup == 4 || statusGroup == 5) {
                    // slow down
                    if (status == 44) {
                        socket.close();
                        if (++slowDownCnt > SLOWDOWNLIMIT) {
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
                    return reply;
                }
                return reply;
            } catch (Exception e) {
                socket.close();
                throw e;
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

package gemini_lite.clientCore;

import gemini_lite.exceptions.GeminiProtocolException;
import java.io.IOException;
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
        long delay = 1000; //initial delay for slow down
        while (true) {
            GeminiRequest geminiRequest = GeminiRequestParser.parse(url);
            String host = geminiRequest.getHost();
            int port = geminiRequest.getPort();
            //check if the GEMINI_LITE_PROXY environment is set, if set connect to Proxy's Ip   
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
            //establish TCP connection
            Socket socket = new Socket(host, port);
            try {
                final var inputStream = socket.getInputStream();
                final var outputStream = socket.getOutputStream();
                // send the request
                GeminiProtocol.send(geminiRequest.getUrl(), outputStream);
                // parse server's reply
                GeminiReply reply = GeminiReplyParser.parse(inputStream);
                int status = reply.getStatusCode();
                int statusGroup = status / 10;
                String meta = reply.getMetaData();
                URI uri = new URI(geminiRequest.getUrl());
                // handle statuscodes 1x
                if (statusGroup == 1) {
                    if (!isProxy) {
                        // if we are a Client, we andle input locally
                        socket.close();
                        url = handleInputRequest(uri, input);
                        // restart loop with new url
                        continue;
                    } else {
                        return reply;
                    }
                }
                // handle statuscodes 2x (succes)
                if ((statusGroup == 2)) {
                    // it is success, so just return the reply
                    return reply;
                }
                // handle statuscodes 3x (redirects)
                if (statusGroup == 3) {
                    // check for 5 consecuent redirects
                    if (redirectCnt >= REDIRECTLIMIT) {
                        socket.close();
                        throw new GeminiProtocolException("Exceeded redirect count limit", 1);
                    }
                    redirectCnt++;
                    socket.close();
                    // resolve the new location
                    url = handleRedirect(meta, uri);
                    continue;//restart loop with the new url
                }
                // handle statuscodes 4x and 5x
                if (statusGroup == 4 || statusGroup == 5) {
                    // slow down
                    if (status == 44) {
                        socket.close();
                        // too many tries 
                        if (++slowDownCnt > SLOWDOWNLIMIT) {
                            throw new GeminiProtocolException("Maximum limit of slow down tries reached", status);
                        }
                        // exponential backoff strategy
                        try {
                            Thread.sleep(delay);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            throw new IOException("Thread was interrupted during sleep", e);
                        }
                        delay = delay * 2;
                        continue;
                    }
                    // for status codes  4x and 5x
                    return reply;
                }
            } catch (GeminiProtocolException | IOException | URISyntaxException e) {
                socket.close();
                throw e;
            }
        }
    }

    // handle of 10/11 status codes( Input from command line)
    private String handleInputRequest(URI originalUri, String inputArg)
            throws IOException {
        String input = inputArg;
        // if no input - read from console
        if (input == null) {
            try (var scanner = new java.util.Scanner(System.in)) {
                input = scanner.nextLine();
            }
        }
        //encode the input, space encodes as %20
        String encodedInput = URLEncoder.encode(input, StandardCharsets.UTF_8).replace("+", "%20");
        // reconstruct the input
        StringBuilder sb = new StringBuilder();
        sb.append(originalUri.getScheme()).append("://");
        sb.append(originalUri.getAuthority());
        sb.append(originalUri.getRawPath() == null ? "" : originalUri.getRawPath());
        sb.append("?").append(encodedInput);

        return sb.toString();
    }

    // handles status code 3x 
    private String handleRedirect(String newUrl, URI oldUrl)
            throws GeminiProtocolSyntaxException, URISyntaxException, GeminiProtocolException {
                // check if there is no location 
        if (newUrl == null) {
            throw new GeminiProtocolException("Redirect without Location", 53);
        }
        // replace full URL or path
        String target = oldUrl.resolve(newUrl).toASCIIString();
        return target;
    }

}

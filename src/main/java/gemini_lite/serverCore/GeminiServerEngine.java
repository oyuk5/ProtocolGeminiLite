package gemini_lite.serverCore;

import gemini_lite.exceptions.GeminiProtocolSyntaxException;
import gemini_lite.geminiStructures.GeminiProtocol;
import gemini_lite.geminiStructures.GeminiRequest;
import gemini_lite.geminiStructures.GeminiReply;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URISyntaxException;

public class GeminiServerEngine {
    private final int port;
    private final RequestHandler requestHandler; 

    public GeminiServerEngine(int port, RequestHandler requestHandler) {
        this.port = port;
        this.requestHandler = requestHandler;
    }
    // main method for server start
    public void start() {
        // open the server socket
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            // infinite loop to serve all requests one by one
            while (true) {
                try {
                    try (Socket clientSocket = serverSocket.accept()) {
                        try {
                            processClientConnection(clientSocket);
                        } catch (GeminiProtocolSyntaxException e) {
                            sendError(clientSocket, e.getExitCode(), "Bad request");
                        } catch (URISyntaxException e) {
                            sendError(clientSocket, 59, "Bad URI");
                        } catch (Exception e) {
                            System.err.println(e.getMessage());
                        }
                    }
                } catch (IOException e) {
                    System.err.println(e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }
    // handle a single client connection
    private void processClientConnection(Socket clientSocket)
            throws IOException, GeminiProtocolSyntaxException, URISyntaxException {
        // receive request
        GeminiRequest request = GeminiProtocol.receiveRequest(clientSocket.getInputStream());
        if (request == null) {
            return;
        }
        // generate reply
        GeminiReply reply = requestHandler.handleRequest(request);
        // send it back to the client
        GeminiProtocol.sendResponse(clientSocket.getOutputStream(), reply);
    }
        // send error to client when it occurs
    private void sendError(Socket socket, int status, String meta) {
        try {
            GeminiReply errorReply = new GeminiReply(status, meta, null);
            GeminiProtocol.sendResponse(socket.getOutputStream(), errorReply);
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }
}
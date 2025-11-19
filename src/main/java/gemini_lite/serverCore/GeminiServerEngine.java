package gemini_lite.serverCore;

import gemini_lite.exceptions.GeminiProtocolSyntaxException;
import gemini_lite.geminiStructures.GeminiProtocol;
import gemini_lite.geminiStructures.GeminiRequest;
import gemini_lite.geminiStructures.GeminiReply;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URISyntaxException;
import java.nio.file.Path;

public class GeminiServerEngine {
    private final int port;
    private final FileRequestHandler fileHandler;

    public GeminiServerEngine(int port, Path rootPath) throws IOException {
        this.port = port;
        this.fileHandler = new FileRequestHandler(rootPath);
    }

    public void start() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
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

    private void processClientConnection(Socket clientSocket)
            throws IOException, GeminiProtocolSyntaxException, URISyntaxException {
        GeminiRequest request = GeminiProtocol.receiveRequest(clientSocket.getInputStream());
        if (request == null) {
            return;
        }

        GeminiReply reply = fileHandler.handleRequest(request);
        GeminiProtocol.sendResponse(clientSocket.getOutputStream(), reply);
    }

    private void sendError(Socket socket, int status, String meta) {
        try {
                GeminiReply errorReply = new GeminiReply(status, meta, null);
                GeminiProtocol.sendResponse(socket.getOutputStream(), errorReply);
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }
}
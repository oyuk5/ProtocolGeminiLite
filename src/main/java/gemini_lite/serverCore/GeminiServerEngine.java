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

    public GeminiServerEngine(int port, Path rootPath) {
        this.port = port;
        this.fileHandler = new FileRequestHandler(rootPath);
    }

    public void start() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server started on port " + port);

            while (true) {
                try {
                    try (Socket clientSocket = serverSocket.accept()) {
                        processClientConnection(clientSocket);

                    }
                } catch (IOException | URISyntaxException e) {
                    System.err.println("Client processing error: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.exit(1);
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
}
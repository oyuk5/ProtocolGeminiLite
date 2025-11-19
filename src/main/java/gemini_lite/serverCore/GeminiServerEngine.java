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

    public void start() throws IOException, GeminiProtocolSyntaxException, URISyntaxException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (true) {
                try (Socket clientSocket = serverSocket.accept()) {
                    processClientConnection(clientSocket);
                }
            }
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
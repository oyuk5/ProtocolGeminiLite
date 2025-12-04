package gemini_lite.serverCore;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import gemini_lite.geminiStructures.GeminiReply;
import gemini_lite.geminiStructures.GeminiRequest;

public class FileSystemRequestHandler implements RequestHandler {
    private final String INDEX = "index.gmi";
    private final Path root;

    public FileSystemRequestHandler(Path docRoot) {
        this.root = docRoot;
    }

    @Override
    public GeminiReply handleRequest(GeminiRequest request) {
        String urlPath = request.getPath();

        if (urlPath == null || urlPath.equals("/")) {
            urlPath = "/" + INDEX;
        }
        String relativePath = urlPath.startsWith("/") ? urlPath.substring(1) : urlPath;
        Path file = root.resolve(relativePath).normalize();

        if (!file.startsWith(root)) {
            return new GeminiReply(51, "Not Found", null);
        }

        if (Files.notExists(file)) {
            return new GeminiReply(51, "Not Found", null);
        }
        if (Files.isDirectory(file)) {
            file = file.resolve(INDEX);
            if (Files.notExists(file)) {
                return new GeminiReply(51, "Not Found", null);
            }
        }
        return createFileReply(file);
    }

    private GeminiReply createFileReply(Path file) {
        if (file.getFileName() != null && file.getFileName().toString().length() > 255) {
            return new GeminiReply(51, "File not found", null);
        }
        try {
            String mime;
            if (file.toString().toLowerCase().endsWith(".gmi")) {
                mime = "text/gemini";
            } else {
                mime = "text/plain";
            }

            return new GeminiReply(20, mime, Files.newBufferedReader(file, StandardCharsets.UTF_8));
        } catch (IOException e) {
            return new GeminiReply(59, "File Error", null);
        }
    }
}
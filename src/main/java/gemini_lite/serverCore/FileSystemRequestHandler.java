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
    //processes the incoming request to find the corresponding file, returns Status 20 with content, or Status 51 (Not Found)
    public GeminiReply handleRequest(GeminiRequest request) {
        String urlPath = request.getPath();
        //map empty path or "/" to index.gmi
        if (urlPath == null || urlPath.equals("/")) {
            urlPath = "/" + INDEX;
        }
        //remove leading slash to make it relative to the root
        String relativePath = urlPath.startsWith("/") ? urlPath.substring(1) : urlPath;
        Path file = root.resolve(relativePath).normalize();
        //ensure that the resolved path starts with the root directory
        if (!file.startsWith(root)) {
            return new GeminiReply(51, "Not Found", null);
        }

        if (Files.notExists(file)) {
            return new GeminiReply(51, "Not Found", null);
        }
        // handle directories, if it is a folder look for index.gmi
        if (Files.isDirectory(file)) {
            file = file.resolve(INDEX);
            if (Files.notExists(file)) {
                return new GeminiReply(51, "Not Found", null);
            }
        }
        return createFileReply(file);
    }

    private GeminiReply createFileReply(Path file) {
        //check length to return 51 (Not Found) instead of 59 (File Error), because we can't open file longer than 255 symbols
        if (file.getFileName() != null && file.getFileName().toString().length() > 255) {
            return new GeminiReply(51, "File Not Found", null);
        }
        try {
            // determine mime type
            String mime;
            if (file.toString().toLowerCase().endsWith(".gmi")) {
                mime = "text/gemini";
            } else {
                mime = "text/plain";
            }

            return new GeminiReply(20, mime, Files.newBufferedReader(file, StandardCharsets.UTF_8));
        } catch (IOException e) {
            // if the file xists but we can't read it
            return new GeminiReply(59, "File Error", null);
        }
    }
}
package gemini_lite.geminiStructures;

public class GeminiRequest {
    private final String url;
    private final String path;
    private final String host;
    private final int port;

    public GeminiRequest(String url, String path, String host, int port) {
        this.url = url;
        this.path = path;
        this.host = host;
        this.port = port;
    }

    public String getUrl() {
        return url;
    }

    public String getPath() {
        return path;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }
}

package gemini_lite.geminiStructures;

public class GeminiRequest {
    public final String url;
    public final String path;
    public final String host;
    public final int port;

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

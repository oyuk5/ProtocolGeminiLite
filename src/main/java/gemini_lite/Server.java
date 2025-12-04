package gemini_lite;

import java.nio.file.Paths;
import gemini_lite.serverCore.GeminiServerEngine;
import java.nio.file.Path;
import gemini_lite.exceptions.GeminiProtocolException;
import gemini_lite.serverCore.FileSystemRequestHandler;

public class Server {
    private static final int DEFAULTPORT = 1958;
    private static Path path;
    private static int port;

    public static void main(String[] args) {
        try {
            checkArgsStructure(args);
            parseArgs(args);
            //create the engine with a FileSystemRequestHandler to differentiate from proxy
            GeminiServerEngine engine = new GeminiServerEngine(port, new FileSystemRequestHandler(path));
            // start the server
            engine.start();
        } catch (GeminiProtocolException e) {
            System.exit(e.getExitCode());
        } catch (Exception e) {
            System.exit(1);
        }
    }
    // converts args into a Path object
    private static void parseArgs(String[] args) throws GeminiProtocolException {
        // resolve relative paths
        path = Paths.get(args[0]).toAbsolutePath().normalize();

        if (args.length > 1) {
            try {
                port = Integer.parseInt(args[1]);
                // invalid port
                if (port < 1 || port > 65535) {
                    throw new GeminiProtocolException("Port must be between 1 and 65535", port);
                }
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid port number: " + args[1]);
            }
        } else {
            port = DEFAULTPORT;
        }
    }
    
    private static void checkArgsStructure(String[] args)throws GeminiProtocolException {
        if (args.length == 0 || args.length > 2) {
            throw  new GeminiProtocolException("Use: java -cp target/bcs2110-2025.jar gemini_lite.Server <directory> [<port>]", 1);
        }
    }
}
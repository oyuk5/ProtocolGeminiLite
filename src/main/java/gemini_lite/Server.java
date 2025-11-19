package gemini_lite;

import java.nio.file.Paths;

import gemini_lite.serverCore.GeminiServerEngine;

import java.nio.file.Path;

import gemini_lite.exceptions.GeminiProtocolException;
import gemini_lite.exceptions.GeminiProtocolSyntaxException;

public class Server {
    private static final int DEFAULTPORT = 1958;
    private static Path path;
    private static int port;

    public static void main(String[] args) {
        try {
            checkArgsStructure(args);
            parseArgs(args);
            GeminiServerEngine engine = new GeminiServerEngine(port, path);
            engine.start();
        } 
        catch (GeminiProtocolSyntaxException e) {
            System.err.println("Syntax Error (Code " + e.getExitCode() + "): " + e.getMessage());
            System.exit(e.getExitCode());
        }
        catch (GeminiProtocolException e) {
            System.err.println("Protocol Error (Code " + e.getExitCode() + "): " + e.getMessage());
            System.exit(e.getExitCode());
        } catch (Exception e) {
            System.err.println("Unexpected Error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static void parseArgs(String[] args) throws GeminiProtocolException {
        path = Paths.get(args[0]).toAbsolutePath().normalize();

        if (args.length > 1) {
            try {
                port = Integer.parseInt(args[1]);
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

    private static void checkArgsStructure(String[] args) {
        if (args.length == 0 || args.length > 2) {
            System.err.println("Use: java -cp target/bcs2110-2025.jar gemini_lite.Server <directory> [<port>]");
            System.exit(1);
        }
    }
}
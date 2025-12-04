package gemini_lite;

import gemini_lite.serverCore.GeminiServerEngine;
import gemini_lite.serverCore.ProxyRequestHandler;

public class Proxy {
    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: java -cp target/bcs2110-2025.jar gemini_lite.Proxy <port>");
            System.exit(1);
        }
        try {
            int port = Integer.parseInt(args[0]);
            //initialize the engine with the proxy request handler
            GeminiServerEngine engine = new GeminiServerEngine(port, new ProxyRequestHandler());
            // start the listener loop
            engine.start();
        } catch (NumberFormatException e) {
            System.err.println("Invalid port number or format: " + args[0]);
            System.exit(1);
        } catch (Exception e) {
            System.exit(1);
        }
    }
}
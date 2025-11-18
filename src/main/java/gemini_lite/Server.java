package gemini_lite;

import java.nio.file.Paths;
import java.nio.file.Path;

public class Server {
    private static final int DEFAULTPORT = 1958;
    public static void main(String[] args){
        checkArgsStructure(args);
        Path path = Paths.get(args[0]).toAbsolutePath().normalize();
        int port;
        if (args.length >1){
            try {
                port = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid port number");
            }
        }
        else port = DEFAULTPORT;

    }
        private static void checkArgsStructure(String[] args) {
        if (args.length == 0 || args.length > 2) {
            System.err.println("Use the right structure for gemini_light protocol: java -cp target/bcs2110-2025.jar gemini_lite.Server <URL> [<port>]");
            System.exit(1);
        }
    }
}

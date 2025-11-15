package gemini_lite;


import java.io.IOException;
import java.net.URISyntaxException;

import gemini_lite.core.GeminiClientEngine;
import gemini_lite.exceptions.GeminiProtocolException;
import gemini_lite.exceptions.GeminiProtocolSyntaxException;

public class Client {

    public static void main(String[] args) {
        new Client().run(args);
    }

    public void run(String[] args) {
        checkArgsStructure(args);
        String initialUrl = args[0];
        String optionalInput = args.length > 1 ? args[1] : null;
        GeminiClientEngine engine = new GeminiClientEngine();

        try {
            engine.getResource(initialUrl, optionalInput);
            System.out.flush();
            System.exit(0);
        } catch (GeminiProtocolException e) {
            System.exit(e.getExitCode());
        }
        catch(GeminiProtocolSyntaxException e){
            System.exit(e.getExitCode());
        }
        catch(IOException | URISyntaxException e){
            System.exit(1);
        }
    }


    private void checkArgsStructure(String[] args) {
        if (args.length == 0 || args.length > 2) {
            System.err.println("Use the right structure for gemini_light protocol: java -cp target/bcs2110-2025.jar gemini_lite.Client <URL> [<input>]");
            System.exit(1);
        }
    }
}
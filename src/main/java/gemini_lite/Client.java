package gemini_lite;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.Reader;
import java.net.URISyntaxException;

import gemini_lite.clientCore.GeminiClientEngine;
import gemini_lite.exceptions.GeminiProtocolException;
import gemini_lite.exceptions.GeminiProtocolSyntaxException;
import gemini_lite.geminiStructures.GeminiReply;

public class Client {

    public static void main(String[] args) {

        try {
            checkArgsStructure(args);
            String initialUrl = args[0];
            String optionalInput = args.length > 1 ? args[1] : null;
            GeminiClientEngine engine = new GeminiClientEngine();
            GeminiReply reply = engine.getResource(initialUrl, optionalInput, false);
            int status = reply.getStatusCode();
            if (status >= 40 && status <= 59) {
                System.exit(status);
            }
            handleSuccess(reply);
            System.out.flush();
            System.exit(0);
        } catch (GeminiProtocolException e) {
            System.exit(e.getExitCode());
        } catch (GeminiProtocolSyntaxException e) {
            System.exit(e.getExitCode());
        } catch (IOException | URISyntaxException e) {
            System.exit(1);
        }
    }

    private static void checkArgsStructure(String[] args) throws GeminiProtocolException {
        if (args.length == 0 || args.length > 2) {
            throw new GeminiProtocolException(
                    "Use the right structure for gemini_light protocol: java -cp target/bcs2110-2025.jar gemini_lite.Client <URL> [<input>]",
                    1);
        }
    }

    private static void handleSuccess(GeminiReply reply) throws IOException {
        Reader bodyReader = reply.getBody();
        if (bodyReader != null) {
            PrintWriter writer = new PrintWriter(System.out);
            bodyReader.transferTo(writer);
            writer.flush();
            System.out.flush();
        }
    }
}
package com.bureauveritas.control;

import com.bureauveritas.BurpApi;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.*;
import java.nio.file.Files;
import java.util.concurrent.TimeUnit;

public class JqCliTransformer implements iTreeTransformer {
    private static String jqCommand = "jq";
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public JsonNode transformAsJsonNode(JsonNode jsonNode, String query) {
        return mapper.readTree(transformAsString(jsonNode, query));
    }

    @Override
    public String transformAsString(JsonNode jsonNode, String query) {
        String jsonString = mapper.writeValueAsString(jsonNode);

        File tempFile = null;
        try {
            // Save query to temp file for high cross-platform compatibility
            tempFile = File.createTempFile("jq-query-", ".jq");
            Files.writeString(tempFile.toPath(), query);

            // Read query from file
            ProcessBuilder pb = new ProcessBuilder(jqCommand, "-c", "-f", tempFile.getAbsolutePath());
            pb.redirectErrorStream(true);

            // jq listens on stdin, which we write to
            Process process = pb.start();
            try (OutputStream stdin = process.getOutputStream();
                 BufferedWriter stdinWriter = new BufferedWriter(new OutputStreamWriter(stdin))) {
                stdinWriter.write(jsonString);
            }

            if (!process.waitFor(5, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                throw new Exception("jq timed out");
            }

            String output = new String(process.getInputStream().readAllBytes());

            int exitCode = process.exitValue();
            if (exitCode != 0) {
                throw new Exception("jq failed: " + output);
            }

            return output.trim();
        }
        catch (Exception e) {
            BurpApi.getInstance().logging().logToError(e);
            return e.toString();
        }
        finally {
            if (tempFile != null) {
                tempFile.delete();
            }
        }
    }
}

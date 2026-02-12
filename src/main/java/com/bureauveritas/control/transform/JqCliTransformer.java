package com.bureauveritas.control.transform;

import com.bureauveritas.BurpApi;
import com.bureauveritas.model.MutableTreeNodeWithKey;

import java.io.*;
import java.nio.file.Files;
import java.util.concurrent.TimeUnit;

public class JqCliTransformer extends AbstractTreeTransformer {
    private static String jqCommand = "jq";

    @Override
    public String transformAsString(MutableTreeNodeWithKey treeNode, String query) {
        BurpApi.getInstance().logging().logToOutput("jq transform");
        String jsonString = jsonMapper.writeValueAsString(treeNode.getJsonNode());
        BurpApi.getInstance().logging().logToOutput("jsonString: " + jsonString);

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
                 BufferedWriter stdinWriter = new BufferedWriter(new OutputStreamWriter(stdin))
            ) {
                stdinWriter.write(jsonString);
            }

            if (!process.waitFor(5, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                throw new Exception("jq timed out (5 seconds)");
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

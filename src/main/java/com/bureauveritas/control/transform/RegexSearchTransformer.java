package com.bureauveritas.control.transform;

import com.bureauveritas.BurpApi;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.StringNode;

import java.util.regex.Pattern;

public class RegexSearchTransformer extends AbstractTreeTransformer {
    @Override
    public JsonNode transformAsJsonNode(JsonNode jsonNode, String query) {
        try {
            return transformAsJsonNodeBfs(jsonNode, Pattern.compile(query));
        }
        catch (Exception e) {
            BurpApi.getInstance().logging().logToError(e);
            return new StringNode(e.toString());
        }
    }

    private JsonNode transformAsJsonNodeBfs(JsonNode jsonNode, Pattern regex) {
        switch (jsonNode.getNodeType()) {
            case OBJECT: case ARRAY: {

            }

        }
        for (JsonNode childNode : jsonNode) {

        }
        return null;
    }

    @Override
    public String transformAsString(JsonNode jsonNode, String query) {
        return transformAsJsonNode(jsonNode, query).asString();
    }
}

package com.bureauveritas.control.transform;

import com.bureauveritas.BurpApi;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.StringNode;

import java.util.regex.Pattern;

abstract public class AbstractTreeTransformer implements iTreeTransformer {
    protected final ObjectMapper jsonMapper = new ObjectMapper();

    @Override
    public JsonNode transformAsJsonNode(JsonNode jsonNode, String query) {
        try {
            return jsonMapper.readTree(transformAsString(jsonNode, query));
        }
        catch (Exception e) {
            BurpApi.getInstance().logging().logToError(e);
            return new StringNode(e.toString());
        }
    }

    public abstract String transformAsString(JsonNode jsonNode, String query);
}

package com.bureauveritas.control.transform;

import com.bureauveritas.BurpApi;
import com.bureauveritas.model.MutableTreeNodeWithKey;
import com.jayway.jsonpath.JsonPath;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.StringNode;

public class JsonPathTransformer extends AbstractTreeTransformer {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public JsonNode transformAsJsonNode(MutableTreeNodeWithKey treeNode, String query) {
        try {
            return mapper.readTree(transformAsString(treeNode, query));
        }
        catch (Exception e) {
            BurpApi.getInstance().logging().logToError(e);
            return new StringNode(e.toString());
        }
    }

    @Override
    public String transformAsString(MutableTreeNodeWithKey treeNode, String query) {
        try {
            BurpApi.getInstance().logging().logToOutput("transformAsString");
            BurpApi.getInstance().logging().logToOutput("query: " + query);
            String jsonString = mapper.writeValueAsString(treeNode.getJsonNode());
            BurpApi.getInstance().logging().logToOutput("jsonString: " + jsonString);
            Object result = JsonPath.read(jsonString, query);
            // JsonPath library returns different types depending on query, use jackson to convert to string
            return mapper.writeValueAsString(result);
        }
        catch (Exception e) {
            BurpApi.getInstance().logging().logToError(e);
            return e.toString();
        }
    }
}

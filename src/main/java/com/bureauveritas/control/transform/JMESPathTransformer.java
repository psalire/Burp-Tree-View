package com.bureauveritas.control.transform;

import com.bureauveritas.BurpApi;
import com.bureauveritas.model.MutableTreeNodeWithKey;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import io.burt.jmespath.Expression;
import io.burt.jmespath.JmesPath;
import io.burt.jmespath.gson.GsonRuntime;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.StringNode;

public class JMESPathTransformer extends AbstractTreeTransformer {
    private final JmesPath<JsonElement> jmesPath = new GsonRuntime();
    private final Gson gson = new GsonBuilder().create();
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
            String jsonString = mapper.writeValueAsString(treeNode.getJsonNode());
            Expression<JsonElement> expression = jmesPath.compile(query);
            return gson.toJson(expression.search(gson.fromJson(jsonString, JsonElement.class)));
        }
        catch (Exception e) {
            BurpApi.getInstance().logging().logToError(e);
            return e.toString();
        }
    }
}

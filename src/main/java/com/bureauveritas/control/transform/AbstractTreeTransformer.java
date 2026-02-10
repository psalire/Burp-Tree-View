package com.bureauveritas.control.transform;

import com.bureauveritas.BurpApi;
import com.bureauveritas.model.MutableTreeNodeWithKey;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.StringNode;

abstract public class AbstractTreeTransformer implements iTreeTransformer {
    protected final ObjectMapper jsonMapper = new ObjectMapper();
    protected String storedQuery;

    public AbstractTreeTransformer() {}

    public AbstractTreeTransformer(String query) {
        storedQuery = query;
    }

    public JsonNode transformAsJsonNode(MutableTreeNodeWithKey treeNode) {
        return transformAsJsonNode(treeNode, storedQuery);
    }

    public String transformAsString(MutableTreeNodeWithKey treeNode) {
        return transformAsString(treeNode, storedQuery);
    }

    @Override
    public JsonNode transformAsJsonNode(MutableTreeNodeWithKey treeNode, String query) {
        try {
            return jsonMapper.readTree(transformAsString(treeNode, query));
        }
        catch (Exception e) {
            BurpApi.getInstance().logging().logToError(e);
            return new StringNode(e.toString());
        }
    }

    public abstract String transformAsString(MutableTreeNodeWithKey treeNode, String query);

    @Override
    public String toString() {
        return "%s%s".formatted(
            getClass().getSimpleName(),
            storedQuery != null ? " - %s".formatted(storedQuery) : ""
        );
    }
}

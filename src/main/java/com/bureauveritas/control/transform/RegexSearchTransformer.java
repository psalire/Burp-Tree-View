package com.bureauveritas.control.transform;

import com.bureauveritas.BurpApi;
import com.bureauveritas.model.MutableTreeNodeWithKey;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;
import tools.jackson.databind.node.StringNode;

import java.util.regex.Pattern;

public class RegexSearchTransformer extends AbstractTreeTransformer {
    @Override
    public JsonNode transformAsJsonNode(MutableTreeNodeWithKey treeNode, String query) {
        try {
            BurpApi.getInstance().logging().logToOutput("=== transformAsJsonNode START ===");
            BurpApi.getInstance().logging().logToOutput("Query regex: " + query);
            BurpApi.getInstance().logging().logToOutput("Input tree: " + treeNode.getJsonNode());

            MutableTreeNodeWithKey result = new MutableTreeNodeWithKey();
            transformAsJsonNodeBfs(treeNode, Pattern.compile(query), result);

            BurpApi.getInstance().logging().logToOutput("Result: " + result.getJsonNode());
            BurpApi.getInstance().logging().logToOutput("=== transformAsJsonNode END ===");
            return result.getJsonNode();
        }
        catch (Exception e) {
            BurpApi.getInstance().logging().logToError(e);
            return new StringNode(e.toString());
        }
    }
    private void addJsonNodeChild(ObjectNode parentJsonNode, String key, JsonNode childJsonNode) {
        parentJsonNode.set(key, childJsonNode);
    }

    private void addJsonNodeChild(ArrayNode parentJsonNode, JsonNode childJsonNode) {
        parentJsonNode.add(childJsonNode);
    }

    private void transformAsJsonNodeBfs(MutableTreeNodeWithKey treeNode, Pattern regex, MutableTreeNodeWithKey result) {
        JsonNode jsonNode = treeNode.getJsonNode();
        switch (jsonNode.getNodeType()) {
            case OBJECT: {
                for (int i=0; i<treeNode.getChildCount(); i++) {
                    MutableTreeNodeWithKey child = (MutableTreeNodeWithKey) treeNode.getChildAt(i);
                    MutableTreeNodeWithKey resultChild = new MutableTreeNodeWithKey(child.getJsonNode(), child.getKey());
                    if (child.getKey() != null && regex.matcher(child.getKey()).find()) {
                        // add if the key matches
                        addJsonNodeChild(
                            (ObjectNode) result.getJsonNode(),
                            resultChild.getKey(),
                            resultChild.getJsonNode()
                        );
                        result.add(resultChild);
                        transformAsJsonNodeBfs(child, regex, resultChild);
                    }
                    else if (child.isLeaf()) {
                        if (child.getJsonNode() instanceof ArrayNode ||
                            child.getJsonNode() instanceof ObjectNode) {
                            // if ArrayNode/ObjectNNode is a leaf, then it's empty and nothing to do
                            continue;
                        }
                        // add if the value matches
                        if (regex.matcher(child.getJsonNode().asString()).find()) {
                            addJsonNodeChild(
                                (ObjectNode) result.getJsonNode(),
                                resultChild.getKey(),
                                resultChild.getJsonNode()
                            );
                            result.add(resultChild);
                        }
                    }
                    else {
                        // continue checking children
                        transformAsJsonNodeBfs(child, regex, resultChild);
                        // only add if there was a match somewhere in the children
                        if (resultChild.getChildCount() > 0) {
                            addJsonNodeChild(
                                (ObjectNode) result.getJsonNode(),
                                resultChild.getKey(),
                                resultChild.getJsonNode()
                            );
                            result.add(resultChild);
                        }
                    }
                }
                break;
            }
            case ARRAY: {
                for (int i=0; i<treeNode.getChildCount(); i++) {
                    MutableTreeNodeWithKey child = (MutableTreeNodeWithKey) treeNode.getChildAt(i);
                    MutableTreeNodeWithKey resultChild = new MutableTreeNodeWithKey(child.getJsonNode(), child.getKey());
                    if (child.getKey() != null && regex.matcher(child.getKey()).find()) {
                        // add if the key matches
                        addJsonNodeChild((ArrayNode) result.getJsonNode(), resultChild.getJsonNode());
                        result.add(resultChild);
                        transformAsJsonNodeBfs(child, regex, resultChild);
                    }
                    else if (child.isLeaf()) {
                        // add if the value matches
                        if (regex.matcher(child.getJsonNode().asString()).find()) {
                            addJsonNodeChild((ArrayNode) result.getJsonNode(), resultChild.getJsonNode());
                            result.add(resultChild);
                        }
                    }
                    else {
                        // continue checking children
                        transformAsJsonNodeBfs(child, regex, resultChild);
                        // only add if there was a match somewhere in the children
                        if (resultChild.getChildCount() > 0) {
                            addJsonNodeChild((ArrayNode) result.getJsonNode(), resultChild.getJsonNode());
                            result.add(resultChild);
                        }
                    }
                }
                break;
            }
        }
    }

    @Override
    public String transformAsString(MutableTreeNodeWithKey treeNode, String query) {
        return transformAsJsonNode(treeNode, query).toString();
    }
}

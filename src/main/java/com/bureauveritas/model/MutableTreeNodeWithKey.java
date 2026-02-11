package com.bureauveritas.model;

import lombok.Getter;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import javax.swing.tree.DefaultMutableTreeNode;
import java.util.Enumeration;

public class MutableTreeNodeWithKey extends DefaultMutableTreeNode {
    @Getter
    private final String key;
    @Getter
    private JsonNode jsonNode;

    public MutableTreeNodeWithKey() {
        super();
        jsonNode = new ObjectMapper().createObjectNode();
        setUserObject(jsonNode);
        key = "Root";
    }

    public MutableTreeNodeWithKey(MutableTreeNodeWithKey treeNode) {
        super();
        // Copy the entire tree

        key = treeNode.getKey();
        // Deep copy the JsonNode
        jsonNode = treeNode.getJsonNode().deepCopy();
        setUserObject(jsonNode);

        // Recursively copy all children
        Enumeration<?> children = treeNode.children();
        while (children.hasMoreElements()) {
            MutableTreeNodeWithKey child = (MutableTreeNodeWithKey) children.nextElement();
            add(new MutableTreeNodeWithKey(child));  // Recursive copy
        }
    }

    public MutableTreeNodeWithKey(Object userObject, String k) {
        super(userObject);
        jsonNode = (JsonNode) userObject; // expected
        key = k;
    }

    public void setUserObject(JsonNode userObject) {
        super.setUserObject(userObject);
        jsonNode = userObject;
    }

    @Override
    public String toString() {
        return key; // for now just to easily make TreeTableController.getPathString() work
    }
}

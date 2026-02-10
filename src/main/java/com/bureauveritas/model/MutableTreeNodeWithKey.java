package com.bureauveritas.model;

import lombok.Getter;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import javax.swing.tree.DefaultMutableTreeNode;

public class MutableTreeNodeWithKey extends DefaultMutableTreeNode {
    @Getter
    private String key;
    @Getter
    private JsonNode jsonNode;

    public MutableTreeNodeWithKey() {
        super();
        jsonNode = new ObjectMapper().createObjectNode();
        key = "Root";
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

package com.bureauveritas.model;

import lombok.Getter;

import javax.swing.tree.DefaultMutableTreeNode;

public class MutableTreeNodeWithKey extends DefaultMutableTreeNode {
    @Getter
    private final String key;

    public MutableTreeNodeWithKey(Object userObject, String k) {
        super(userObject);
        key = k;
    }

    @Override
    public String toString() {
        return key; // for now just to easily make TreeTableController.getPathString() work
    }
}

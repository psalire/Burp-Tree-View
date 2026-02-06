package com.bureauveritas.model;

import com.bureauveritas.BurpApi;
import com.bureauveritas.control.TreeTableController;
import lombok.Getter;
import tools.jackson.databind.JsonNode;

import javax.swing.*;
import javax.swing.event.TreeExpansionEvent;
import javax.swing.event.TreeExpansionListener;
import javax.swing.event.TreeModelEvent;
import javax.swing.event.TreeModelListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreePath;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class TreeTableModel extends AbstractTableModel {
    @Getter
    private final JTree tree;
    private final java.util.List<TreePath> visiblePaths = new ArrayList<>();

    public TreeTableModel(JTree t) {
        tree = t;
        tree.setRootVisible(false);
        tree.setShowsRootHandles(true);
        updateVisiblePaths();

        // Listen to tree expansion/collapse events
        tree.addTreeExpansionListener(new TreeExpansionListener() {
            @Override
            public void treeExpanded(TreeExpansionEvent event) {
                refresh();
            }
            @Override
            public void treeCollapsed(TreeExpansionEvent event) {
                refresh();
            }
        });

        // Listen to changes in the tree nodes
        tree.getModel().addTreeModelListener(new TreeModelListener() {
            @Override
            public void treeNodesChanged(TreeModelEvent e) {
                refresh();
            }

            @Override
            public void treeNodesInserted(TreeModelEvent e) {
                refresh();
            }

            @Override
            public void treeNodesRemoved(TreeModelEvent e) {
                refresh();
            }

            @Override
            public void treeStructureChanged(TreeModelEvent e) {
                refresh();
            }
        });
    }

    public void refresh() {
        updateVisiblePaths();
        fireTableDataChanged();
    }

    private void updateVisiblePaths() {
        visiblePaths.clear();
        for (int i = 0; i < tree.getRowCount(); i++) {
            TreePath path = tree.getPathForRow(i);
            visiblePaths.add(path);
        }
    }

    public TreePath getPathForRow(int row) {
        if (row >= 0 && row < visiblePaths.size()) {
            return visiblePaths.get(row);
        }
        return null;
    }

    @Override
    public int getRowCount() {
        return visiblePaths.size();
    }

    @Override
    public int getColumnCount() {
        return 2;
    }

    @Override
    public String getColumnName(int column) {
        return column == 0 ? "Key" : "Value";
    }

    @Override
    public Object getValueAt(int row, int column) {
        TreePath path = getPathForRow(row);
        if (path == null) {
            return null;
        }

        MutableTreeNodeWithKey node = (MutableTreeNodeWithKey) path.getLastPathComponent(); // selected node
        Object nodeObject = node.getUserObject();

        // Key column
        if (column == 0) {
            if (nodeObject instanceof JsonNode jsonNode) {
                if (jsonNode.isValueNode() || jsonNode.isObject() || jsonNode.isArray()) {
                    return node.getKey();
                }
            }
            return nodeObject;
        }

        // Value Column
        if (nodeObject instanceof JsonNode jsonNode) {
            if (jsonNode.isValueNode()) {
                return jsonNode.asString();
            }
            if (jsonNode.isArray()) {
                return "[%s] (%d items)".formatted(node.getChildCount() > 0 ? "..." : "", jsonNode.size());
            }
            if (jsonNode.isObject()) {
                return "{%s} (%d items)".formatted(node.getChildCount() > 0 ? "..." : "", jsonNode.size());
            }
        }
        return nodeObject;
    }
}

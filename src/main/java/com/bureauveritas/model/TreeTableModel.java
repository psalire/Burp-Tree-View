package com.bureauveritas.model;

import lombok.Getter;

import javax.swing.*;
import javax.swing.event.TreeExpansionEvent;
import javax.swing.event.TreeExpansionListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreePath;
import java.util.ArrayList;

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
                updateVisiblePaths();
                fireTableDataChanged();
            }
            @Override
            public void treeCollapsed(TreeExpansionEvent event) {
                updateVisiblePaths();
                fireTableDataChanged();
            }
        });
    }

    private void updateVisiblePaths() {
        visiblePaths.clear();
        for (int i = 0; i < tree.getRowCount(); i++) {
            visiblePaths.add(tree.getPathForRow(i));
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
        return column == 0 ? "Node" : "Value";
    }

    @Override
    public Object getValueAt(int row, int column) {
        TreePath path = getPathForRow(row);
        if (path == null) {
            return null;
        }

        DefaultMutableTreeNode node = (DefaultMutableTreeNode) path.getLastPathComponent(); // selected node

        if (column == 0) {
            return node.getUserObject();
        }
        // Display data for the node - customize this for your JSON-like data
        return "Value: " + node.getUserObject() + " [" + node.getChildCount() + " children]";
    }
}

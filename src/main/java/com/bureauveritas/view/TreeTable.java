package com.bureauveritas.view;

import lombok.Getter;

import javax.swing.*;
import javax.swing.table.*;
import javax.swing.tree.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.*;

public class TreeTable extends JComponent {
    @Getter
    private final JTable table;

    public TreeTable() {
        // Create tree model
        DefaultMutableTreeNode root = new DefaultMutableTreeNode("Root");
        DefaultMutableTreeNode child1 = new DefaultMutableTreeNode("Child 1");
        DefaultMutableTreeNode child2 = new DefaultMutableTreeNode("Child 2");
        DefaultMutableTreeNode gchild3 = new DefaultMutableTreeNode("Grandchild 1.3");
        gchild3.add(new DefaultMutableTreeNode("Great Grandchild 1.3.1"));
        child1.add(new DefaultMutableTreeNode("Grandchild 1.1"));
        child1.add(new DefaultMutableTreeNode("Grandchild 1.2"));
        child1.add(gchild3);
        root.add(child1);
        root.add(child2);

        // Create tree table
        TreeTableModel model = new TreeTableModel(root);
        table = new JTable(model);

        // Set tree renderer and editor for first column
        table.getColumnModel().getColumn(0).setCellRenderer(new TreeTableCellRenderer(model));
        // Disable cell editing
        table.setDefaultEditor(Object.class, null);

        // Add mouse listener to handle expand/collapse
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (table.columnAtPoint(e.getPoint()) != 0) {
                    return;
                }
                int row = table.rowAtPoint(e.getPoint());

                if (row >= 0) {
                    TreePath path = model.getPathForRow(row);
                    if (path != null) {
                        JTree tree = model.getTree();
                        DefaultMutableTreeNode node =
                            (DefaultMutableTreeNode) path.getLastPathComponent();

                        // Only toggle if not a leaf
                        if (!node.isLeaf()) {
                            if (tree.isExpanded(path)) {
                                tree.collapsePath(path);
                            } else {
                                tree.expandPath(path);
                            }
                        }
                    }
                }
            }
        });

        table.setRowHeight(20);
        table.setShowGrid(true);
    }

    // Custom table model that syncs with tree
    static class TreeTableModel extends AbstractTableModel {
        @Getter
        private final JTree tree;
        private final java.util.List<TreePath> visiblePaths = new ArrayList<>();

        public TreeTableModel(DefaultMutableTreeNode root) {
            tree = new JTree(root);
            tree.setRootVisible(false);
            tree.setShowsRootHandles(true);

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

            // Initial expansion
            tree.expandRow(0);
            updateVisiblePaths();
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

            DefaultMutableTreeNode node = (DefaultMutableTreeNode) path.getLastPathComponent();

            if (column == 0) {
                return node.getUserObject();
            }
            // Display data for the node - customize this for your JSON-like data
            return "Value: " + node.getUserObject() + " [" + node.getChildCount() + " children]";
        }
    }

    // Tree cell renderer
    static class TreeTableCellRenderer extends DefaultTreeCellRenderer implements TableCellRenderer {
        private final TreeTableModel model;
        private final int indentSize = 20;

        public TreeTableCellRenderer(TreeTableModel model) {
            this.model = model;
            setLeafIcon(UIManager.getIcon("Tree.leafIcon"));
            setClosedIcon(UIManager.getIcon("Tree.closedIcon"));
            setOpenIcon(UIManager.getIcon("Tree.openIcon"));
        }

        @Override
        public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column
        ) {
            TreePath path = model.getPathForRow(row);
            if (path == null) {
                return this;
            }

            DefaultMutableTreeNode node = (DefaultMutableTreeNode) path.getLastPathComponent();
            JTree tree = model.getTree();

            // Check if node is expanded, leaf, etc.
            boolean expanded = tree.isExpanded(path);
            boolean leaf = node.isLeaf();

            // Use the default tree cell renderer to render this specific node
            super.getTreeCellRendererComponent(
                tree,
                node.getUserObject(),  // The node's value
                isSelected,
                expanded,
                leaf,
                row,
                hasFocus
            );

            // Add indentation based on depth
            int depth = path.getPathCount() - 1;
            setBorder(BorderFactory.createEmptyBorder(0, depth * indentSize, 0, 0));

            if (isSelected) {
                setBackground(table.getSelectionBackground());
                setForeground(table.getSelectionForeground());
            }
            else {
                setBackground(table.getBackground());
                setForeground(table.getForeground());
            }

            return this;
        }
    }
}

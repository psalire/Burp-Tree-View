package com.bureauveritas.view;

import com.bureauveritas.BurpApi;
import com.bureauveritas.model.TreeTableModel;
import lombok.Getter;

import javax.swing.*;
import javax.swing.table.*;
import javax.swing.tree.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.*;
import java.util.stream.Collectors;

/**
 * JTable with a JTree in the first column, value in the second column
 * (Table model => TreeTableModel; Cell renderer => TreeTableCellRenderer)
 * 1. JTable uses TreeTableModel, which maintains the data of a JTree
 * 2. The JTree listens for double-clicks to expand/collapse
 * 3. The JTree notifies JTable of data change with fireTableDataChanged()
 * 4. TreeTableCellRenderer renders the cells using TreeTableModel
 */
public class TreeTable extends JComponent {
    @Getter
    private final JTable table;
    private final JLabel labelPath;

    public TreeTable(JLabel label) {
        labelPath = label;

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
        TreeTableModel model = new TreeTableModel(new JTree(root));
        table = new JTable(model);

        // Set tree renderer for first column
        table.getColumnModel()
            .getColumn(0)
            .setCellRenderer(new TreeTableCellRenderer(model));
        // Disable cell editing
        table.setDefaultEditor(Object.class, null);

        table.setShowGrid(true);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                TreePath path = model.getPathForRow(selectedRow);
                if (path != null) {
                    // Update path label
                    labelPath.setText(
                        Arrays.stream(path.getPath())
                            .map(Object::toString)
                            .collect(Collectors.joining(" > ")));
                }
            }
        });

        // Add mouse listener to handle expand/collapse
        table.addMouseListener(new MouseAdapter() {
            private int lastRowClicked = -1;
            private long lastClickTime;
            private static int DOUBLE_CLICK_MS;

            static {
                try {
                    // Multi-click interval from the OS
                    Integer interval =
                        (Integer) Toolkit.getDefaultToolkit().getDesktopProperty("awt.multiClickInterval");
                    DOUBLE_CLICK_MS = interval != null ? interval : 450;
                }
                catch (Exception e) {
                    BurpApi.getInstance().logging().logToError(e);
                    DOUBLE_CLICK_MS = 450;
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (!SwingUtilities.isLeftMouseButton(e)) {
                    return;
                }

                int row = table.rowAtPoint(e.getPoint());
                if (row < 0) {
                    lastRowClicked = row;
                    return;
                }
                int col = table.columnAtPoint(e.getPoint());

                if (col != 0) {
                    lastRowClicked = -1;
                    return;
                }

                // Only handle expansion on double-click
                long now = System.currentTimeMillis();
                if (now - lastClickTime > DOUBLE_CLICK_MS || lastRowClicked == -1 || row != lastRowClicked) {
                    lastClickTime = now;
                    lastRowClicked = row;
                    return;
                }
                lastClickTime = 0;
                lastRowClicked = -1;

                TreePath path = model.getPathForRow(row);
                if (path != null) {
                    JTree tree = model.getTree();
                    DefaultMutableTreeNode node = (DefaultMutableTreeNode) path.getLastPathComponent(); // selected node

                    // Only toggle if not a leaf
                    if (!node.isLeaf()) {
                        if (tree.isExpanded(path)) {
                            tree.collapsePath(path);
                        }
                        else {
                            tree.expandPath(path);
                        }
                    }
                }
            }
        });

    }

    // Tree cell renderer
    static class TreeTableCellRenderer extends DefaultTreeCellRenderer implements TableCellRenderer {
        private final TreeTableModel model;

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

            DefaultMutableTreeNode node = (DefaultMutableTreeNode) path.getLastPathComponent(); // Selected tree node
            JTree tree = model.getTree();

            // Use the default tree cell renderer to render this specific node
            super.getTreeCellRendererComponent(
                tree,
                node.getUserObject(),  // The node's value
                isSelected,
                tree.isExpanded(path),
                node.isLeaf(),
                row,
                hasFocus
            );

            // Add indentation based on depth
            int depth = path.getPathCount() - 1;
            int indentSize = 20;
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

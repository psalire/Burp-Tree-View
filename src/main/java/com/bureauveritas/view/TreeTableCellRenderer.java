package com.bureauveritas.view;

import com.bureauveritas.model.TreeTableModel;

import javax.swing.*;
import javax.swing.table.TableCellRenderer;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.TreePath;
import java.awt.*;

public class TreeTableCellRenderer extends DefaultTreeCellRenderer implements TableCellRenderer {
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
            value,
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

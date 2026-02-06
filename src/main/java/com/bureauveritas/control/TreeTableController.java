package com.bureauveritas.control;

import burp.api.montoya.http.message.requests.HttpRequest;
import com.bureauveritas.BurpApi;
import com.bureauveritas.model.MutableTreeNodeWithKey;
import com.bureauveritas.model.TreeTableModel;
import com.bureauveritas.view.HtmlTableCellRenderer;
import com.bureauveritas.view.TreeTableCellRenderer;
import lombok.Getter;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import javax.swing.*;
import javax.swing.event.TreeExpansionListener;
import javax.swing.table.*;
import javax.swing.tree.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * JTable with a JTree in the first column, value in the second column
 * 1. JTable uses TreeTableModel, which maintains the data of a JTree (tree node data is JsonNode)
 * 2. The JTree notifies JTable of data changes with fireTableDataChanged()
 * 3. TreeTableCellRenderer renders the cells using TreeTableModel
 * (The JTree listens for double-clicks to expand/collapse, and notifies JTable of changes)
 * (Table model => TreeTableModel; Cell renderer => TreeTableCellRenderer)
 */
public class TreeTableController {
    @Getter
    private final JTable table;
    private final JLabel labelPath;
    private final TreeTableModel model;
    private final DefaultMutableTreeNode rootTreeNode;
    private final JTree tree;

    public TreeTableController(JLabel label) {
        labelPath = label;

        rootTreeNode = new DefaultMutableTreeNode("Root");
        tree = new JTree(rootTreeNode);
        model = new TreeTableModel(tree);
        table = new JTable(model);
        table.putClientProperty("html.disable", Boolean.FALSE);

        // Set tree renderer for first column
        table.getColumnModel()
            .getColumn(0)
            .setCellRenderer(new TreeTableCellRenderer(model));
        // Enable HTML rendering for second column
        table.getColumnModel()
            .getColumn(1)
            .setCellRenderer(new HtmlTableCellRenderer());

        // Disable cell editing
        table.setDefaultEditor(Object.class, null);

        table.setShowGrid(true);

        // Listen to table selection changes
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                TreePath path = model.getPathForRow(selectedRow);
                if (path != null) {
                    // Update path label
                    labelPath.setText(getPathString(path));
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
                    BurpApi.getInstance().logging().logToError("Error getting double-click interval.");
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
//                int col = table.columnAtPoint(e.getPoint());
//                if (col != 0) {
//                    lastRowClicked = -1;
//                    return;
//                }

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

    public void collapseAll() {
        // Reload the tree
        ((DefaultTreeModel) tree.getModel()).nodeStructureChanged(rootTreeNode);
    }

    public void expandAll() {
        // Expand all rows from top to bottom
        for (int row = 0; row < tree.getRowCount(); row++) {
            DefaultMutableTreeNode node =
                (DefaultMutableTreeNode) tree.getPathForRow(row).getLastPathComponent();
            if (node.getChildCount() > 0) {
                tree.expandRow(row);
            }
        }
    }

    public void buildTree(HttpRequest request) {
        BurpApi.getInstance().logging().logToOutput("TreeTable buildTree");
        ObjectMapper mapper = new ObjectMapper();

        rootTreeNode.removeAllChildren();

        JsonNode jsonRoot = mapper.readTree(request.body().getBytes());
        buildTreeDfs(jsonRoot, rootTreeNode);

        // Notify table UI of changes, to refresh
        ((DefaultTreeModel) tree.getModel()).nodeStructureChanged(rootTreeNode);
    }

    private void buildTreeDfs(JsonNode parentJsonNode, DefaultMutableTreeNode parentTreeNode) {
        if (parentJsonNode.isObject()) {
            parentJsonNode.forEachEntry((key, childJsonNode) -> {
                if (childJsonNode.isValueNode()) {
                    MutableTreeNodeWithKey childTreeNode = new MutableTreeNodeWithKey(childJsonNode, key);
                    parentTreeNode.add(childTreeNode);
                }
                else {
                    MutableTreeNodeWithKey childTreeNode = new MutableTreeNodeWithKey(childJsonNode, key);
                    parentTreeNode.add(childTreeNode);
                    buildTreeDfs(childJsonNode, childTreeNode);
                }
            });
        }
        else if (parentJsonNode.isArray()) {
            for (int i=0; i<parentJsonNode.size(); i++) {
                JsonNode childJsonNode = parentJsonNode.get(i);
                if (childJsonNode.isValueNode()) {
                    parentTreeNode.add(new MutableTreeNodeWithKey(childJsonNode, null));
                }
                else {
                    DefaultMutableTreeNode childTreeNode = new MutableTreeNodeWithKey(childJsonNode, String.valueOf(i));
                    parentTreeNode.add(childTreeNode);
                    buildTreeDfs(childJsonNode, childTreeNode);
                }
            }
        }
    }

    public static String getPathString(TreePath path) {
        return Arrays.stream(path.getPath())
            .map(Object::toString)
            .collect(Collectors.joining(" > "));
    }
}

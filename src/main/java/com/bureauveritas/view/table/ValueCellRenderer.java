package com.bureauveritas.view.table;

import com.bureauveritas.BurpApi;
import com.bureauveritas.model.table.TreeTableModel;
import com.bureauveritas.view.FontColorUtils;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.JsonNodeType;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreePath;
import java.awt.*;

public class ValueCellRenderer extends DefaultTableCellRenderer {
    private final TreeTableModel model;
    private final String captionColor;

    public ValueCellRenderer(TreeTableModel model) {
        this.model = model;
        captionColor = FontColorUtils.lighterHex(UIManager.getColor("Label.foreground"));
        putClientProperty("html.disable", Boolean.FALSE);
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

        // Add the formatting and caption
        String ret = "";
        String caption = "";
        String separator = "";
        if (value instanceof JsonNode jsonNode) {
            if (jsonNode.isValueNode()) {
                JsonNodeType nodeType = jsonNode.getNodeType();
                ret = BurpApi.getInstance().utilities().htmlUtils().encode(jsonNode.asString());
                if (nodeType == JsonNodeType.STRING) {
                    ret = withSpanLighterColor("\"") + ret + withSpanLighterColor("\"");
                }
                caption = "<i>%s</i>".formatted(nodeType.toString().toLowerCase());
            }
            else {
                String maybeEllipsis = node.getChildCount() > 0 ? "..." : "";
                if (jsonNode.isArray()) {
                    ret = "<i>[%s]</i>".formatted(maybeEllipsis);
                    caption = "<i>%d items</i>".formatted(jsonNode.size());
                }
                else if (jsonNode.isObject()) {
                    ret = "<i>{%s}</i>".formatted(maybeEllipsis);
                    caption = "<i>%d fields</i>".formatted(jsonNode.size());
                }
            }
            caption = "&nbsp;" + withSpanLighterColor(caption);
        }
        separator = withSpanLighterColor("<b>%s</b>".formatted(separator));
        value = "<html>%s %s %s</html>".formatted(ret, separator, caption);


        // Use the default table cell renderer to render this specific node
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        return this;
    }

    private String withSpanLighterColor(String text) {
        return "<span color=\"%s\"><b>%s</b></span>".formatted(captionColor, text);
    }
}

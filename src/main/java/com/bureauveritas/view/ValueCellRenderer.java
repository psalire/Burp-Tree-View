package com.bureauveritas.view;

import com.bureauveritas.model.TreeTableModel;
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
        putClientProperty("html.disable", Boolean.FALSE);

        Color lighter = lighter(UIManager.getColor("Label.foreground"), 0.6f);
        captionColor = String.format("#%02x%02x%02x",
            lighter.getRed(),
            lighter.getGreen(),
            lighter.getBlue()
        );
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
                ret = jsonNode.asString();
                if (nodeType == JsonNodeType.STRING) {
                    ret = "\"%s\"".formatted(ret);
                }
                caption = "<i>%s</i>".formatted(nodeType.toString().toLowerCase());
            }
            else {
                String maybeEllipsis = node.getChildCount() > 0 ? "..." : "";
                caption = "<i>%d items</i>".formatted(jsonNode.size());
                if (jsonNode.isArray()) {
                    ret = "<i>[%s]</i>".formatted(maybeEllipsis);
                }
                else if (jsonNode.isObject()) {
                    ret = "<i>{%s}</i>".formatted(maybeEllipsis);
                }
            }
            caption = "&nbsp;<span color=\"%s\">%s</span>".formatted(captionColor, caption);
        }
        separator = "<span color=\"%s\"><b>%s</b></span>".formatted(captionColor, separator);
        value = "<html>%s %s %s</html>".formatted(ret, separator, caption);

        // Use the default table cell renderer to render this specific node
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        return this;
    }

    private static Color lighter(Color color, float factor) {
        return new Color(
            Math.min((int)(color.getRed() + (255 - color.getRed()) * factor), 255),
            Math.min((int)(color.getGreen() + (255 - color.getGreen()) * factor), 255),
            Math.min((int)(color.getBlue() + (255 - color.getBlue()) * factor), 255)
        );
    }

}

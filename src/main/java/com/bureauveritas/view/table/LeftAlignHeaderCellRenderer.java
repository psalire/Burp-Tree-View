package com.bureauveritas.view.table;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.table.TableCellRenderer;
import java.awt.*;

public class LeftAlignHeaderCellRenderer implements TableCellRenderer {

    private final TableCellRenderer originalRenderer;
    private final Border padding = new EmptyBorder(0, 5, 0, 5);

    public LeftAlignHeaderCellRenderer(TableCellRenderer originalRenderer) {
        this.originalRenderer = originalRenderer;
    }

    @Override
    public Component getTableCellRendererComponent(
        JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column
    ) {
        // Load the rendered component
        Component c = originalRenderer.getTableCellRendererComponent(
            table, value, isSelected, hasFocus, row, column
        );
        // Apply left align
        if (c instanceof JLabel label) {
            label.setHorizontalAlignment(SwingConstants.LEFT);
        }
        // Apply padding
        if (c instanceof JComponent jc) {
            jc.setBorder(BorderFactory.createCompoundBorder(jc.getBorder(), padding));
        }

        return c;
    }
}


package com.bureauveritas.view;

import javax.swing.table.DefaultTableCellRenderer;

public class HtmlTableCellRenderer extends DefaultTableCellRenderer {
    public HtmlTableCellRenderer() {
        putClientProperty("html.disable", Boolean.FALSE);
    }
}

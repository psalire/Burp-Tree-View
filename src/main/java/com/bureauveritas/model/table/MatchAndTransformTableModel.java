package com.bureauveritas.model.table;

import com.bureauveritas.model.MatchAndReplaceEntry;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class MatchAndTransformTableModel extends AbstractTableModel {
    private final List<MatchAndReplaceEntry> entryList = new ArrayList<>();

    public void addEntry(MatchAndReplaceEntry entry) {
        entryList.add(entry);
    }

    @Override
    public int getRowCount() {
        return entryList.size();
    }

    @Override
    public int getColumnCount() {
        return 5;
    }

    @Override
    public String getColumnName(int column) {
        return switch(column) {
            case 0 -> "Enabled";
            case 1 -> "Source";
            case 2 -> "Method";
            case 3 -> "Path";
            case 4 -> "Condition";
            case 5 -> "Transformer";
            default -> null;
        };
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        MatchAndReplaceEntry entry = entryList.get(rowIndex);
        return switch(columnIndex) {
            case 0 -> entry.isEnabled();
            case 1 -> entry.source();
            case 2 -> entry.method();
            case 3 -> entry.path();
            case 4 -> entry.condition();
            case 5 -> entry.transformer();
            default -> null;
        };
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return switch(columnIndex) {
            case 0 -> Boolean.class;
            default -> super.getColumnClass(columnIndex);
        };
    }
}

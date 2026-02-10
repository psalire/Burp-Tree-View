package com.bureauveritas.model;

import com.bureauveritas.BurpApi;

import java.util.LinkedList;

public class TreeInputHistory extends LinkedList<TreeHistoryEntry> {
    private int index = -1;

    @Override
    public void clear() {
        super.clear();
        index = -1;
    }

    public void addEntry(TreeHistoryEntry entry) {
        if (index + 1 < size()) {
            // Clear everything after the index
            subList(index+1, size()).clear();
        }
        add(entry);
        index++;
    }

    public TreeHistoryEntry getPrevEntry() {
        if (index <= 0 || isEmpty()) {
            return null;
        }
        return get(--index);
    }

    public boolean hasPrevEntry() {
        return index >= 1;
    }

    public TreeHistoryEntry getNextEntry() {
        if (index + 1 > size()) {
            return null;
        }
        return get(++index);
    }

    public boolean hasNextEntry() {
        return index + 1 < size();
    }
}

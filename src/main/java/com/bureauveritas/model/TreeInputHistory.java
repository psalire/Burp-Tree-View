package com.bureauveritas.model;

import com.bureauveritas.BurpApi;

import java.util.LinkedList;

public class TreeInputHistory extends LinkedList<TreeHistoryEntry> {
    private int index = -1;

    public void addEntry(TreeHistoryEntry entry) {
        if (index + 1 < size()) {
            BurpApi.getInstance().logging().logToOutput("setting: " + entry);
            set(index, entry);
        }
        else {
            BurpApi.getInstance().logging().logToOutput("adding: " + entry);
            add(entry);
        }
        index++;
        BurpApi.getInstance().logging().logToOutput(this);
    }

    public TreeHistoryEntry getPrevEntry() {
        if (index <= 0 || isEmpty()) {
            return null;
        }
        BurpApi.getInstance().logging().logToOutput("gettINg prev: %d".formatted(index -1));
        TreeHistoryEntry treeHistoryEntry = get(--index);
        BurpApi.getInstance().logging().logToOutput(this);
        BurpApi.getInstance().logging().logToOutput("prev: " + treeHistoryEntry);
        BurpApi.getInstance().logging().logToOutput("\n");
        return treeHistoryEntry;
    }

    public boolean hasPrevEntry() {
        return index >= 1;
    }

    public TreeHistoryEntry getNextEntry() {
        if (index + 1 > size()) {
            BurpApi.getInstance().logging().logToOutput("nextIndex > size()");
            return null;
        }
        BurpApi.getInstance().logging().logToOutput("gettINg next: %d".formatted(index+1));
        TreeHistoryEntry treeHistoryEntry = get(++index);
        BurpApi.getInstance().logging().logToOutput(this);
        BurpApi.getInstance().logging().logToOutput("next: " + treeHistoryEntry);
        BurpApi.getInstance().logging().logToOutput("\n");
        return treeHistoryEntry;
    }

    public boolean hasNextEntry() {
        return index + 1 < size();
    }
}

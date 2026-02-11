package com.bureauveritas.model;

import com.bureauveritas.control.SearchMethod;

public record TreeHistoryEntry(MutableTreeNodeWithKey treeNode, String query, SearchMethod searchMethod) {
}

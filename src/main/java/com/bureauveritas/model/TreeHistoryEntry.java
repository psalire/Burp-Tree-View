package com.bureauveritas.model;

import com.bureauveritas.control.SearchMethod;
import tools.jackson.databind.JsonNode;

public record TreeHistoryEntry(JsonNode node, String query, SearchMethod searchMethod) {
}

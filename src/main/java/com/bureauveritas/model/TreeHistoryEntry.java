package com.bureauveritas.model;

import tools.jackson.databind.JsonNode;

public record TreeHistoryEntry(JsonNode node, String query) {
}

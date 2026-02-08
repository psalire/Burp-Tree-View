package com.bureauveritas.control;

import tools.jackson.databind.JsonNode;

public interface iTreeTransformer {
    JsonNode transformAsJsonNode(JsonNode jsonNode, String query);
    String transformAsString(JsonNode jsonNode, String query);
}

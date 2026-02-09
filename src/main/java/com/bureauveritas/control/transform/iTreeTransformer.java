package com.bureauveritas.control.transform;

import tools.jackson.databind.JsonNode;

public interface iTreeTransformer {
    JsonNode transformAsJsonNode(JsonNode jsonNode, String query);
    String transformAsString(JsonNode jsonNode, String query);
}

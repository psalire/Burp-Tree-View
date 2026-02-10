package com.bureauveritas.control.transform;

import com.bureauveritas.model.MutableTreeNodeWithKey;
import tools.jackson.databind.JsonNode;

public interface iTreeTransformer {
    JsonNode transformAsJsonNode(MutableTreeNodeWithKey treeNode, String query);
    String transformAsString(MutableTreeNodeWithKey treeNode, String query);
}

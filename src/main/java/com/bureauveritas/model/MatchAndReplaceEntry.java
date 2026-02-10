package com.bureauveritas.model;

import com.bureauveritas.control.transform.AbstractTreeTransformer;

public record MatchAndReplaceEntry(
    Boolean isEnabled, MatchAndReplaceSource source, String method, String path, String condition, AbstractTreeTransformer transformer) {
}

package com.bureauveritas.control;

import com.bureauveritas.control.transform.*;
import lombok.Getter;

public enum SearchMethod {
    REGEX(new SearchMethodHandler("Regex search", new RegexSearchTransformer())),
    JQ(new SearchMethodHandler("JQ Query (subprocess call)", new JqCliTransformer())),
    JMESPATH(new SearchMethodHandler("JMESPath Query", new JMESPathTransformer())),
    JSONPATH(new SearchMethodHandler("JSONPath Query", new JsonPathTransformer()));

    private final SearchMethodHandler handler;
    @Getter
    private final AbstractTreeTransformer transformer;

    SearchMethod(SearchMethodHandler h) {
        handler = h;
        transformer = handler.getTransformer();
    }

    @Override
    public String toString() {
        return handler.toString();
    }
}

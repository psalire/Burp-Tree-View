package com.bureauveritas.control;

import com.bureauveritas.control.transform.JMESPathTransformer;
import com.bureauveritas.control.transform.JqCliTransformer;
import com.bureauveritas.control.transform.RegexSearchTransformer;
import com.bureauveritas.control.transform.iTreeTransformer;
import lombok.Getter;

public enum SearchMethod {
    REGEX(new SearchMethodHandler("Regex search", new RegexSearchTransformer())),
    JQ(new SearchMethodHandler("JQ Query (subprocess call)", new JqCliTransformer())),
    JMESPATH(new SearchMethodHandler("JMESPath Query", new JMESPathTransformer())),
    JSONPATH(new SearchMethodHandler("JSONPath Query", new JqCliTransformer()));

    private final SearchMethodHandler handler;
    @Getter
    private final iTreeTransformer transformer;

    SearchMethod(SearchMethodHandler h) {
        handler = h;
        transformer = handler.getTransformer();
    }

    @Override
    public String toString() {
        return handler.toString();
    }
}

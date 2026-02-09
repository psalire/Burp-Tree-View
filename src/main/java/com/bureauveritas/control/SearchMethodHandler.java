package com.bureauveritas.control;

import com.bureauveritas.control.transform.iTreeTransformer;
import lombok.Getter;

public class SearchMethodHandler {
    private final String name;
    @Getter
    private final iTreeTransformer transformer;

    public SearchMethodHandler(String n, iTreeTransformer t) {
        name = n;
        transformer = t;
    }

    @Override
    public String toString() {
        return name;
    }
}

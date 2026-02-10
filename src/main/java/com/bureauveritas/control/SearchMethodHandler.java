package com.bureauveritas.control;

import com.bureauveritas.control.transform.AbstractTreeTransformer;
import com.bureauveritas.control.transform.iTreeTransformer;
import lombok.Getter;

public class SearchMethodHandler {
    private final String name;
    @Getter
    private final AbstractTreeTransformer transformer;

    public SearchMethodHandler(String n, AbstractTreeTransformer t) {
        name = n;
        transformer = t;
    }

    @Override
    public String toString() {
        return name;
    }
}

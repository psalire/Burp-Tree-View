package com.bureauveritas.control;

public enum SearchMethod {
    REGEX(new AbstractSearchMethodHandler("Regex") {

    }),
    JQ(new AbstractSearchMethodHandler("JQ Query") {

    }),
    JMESPATH(new AbstractSearchMethodHandler("JMESPath Query") {

    });

    private final AbstractSearchMethodHandler handler;

    SearchMethod(AbstractSearchMethodHandler h) {
        handler = h;
    }

    @Override
    public String toString() {
        return handler.toString();
    }
}

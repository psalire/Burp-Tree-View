package com.bureauveritas.control;

public class AbstractSearchMethodHandler {
    private final String name;

    public AbstractSearchMethodHandler(String n) {
        name = n;
    }

    @Override
    public String toString() {
        return name;
    }
}

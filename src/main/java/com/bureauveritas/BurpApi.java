package com.bureauveritas;

import burp.api.montoya.MontoyaApi;
import lombok.Getter;

public class BurpApi {
    @Getter
    private static MontoyaApi instance;

    public static void setInstance(MontoyaApi instance) {
        if (BurpApi.instance != null) {
            throw new IllegalStateException("Cannot change instance of MontoyaApi");
        }
        BurpApi.instance = instance;
    }
}

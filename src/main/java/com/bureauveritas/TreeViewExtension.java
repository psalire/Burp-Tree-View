package com.bureauveritas;

import burp.api.montoya.BurpExtension;
import burp.api.montoya.MontoyaApi;
import com.bureauveritas.control.TreeViewRequestController;

import javax.swing.*;
import java.awt.*;

public class TreeViewExtension implements BurpExtension {
    @Override
    public void initialize(MontoyaApi api) {
        BurpApi.setInstance(api);
        api.extension().setName("Tree View");
        api.userInterface().registerHttpRequestEditorProvider(TreeViewRequestController::new);
    }
}

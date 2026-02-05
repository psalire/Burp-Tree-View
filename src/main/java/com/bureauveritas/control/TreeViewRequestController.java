package com.bureauveritas.control;

import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.http.message.requests.HttpRequest;
import burp.api.montoya.ui.Selection;
import burp.api.montoya.ui.editor.extension.EditorCreationContext;
import burp.api.montoya.ui.editor.extension.ExtensionProvidedHttpRequestEditor;
import com.bureauveritas.view.TreeViewUI;

import java.awt.*;

public class TreeViewRequestController implements ExtensionProvidedHttpRequestEditor {
    private final TreeViewUI treeViewUI = new TreeViewUI();
    private Component uiRootComponent;

    public TreeViewRequestController(EditorCreationContext creationContext) {
    }

    @Override
    public HttpRequest getRequest() {
        return null;
    }

    @Override
    public void setRequestResponse(HttpRequestResponse requestResponse) {
        treeViewUI.setHttpRequestResponse(requestResponse);
    }

    @Override
    public boolean isEnabledFor(HttpRequestResponse requestResponse) {
        // TODO: check if request body is parsable
        return true;
    }

    @Override
    public String caption() {
        return "Tree View";
    }

    @Override
    public Component uiComponent() {
        if (uiRootComponent == null) {
            uiRootComponent = treeViewUI.$$$getRootComponent$$$();
        }
        return uiRootComponent;
    }

    @Override
    public Selection selectedData() {
        // TODO: populater selection can be useful
        return null;
    }

    @Override
    public boolean isModified() {
        // TODO: ability to edit values
        return false;
    }
}

package com.bureauveritas.control;

import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.http.message.requests.HttpRequest;
import burp.api.montoya.ui.Selection;
import burp.api.montoya.ui.editor.extension.EditorCreationContext;
import burp.api.montoya.ui.editor.extension.ExtensionProvidedHttpRequestEditor;
import com.bureauveritas.BurpApi;
import com.bureauveritas.view.TreeViewUI;

import javax.swing.*;
import java.awt.*;

public class TreeViewRequestProvider implements ExtensionProvidedHttpRequestEditor {
    private final TreeViewUI treeViewUI = new TreeViewUI();
    private Component uiRootComponent;
    private Integer requestResponseHash;

    public TreeViewRequestProvider(EditorCreationContext creationContext) {
    }

    @Override
    public HttpRequest getRequest() {
        return null;
    }

    @Override
    public void setRequestResponse(HttpRequestResponse requestResponse) {
        sendRequestResponseToTable(requestResponse);
        BurpApi.getInstance().logging().logToOutput("TreeViewRequestProvider setRequestResponse");
    }

    @Override
    public boolean isEnabledFor(HttpRequestResponse requestResponse) {
        // TODO: check if request body is parsable
        BurpApi.getInstance().logging().logToOutput("TreeViewRequestProvider isEnabledFor");
        sendRequestResponseToTable(requestResponse);
        return true;
    }

    private void sendRequestResponseToTable(HttpRequestResponse requestResponse) {
        if (uiRootComponent == null) {
            return;
        }
        BurpApi.getInstance().logging().logToOutput("stored hash: " + requestResponseHash + ", new hash: " + requestResponse.hashCode());
        // FIXME: checking hash causes table to not update w/ data despite calling setHttpRequestResponse. Maybe UI timing issue
//        if (requestResponseHash == null || !requestResponseHash.equals(requestResponse.hashCode())) {
            BurpApi.getInstance().logging().logToOutput("updating request.....");
            BurpApi.getInstance().logging().logToOutput(requestResponse.request().toString());
            treeViewUI.setHttpRequestResponse(requestResponse);
//        }
        requestResponseHash = requestResponse.hashCode();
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
        // TODO: populating selection can be useful
        return null;
    }

    @Override
    public boolean isModified() {
        // TODO: ability to edit values
        return false;
    }
}

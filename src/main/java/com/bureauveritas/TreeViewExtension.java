package com.bureauveritas;

import burp.api.montoya.BurpExtension;
import burp.api.montoya.MontoyaApi;
import com.bureauveritas.control.TreeViewRequestProvider;
import com.bureauveritas.view.TreeViewContextMenuItems;
import com.bureauveritas.view.TreeViewSandboxUI;

public class TreeViewExtension implements BurpExtension {
    private static final String extensionName = "Tree View";
    @Override
    public void initialize(MontoyaApi api) {
        BurpApi.setInstance(api);
        api.extension().setName(extensionName);

        api.userInterface().registerHttpRequestEditorProvider(TreeViewRequestProvider::new);
        api.userInterface().registerSuiteTab(extensionName, TreeViewSandboxUI.getInstance().$$$getRootComponent$$$());
        api.userInterface().registerContextMenuItemsProvider(new TreeViewContextMenuItems());
    }
}

package com.bureauveritas.view;

import burp.api.montoya.ui.contextmenu.ContextMenuEvent;
import burp.api.montoya.ui.contextmenu.ContextMenuItemsProvider;
import burp.api.montoya.ui.contextmenu.WebSocketContextMenuEvent;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class TreeViewContextMenuItems implements ContextMenuItemsProvider {
    @Override
    public List<Component> provideMenuItems(ContextMenuEvent event) {
        List<Component> menuItems = new ArrayList<>();

        event.messageEditorRequestResponse().ifPresent(editorRequestResponse -> {
            if (editorRequestResponse.requestResponse().request().body().length() > 0) {
                JMenuItem sendRequestMenuItem = new JMenuItem("Send to Tree View Sandbox (Request)");
                sendRequestMenuItem.addActionListener(e ->
                    TreeViewSandboxUI.getInstance()
                        .handleSendTo(editorRequestResponse.requestResponse().request().body())
                );
                menuItems.add(sendRequestMenuItem);
            }

            if (editorRequestResponse.requestResponse().hasResponse() &&
                editorRequestResponse.requestResponse().response().body().length() > 0
            ) {
                JMenuItem sendResponseMenuItem = new JMenuItem("Send to Tree View Sandbox (Response)");
                sendResponseMenuItem.addActionListener(e ->
                    TreeViewSandboxUI.getInstance()
                        .handleSendTo(editorRequestResponse.requestResponse().response().body())
                );
                menuItems.add(sendResponseMenuItem);
            }

        });

        return menuItems;
    }

    @Override
    public List<Component> provideMenuItems(WebSocketContextMenuEvent event) {
        List<Component> menuItems = new ArrayList<>();

        event.messageEditorWebSocket().ifPresent(editorWebSocket -> {
            JMenuItem sendMenuItem = new JMenuItem("Send to Tree View Sandbox");
            sendMenuItem.addActionListener(e ->
                TreeViewSandboxUI.getInstance().handleSendTo(editorWebSocket.getContents()));

            menuItems.add(sendMenuItem);
        });

        return menuItems;
    }
}

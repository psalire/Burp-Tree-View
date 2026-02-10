package com.bureauveritas.view;

import burp.api.montoya.core.ByteArray;
import burp.api.montoya.ui.editor.WebSocketMessageEditor;
import com.bureauveritas.BurpApi;
import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import com.intellij.uiDesigner.core.Spacer;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.FontUIResource;
import javax.swing.text.JTextComponent;
import javax.swing.text.StyleContext;
import java.awt.*;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Objects;

public class TreeViewSandboxUI {
    private JPanel panelRoot;
    private final WebSocketMessageEditor burpEditor =
        BurpApi.getInstance().userInterface().createWebSocketMessageEditor();
    private final TreeViewUI treeViewUI = new TreeViewUI();
    private JComponent componentTreeView;
    private JComponent componentTextEditor;
    private JButton buttonUpdate;
    private JComboBox<String> comboBoxAutoUpdateOnOff;
    private JButton buttonLoadExample;
    private JComponent componentMatchAndTransformComponent;
    private final ArrayList<JTextComponent> foundTextComponents = new ArrayList<>();
    private final ArrayList<UpdateTreeViewDocumentListener> attachedListeners = new ArrayList<>();
    private static TreeViewSandboxUI instance;

    public static TreeViewSandboxUI getInstance() {
        if (instance == null) {
            instance = new TreeViewSandboxUI();
        }
        return instance;
    }

    private TreeViewSandboxUI() {
        $$$setupUI$$$();

        comboBoxAutoUpdateOnOff.addItem("On");
        comboBoxAutoUpdateOnOff.addItem("Off");

        comboBoxAutoUpdateOnOff.addActionListener(e -> {
            boolean isOn = Objects.equals(comboBoxAutoUpdateOnOff.getSelectedItem(), "On");
            if (isOn) {
                attachBurpEditorListeners();
            }
            else {
                removeBurpEditorListeners();
            }
        });

        SwingUtilities.invokeLater(() -> {
            // Burp doesn't provide a way to add a listener
            // So, hack by traversing the component tree add listening to all text components
            findTextComponents(componentTextEditor, foundTextComponents);
            attachBurpEditorListeners();

            // Set an initial value
            loadExample();
            BurpApi.getInstance().userInterface().applyThemeToComponent(panelRoot);
        });

        buttonUpdate.addActionListener(e ->
            treeViewUI.setByteArray(burpEditor.getContents())
        );
        buttonLoadExample.addActionListener(e -> loadExample());
    }

    public void handleSendTo(ByteArray byteArray) {
        burpEditor.setContents(byteArray);
    }

    public void loadExample() {
        burpEditor.setContents(ByteArray.byteArray("{\"store\":{\"book\":[{\"category\":\"reference\",\"author\":\"Nigel Rees\",\"title\":\"Sayings of the Century\",\"price\":8.95},{\"category\":\"fiction\",\"author\":\"Evelyn Waugh\",\"title\":\"Sword of Honour\",\"price\":12.99},{\"category\":\"fiction\",\"author\":\"Herman Melville\",\"title\":\"Moby Dick\",\"isbn\":\"0-553-21311-3\",\"price\":8.99},{\"category\":\"fiction\",\"author\":\"J. R. R. Tolkien\",\"title\":\"The Lord of the Rings\",\"isbn\":\"0-395-19395-8\",\"price\":22.99}],\"bicycle\":{\"color\":\"red\",\"price\":19.95}},\"expensive\":10}"));
        treeViewUI.setByteArray(burpEditor.getContents());
    }

    private void attachBurpEditorListeners() {
        // Only attach if not already attached
        if (attachedListeners.isEmpty()) {
            for (JTextComponent textComponent : foundTextComponents) {
                UpdateTreeViewDocumentListener listener = new UpdateTreeViewDocumentListener();
                textComponent.getDocument().addDocumentListener(listener);
                attachedListeners.add(listener);
            }
        }
    }

    private void removeBurpEditorListeners() {
        for (int i = 0; i < foundTextComponents.size() && i < attachedListeners.size(); i++) {
            // added in the same order, so should be safe to assume same index
            foundTextComponents.get(i).getDocument().removeDocumentListener(attachedListeners.get(i));
        }
        attachedListeners.clear();
    }

    private class UpdateTreeViewDocumentListener implements DocumentListener {
        private void update() {
            SwingUtilities.invokeLater(() -> {
                try {
                    treeViewUI.setByteArray(burpEditor.getContents());
                } catch (Exception e) {
                    // Exceptions are expected with this hack, don't log
                }
            });
        }

        @Override
        public void insertUpdate(DocumentEvent e) {
            update();
        }

        @Override
        public void removeUpdate(DocumentEvent e) {
            update();
        }

        @Override
        public void changedUpdate(DocumentEvent e) {
            update();
        }
    }

    public static JTextComponent findTextComponents(Component c, ArrayList<JTextComponent> textComponents) {
        if (c == null) {
            return null;
        }
        if (c instanceof JTextComponent found) {
            return found;
        }
        if (c instanceof Container container) {
            for (Component child : container.getComponents()) {
                JTextComponent found = findTextComponents(child, textComponents);
                if (found != null) {
                    textComponents.add(found);
                }
            }
        }
        return null;
    }

    /**
     * Method generated by IntelliJ IDEA GUI Designer
     * >>> IMPORTANT!! <<<
     * DO NOT edit this method OR call it in your code!
     *
     * @noinspection ALL
     */
    private void $$$setupUI$$$() {
        createUIComponents();
        panelRoot = new JPanel();
        panelRoot.setLayout(new GridLayoutManager(1, 1, new Insets(0, 0, 0, 0), -1, -1));
        final JTabbedPane tabbedPane1 = new JTabbedPane();
        panelRoot.add(tabbedPane1, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, new Dimension(200, 200), null, 0, false));
        final JPanel panel1 = new JPanel();
        panel1.setLayout(new GridLayoutManager(1, 1, new Insets(10, 10, 10, 10), -1, -1));
        tabbedPane1.addTab("Sandbox", panel1);
        final JSplitPane splitPane1 = new JSplitPane();
        splitPane1.setResizeWeight(0.5);
        panel1.add(splitPane1, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, new Dimension(200, 200), null, 0, false));
        final JPanel panel2 = new JPanel();
        panel2.setLayout(new GridLayoutManager(1, 1, new Insets(10, 10, 10, 10), -1, -1));
        splitPane1.setRightComponent(panel2);
        panel2.setBorder(BorderFactory.createTitledBorder(null, "Tree View", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, this.$$$getFont$$$(null, Font.BOLD, -1, panel2.getFont()), null));
        panel2.add(componentTreeView, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        final JPanel panel3 = new JPanel();
        panel3.setLayout(new GridLayoutManager(2, 1, new Insets(10, 10, 10, 10), -1, -1));
        splitPane1.setLeftComponent(panel3);
        panel3.setBorder(BorderFactory.createTitledBorder(null, "Raw Editor", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, this.$$$getFont$$$(null, Font.BOLD, -1, panel3.getFont()), null));
        panel3.add(componentTextEditor, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        final JPanel panel4 = new JPanel();
        panel4.setLayout(new GridLayoutManager(1, 5, new Insets(0, 0, 0, 0), -1, -1));
        panel3.add(panel4, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, true));
        buttonUpdate = new JButton();
        buttonUpdate.setText("Refresh Tree View");
        panel4.add(buttonUpdate, new GridConstraints(0, 3, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label1 = new JLabel();
        label1.setText("Auto Update");
        panel4.add(label1, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        comboBoxAutoUpdateOnOff = new JComboBox();
        panel4.add(comboBoxAutoUpdateOnOff, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, 1, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        buttonLoadExample = new JButton();
        buttonLoadExample.setText("Load Example");
        panel4.add(buttonLoadExample, new GridConstraints(0, 2, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_NONE, 1, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final Spacer spacer1 = new Spacer();
        panel4.add(spacer1, new GridConstraints(0, 4, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, 1, null, null, null, 0, false));
        final JPanel panel5 = new JPanel();
        panel5.setLayout(new GridLayoutManager(1, 1, new Insets(10, 10, 10, 10), -1, -1));
        tabbedPane1.addTab("Match & Transform", panel5);
        panel5.add(componentMatchAndTransformComponent, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
    }

    /**
     * @noinspection ALL
     */
    private Font $$$getFont$$$(String fontName, int style, int size, Font currentFont) {
        if (currentFont == null) return null;
        String resultName;
        if (fontName == null) {
            resultName = currentFont.getName();
        }
        else {
            Font testFont = new Font(fontName, Font.PLAIN, 10);
            if (testFont.canDisplay('a') && testFont.canDisplay('1')) {
                resultName = fontName;
            }
            else {
                resultName = currentFont.getName();
            }
        }
        Font font = new Font(resultName, style >= 0 ? style : currentFont.getStyle(), size >= 0 ? size : currentFont.getSize());
        boolean isMac = System.getProperty("os.name", "").toLowerCase(Locale.ENGLISH).startsWith("mac");
        Font fontWithFallback = isMac ? new Font(font.getFamily(), font.getStyle(), font.getSize()) : new StyleContext().getFont(font.getFamily(), font.getStyle(), font.getSize());
        return fontWithFallback instanceof FontUIResource ? fontWithFallback : new FontUIResource(fontWithFallback);
    }

    /**
     * @noinspection ALL
     */
    public JComponent $$$getRootComponent$$$() {
        return panelRoot;
    }

    private void createUIComponents() {
        componentTextEditor = (JComponent) burpEditor.uiComponent();
        componentTreeView = treeViewUI.$$$getRootComponent$$$();
        componentMatchAndTransformComponent = MatchAndTransformUI.getNewComponentInstance();
    }
}

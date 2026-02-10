package com.bureauveritas.view;

import burp.api.montoya.core.ByteArray;
import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.ui.editor.EditorOptions;
import burp.api.montoya.ui.editor.WebSocketMessageEditor;
import com.bureauveritas.BurpApi;
import com.bureauveritas.control.SearchMethod;
import com.bureauveritas.control.TreeTableController;
import com.bureauveritas.model.TreeHistoryEntry;
import com.bureauveritas.model.TreeInputHistory;
import com.bureauveritas.view.component.JButtonZeroMargin;
import com.bureauveritas.view.component.JTextFieldWithPlaceholder;
import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import com.intellij.uiDesigner.core.Spacer;
import tools.jackson.databind.ObjectMapper;

import javax.swing.*;
import javax.swing.plaf.FontUIResource;
import javax.swing.text.StyleContext;
import java.awt.*;
import java.awt.event.*;
import java.util.Locale;

public class TreeViewUI {
    private JPanel panelRoot;
    private JTable table;
    private JLabel labelPath;
    private JTextField textFieldSearch;
    private JButton buttonExpandAll;
    private JButton buttonCollapseAll;
    private JButton buttonGoTransform;
    private JComboBox<SearchMethod> comboBoxSearchType;
    private final WebSocketMessageEditor burpEditorPreview =
        BurpApi.getInstance().userInterface().createWebSocketMessageEditor(EditorOptions.READ_ONLY);
    private JComponent componentBurpEditorPreviewText;
    private JButton buttonShowHidePreview;
    private JSplitPane splitPane;
    private JPanel panelPreviewContainer;
    private JButton buttonUpdateRequest;
    private JLabel labelUpdateHint;
    private JButton buttonSendToSandbox;
    private JButtonZeroMargin buttonPrev;
    private JButtonZeroMargin buttonNext;
    private final TreeTableController treeTableController = new TreeTableController();
    private boolean isPreviewVisible = true;
    private final ObjectMapper jsonMapper = new ObjectMapper();
    private TreeInputHistory treeInputHistory = new TreeInputHistory();

    public TreeViewUI() {
        $$$setupUI$$$();

        BurpApi.getInstance().userInterface().applyThemeToComponent(panelRoot);

        buttonPrev.setEnabled(false);
        buttonNext.setEnabled(false);
        buttonUpdateRequest.setEnabled(false);

        labelUpdateHint.setForeground(FontColorUtils.lighter(UIManager.getColor("Label.foreground")));

        comboBoxSearchType.addItem(SearchMethod.REGEX);
        comboBoxSearchType.addItem(SearchMethod.JQ);
        comboBoxSearchType.addItem(SearchMethod.JSONPATH);
        comboBoxSearchType.addItem(SearchMethod.JMESPATH);

        togglePreview(null); // Hide preview by default

        // Handle enter press
        textFieldSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    buttonGoTransform.doClick();
                }
            }
        });
        // Listen to table selection to update the path string
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                labelPath.setText(treeTableController.getPathStringByRow(selectedRow));
            }
        });
        // Listen to table data updates
        table.getModel().addTableModelListener(e -> {
            BurpApi.getInstance().logging().logToOutput("Table updated event");
            burpEditorPreview.setContents(
                ByteArray.byteArray(jsonMapper.writeValueAsBytes(treeTableController.getRootTreeNode().getJsonNode()))
            );
        });

        buttonCollapseAll.addActionListener(treeTableController::collapseAll);
        buttonExpandAll.addActionListener(treeTableController::expandAll);
        buttonShowHidePreview.addActionListener(this::togglePreview);
        buttonSendToSandbox.addActionListener(e ->
            TreeViewSandboxUI.getInstance().handleSendTo(burpEditorPreview.getContents()));
        buttonGoTransform.addActionListener(e -> {
            SearchMethod searchMethod = (SearchMethod) comboBoxSearchType.getSelectedItem();
            if (searchMethod != null) {
                String query = textFieldSearch.getText();
                BurpApi.getInstance().logging().logToOutput("query: " + query);
                BurpApi.getInstance().logging().logToOutput("transforming...");
                try {
                    String transformed = searchMethod.getTransformer()
                        .transformAsString(treeTableController.getRootTreeNode(), query);
                    BurpApi.getInstance().logging().logToOutput("transformed: " + transformed);
                    BurpApi.getInstance().logging().logToOutput("building tree...");
                    treeTableController.buildTree(transformed);
                    BurpApi.getInstance().logging().logToOutput("adding to history...");
                    treeInputHistory.addEntry(new TreeHistoryEntry(
                        treeTableController.getRootTreeNode().getJsonNode().deepCopy(),
                        query,
                        (SearchMethod) comboBoxSearchType.getSelectedItem()
                    ));
                    // The preview view listens to table changes for the tree,
                    // but need to manually set the preview to account for non-tree outputs
                    BurpApi.getInstance().logging().logToOutput("setting contents...");
                    burpEditorPreview.setContents(ByteArray.byteArray(transformed));
                }
                catch (Exception ex) {
                    BurpApi.getInstance().logging().logToOutput("Exception...");
                    BurpApi.getInstance().logging().logToError(ex);
                    BurpApi.getInstance().logging().logToOutput("Setting contents...");
                    burpEditorPreview.setContents(ByteArray.byteArray(ex.toString()));
                    BurpApi.getInstance().logging().logToOutput("Adding entry...");
                    treeInputHistory.addEntry(new TreeHistoryEntry(
                        null,
                        query,
                        (SearchMethod) comboBoxSearchType.getSelectedItem())
                    );
                }
                finally {
                    renderPrevNextButtons();
                }
            }
        });
        buttonPrev.addActionListener(e -> handleTreeHistoryEntry(treeInputHistory.getPrevEntry()));
        buttonNext.addActionListener(e -> handleTreeHistoryEntry(treeInputHistory.getNextEntry()));
    }

    public void handleTreeHistoryEntry(TreeHistoryEntry entry) {
        if (entry != null) {
            treeTableController.buildTree(entry.node());
            textFieldSearch.setText(entry.query());
            comboBoxSearchType.setSelectedItem(entry.searchMethod());
        }
        renderPrevNextButtons();
    }

    public void setHttpRequestResponse(HttpRequestResponse requestResponse) {
        BurpApi.getInstance().logging().logToOutput("TreeViewUI setHttpRequestResponse");
        treeTableController.buildTree(requestResponse.request().body());
        treeInputHistory.clear();
        resetTreeInputHistory();
    }

    public void setByteArray(ByteArray byteArray) {
        treeTableController.buildTree(byteArray);
        treeInputHistory.clear();
        resetTreeInputHistory();
    }

    private void resetTreeInputHistory() {
        // Add the initial history entry
        treeInputHistory.addEntry(new TreeHistoryEntry(
            treeTableController.getRootTreeNode().getJsonNode().deepCopy(),
            null,
            (SearchMethod) comboBoxSearchType.getSelectedItem())
        );
        renderPrevNextButtons();
    }

    private void renderPrevNextButtons() {
        buttonPrev.setEnabled(treeInputHistory.hasPrevEntry());
        buttonNext.setEnabled(treeInputHistory.hasNextEntry());
    }

    private void togglePreview(ActionEvent e) {
        isPreviewVisible = !isPreviewVisible;
        if (isPreviewVisible) {
            splitPane.setBottomComponent(panelPreviewContainer);
            buttonShowHidePreview.setText("Hide Preview");
        }
        else {
            splitPane.setBottomComponent(null);
            buttonShowHidePreview.setText("Show Preview");
        }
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
        panelRoot.setLayout(new GridLayoutManager(2, 1, new Insets(0, 0, 0, 0), -1, -1));
        splitPane = new JSplitPane();
        splitPane.setOrientation(0);
        splitPane.setResizeWeight(0.5);
        panelRoot.add(splitPane, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, new Dimension(200, 200), null, 0, false));
        final JPanel panel1 = new JPanel();
        panel1.setLayout(new GridLayoutManager(4, 1, new Insets(0, 0, 0, 0), -1, -1));
        splitPane.setLeftComponent(panel1);
        final JScrollPane scrollPane1 = new JScrollPane();
        panel1.add(scrollPane1, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        scrollPane1.setViewportView(table);
        final JPanel panel2 = new JPanel();
        panel2.setLayout(new GridLayoutManager(1, 1, new Insets(5, 5, 0, 5), -1, -1));
        panel1.add(panel2, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        labelPath = new JLabel();
        Font labelPathFont = this.$$$getFont$$$(null, Font.ITALIC, -1, labelPath.getFont());
        if (labelPathFont != null) labelPath.setFont(labelPathFont);
        labelPath.setText(" ");
        panel2.add(labelPath, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JPanel panel3 = new JPanel();
        panel3.setLayout(new GridLayoutManager(1, 7, new Insets(0, 10, 0, 10), -1, -1));
        panel1.add(panel3, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        panel3.add(textFieldSearch, new GridConstraints(0, 2, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));
        buttonExpandAll = new JButton();
        buttonExpandAll.setText("Expand All");
        panel3.add(buttonExpandAll, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        buttonCollapseAll = new JButton();
        buttonCollapseAll.setText("Collapse All");
        panel3.add(buttonCollapseAll, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        buttonGoTransform = new JButton();
        buttonGoTransform.setText("Go");
        panel3.add(buttonGoTransform, new GridConstraints(0, 4, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        comboBoxSearchType = new JComboBox();
        panel3.add(comboBoxSearchType, new GridConstraints(0, 3, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        buttonPrev = new JButtonZeroMargin();
        buttonPrev.setText("<");
        panel3.add(buttonPrev, new GridConstraints(0, 5, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        buttonNext = new JButtonZeroMargin();
        buttonNext.setText(">");
        panel3.add(buttonNext, new GridConstraints(0, 6, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        final JPanel panel4 = new JPanel();
        panel4.setLayout(new GridLayoutManager(1, 3, new Insets(0, 5, 5, 5), -1, -1));
        panel1.add(panel4, new GridConstraints(3, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, true));
        buttonUpdateRequest = new JButton();
        buttonUpdateRequest.setText("Apply");
        panel4.add(buttonUpdateRequest, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final Spacer spacer1 = new Spacer();
        panel4.add(spacer1, new GridConstraints(0, 2, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, 1, null, null, null, 0, false));
        labelUpdateHint = new JLabel();
        Font labelUpdateHintFont = this.$$$getFont$$$(null, Font.ITALIC, -1, labelUpdateHint.getFont());
        if (labelUpdateHintFont != null) labelUpdateHint.setFont(labelUpdateHintFont);
        labelUpdateHint.setText("Update the source with the transformed tree");
        panel4.add(labelUpdateHint, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        panelPreviewContainer = new JPanel();
        panelPreviewContainer.setLayout(new GridLayoutManager(2, 1, new Insets(5, 5, 5, 5), -1, -1));
        splitPane.setRightComponent(panelPreviewContainer);
        final JPanel panel5 = new JPanel();
        panel5.setLayout(new GridLayoutManager(1, 1, new Insets(0, 0, 0, 0), -1, -1));
        panelPreviewContainer.add(panel5, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        panel5.add(componentBurpEditorPreviewText, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        final JPanel panel6 = new JPanel();
        panel6.setLayout(new GridLayoutManager(1, 2, new Insets(0, 0, 0, 0), -1, -1));
        panelPreviewContainer.add(panel6, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_NORTH, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, true));
        final JLabel label1 = new JLabel();
        Font label1Font = this.$$$getFont$$$(null, Font.BOLD, -1, label1.getFont());
        if (label1Font != null) label1.setFont(label1Font);
        label1.setText("Preview");
        panel6.add(label1, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final Spacer spacer2 = new Spacer();
        panel6.add(spacer2, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, 1, null, null, null, 0, false));
        final JPanel panel7 = new JPanel();
        panel7.setLayout(new GridLayoutManager(1, 3, new Insets(0, 5, 5, 5), -1, -1));
        panelRoot.add(panel7, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, true));
        buttonShowHidePreview = new JButton();
        buttonShowHidePreview.setText("Hide Preview");
        panel7.add(buttonShowHidePreview, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final Spacer spacer3 = new Spacer();
        panel7.add(spacer3, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, 1, null, null, null, 0, false));
        buttonSendToSandbox = new JButton();
        buttonSendToSandbox.setText("Send to Sandbox");
        panel7.add(buttonSendToSandbox, new GridConstraints(0, 2, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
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
        table = treeTableController.getTable();
        table.getTableHeader().setDefaultRenderer(
            new LeftAlignHeaderCellRenderer(table.getTableHeader().getDefaultRenderer()));

        componentBurpEditorPreviewText = (JComponent) burpEditorPreview.uiComponent();

        textFieldSearch = new JTextFieldWithPlaceholder("Search/Transform Tree");
    }
}

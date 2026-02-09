package com.bureauveritas.view.component;

import javax.swing.*;
import java.awt.*;

public class JButtonZeroMargin extends JButton {
    public JButtonZeroMargin() {
        super();
        Insets defaultInsets = UIManager.getInsets("Button.margin");
        this.setMargin(new Insets(defaultInsets.top,0,defaultInsets.bottom,0));
    }
}

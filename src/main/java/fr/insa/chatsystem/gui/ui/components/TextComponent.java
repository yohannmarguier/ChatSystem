package fr.insa.chatsystem.gui.ui.components;

import javax.swing.*;

import fr.insa.chatsystem.gui.ui.controller.PseudoController;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.Objects;

/** Component that creates a text box to write your pseudo */
public class TextComponent extends JTextField {

    public CardLayout cardLayout = new CardLayout();

    // Defining placeholder string and a boolean for check.
    private final String placeholder;
    private boolean showingPlaceholder;
    public boolean isPseudoOK;



    public TextComponent(String placeholder) {
        super();

        // Check if placeholder is NULL or not.
        this.placeholder = Objects.requireNonNullElse(placeholder, "");
        this.showingPlaceholder = false;
        this.isPseudoOK = false;

        // Edit component.
        this.setColumns(20);
        this.setHorizontalAlignment(JTextField.CENTER);

        // Cursor message.
        this.setToolTipText("Type your nickname here and press Enter");

        enablePlaceholder();

        this.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (showingPlaceholder) {
                    setText("");
                    setForeground(Color.BLACK);
                    showingPlaceholder = false;
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (getText().trim().isEmpty()) {
                    enablePlaceholder();
                }
            }
        });

        this.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

            }
        });
    }

    private void enablePlaceholder() {
        if (!placeholder.isEmpty()) {
            showingPlaceholder = true;
            setText(placeholder);
            setForeground(Color.GRAY);
        } else {
            showingPlaceholder = false;
            setText("");
        }
    }

    // Connect to the server using the given nickname (pseudo)
    public void connectionUser(PseudoController controller) {
        if (showingPlaceholder) {
            JOptionPane.showMessageDialog(TextComponent.this, "Please enter a nickname.", "Missing nickname",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        String nickname = getText().trim();

        if (nickname.isEmpty()) {
            JOptionPane.showMessageDialog(TextComponent.this, "Please enter a nickname.", "Invalid nickname",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (!controller.connect(nickname)) {
            JOptionPane.showMessageDialog(TextComponent.this, "Please enter a nickname.", "Invalid nickname",
                    JOptionPane.WARNING_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(TextComponent.this, "Nickname set to: " + nickname, "Nickname",
                    JOptionPane.INFORMATION_MESSAGE);
            setEditable(false);
            setForeground(new Color(0, 128, 0));

            isPseudoOK = true;
        }
    }

}

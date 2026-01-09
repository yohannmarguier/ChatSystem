package fr.insa.chatsystem.gui.view;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Minimal login view: pseudo input + connect button.
 */
public final class LoginView extends JPanel {

    private final JTextField pseudoField = new JTextField(20);
    private final JButton connectBtn = new JButton("Connect");
    private final JLabel statusLabel = new JLabel(" ");

    private Consumer<String> onConnect = s -> {};

    public LoginView() {
        setLayout(new GridBagLayout());

        var gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        add(new JLabel("Pseudo:"), gbc);

        gbc.gridx = 1;
        add(pseudoField, gbc);

        gbc.gridx = 1; gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.EAST;
        add(connectBtn, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(statusLabel, gbc);

        connectBtn.addActionListener(e -> {
            String pseudo = pseudoField.getText();
            if (pseudo != null) pseudo = pseudo.trim();
            onConnect.accept(pseudo == null ? "" : pseudo);
        });


    }

    public void setOnConnect(Consumer<String> onConnect) {
        this.onConnect = Objects.requireNonNull(onConnect, "onConnect");
    }

    public void setStatus(String textOrBlank) {
        statusLabel.setText(textOrBlank == null ? " " : textOrBlank);
    }
}


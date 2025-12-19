package fr.insa.chatsystem.gui.ui.panels;

import fr.insa.chatsystem.gui.ui.MainFrame;
import fr.insa.chatsystem.gui.ui.components.TextComponent;
import fr.insa.chatsystem.gui.ui.controller.PseudoController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;


public class EnterPseudoPanel extends JPanel{

    public static final String PLACEHOLDER = "Enter nickname";

    PseudoController controller;

    public EnterPseudoPanel(MainFrame frame, PseudoController controller) {
        this.setLayout(new BorderLayout());
        this.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        
        this.controller = controller;
        
        // Create a string label positioned on the left side of the panel.
        JLabel nicknameLabel = new JLabel("Nickname:");
        nicknameLabel.setHorizontalAlignment(SwingConstants.CENTER);
        nicknameLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));
        add(nicknameLabel, BorderLayout.WEST);

        TextComponent component = new TextComponent(PLACEHOLDER);
        add(component, BorderLayout.CENTER);

        JButton sendButton = new JButton("Send");
        add(sendButton, BorderLayout.SOUTH);

        sendButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                boolean ok = component.connectionUser(EnterPseudoPanel.this.controller);
                if (ok) {
                    frame.switchPanel("Chatroom");
                }
            }
        });

    }

}

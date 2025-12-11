package fr.insa.chatsystem.gui.ui;

import fr.insa.chatsystem.gui.ui.controller.PseudoController;
import fr.insa.chatsystem.gui.ui.panels.*;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame{

    private JPanel mainPanel;
    private CardLayout cardLayout;

    public MainFrame(String title) {
        setTitle(title);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Creating card layout to pass through panels
        mainPanel = new JPanel();
        cardLayout = new CardLayout();
        mainPanel.setLayout(cardLayout);

        PseudoController controller = new PseudoController() {
            @Override
            public boolean connect(String pseudo) {
                // TODO: Implement actual connection logic here
                return pseudo != null && !pseudo.trim().isEmpty();
            }
        };

        EnterPseudoPanel pseudoPanel = new EnterPseudoPanel(this, controller);
        JPanel panel2 = new JPanel();

        mainPanel.add(pseudoPanel, "Enter Nickname");
        mainPanel.add(panel2, "Chatroom");

        // Add main panel to the frame.
        getContentPane().add(mainPanel, BorderLayout.NORTH);

        // Size the frame using pack after layout adjustments.
        pack();

        // Center the window and prevent awkward resizing while in the demo.
        setLocationRelativeTo(null);
        setResizable(false);

        // Show all the contents inside the frame.
        setVisible(true);

    }

    // Method to switch panels
    public void switchPanel(String panelName) {
        cardLayout.show(mainPanel, panelName);
    }

}

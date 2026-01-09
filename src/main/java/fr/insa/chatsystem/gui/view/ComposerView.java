package fr.insa.chatsystem.gui.view;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.function.Consumer;

public final class ComposerView extends JPanel {

    private final JTextField input = new JTextField();
    private final JButton attach = new JButton("+");
    private final JButton send = new JButton("↑");

    private Consumer<String> onSend = t -> {};
    private Consumer<String> onAttach = fileRef -> {};

    public ComposerView() {
        setOpaque(false);
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));

        int pillH = 44;
        int sideW = 66;

        Color pillBg = new Color(0xF2F2F2);
        int radius = 24;

        // Left pill
        RoundedBubblePanel leftPill = new RoundedBubblePanel(pillBg, radius);
        leftPill.setOpaque(false);
        leftPill.setLayout(new BorderLayout());
        leftPill.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        leftPill.setPreferredSize(new Dimension(sideW, pillH));
        stylePillButton(attach);
        leftPill.add(attach, BorderLayout.CENTER);

        // Middle pill
        RoundedBubblePanel middlePill = new RoundedBubblePanel(pillBg, radius);
        middlePill.setOpaque(false);
        middlePill.setLayout(new BorderLayout());
        middlePill.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        middlePill.setPreferredSize(new Dimension(10, pillH));
        styleInput(input);
        middlePill.add(input, BorderLayout.CENTER);

        // Right pill
        RoundedBubblePanel rightPill = new RoundedBubblePanel(pillBg, radius);
        rightPill.setOpaque(false);
        rightPill.setLayout(new BorderLayout());
        rightPill.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        rightPill.setPreferredSize(new Dimension(sideW, pillH));
        stylePillButton(send);
        rightPill.add(send, BorderLayout.CENTER);

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridy = 0;

        gc.gridx = 0;
        gc.insets = new Insets(0, 0, 0, 10);
        gc.fill = GridBagConstraints.NONE;
        gc.weightx = 0;
        add(leftPill, gc);

        gc.gridx = 1;
        gc.insets = new Insets(0, 0, 0, 0);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;
        add(middlePill, gc);

        gc.gridx = 2;
        gc.insets = new Insets(0, 10, 0, 0);
        gc.fill = GridBagConstraints.NONE;
        gc.weightx = 0;
        add(rightPill, gc);

        // --- Behavior ---
        send.addActionListener(e -> {
            String txt = input.getText().trim();
            if (!txt.isEmpty()) {
                onSend.accept(txt);
                input.setText("");
            }
        });

        input.addActionListener(e -> send.doClick());

        attach.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);

            int res = chooser.showOpenDialog(this);
            if (res == JFileChooser.APPROVE_OPTION) {
                File f = chooser.getSelectedFile();
                if (f != null) onAttach.accept(f.getAbsolutePath());
            }
        });
    }

    private static void stylePillButton(JButton b) {
        b.setFocusable(false);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);

        // important: keep glyph visible + centered
        b.setHorizontalAlignment(SwingConstants.CENTER);
        b.setVerticalAlignment(SwingConstants.CENTER);
        b.setMargin(new Insets(0, 0, 0, 0));

        b.setFont(b.getFont().deriveFont(Font.PLAIN, 18f));
    }

    private static void styleInput(JTextField f) {
        f.setBorder(BorderFactory.createEmptyBorder());
        f.setOpaque(false);
        f.setFont(f.getFont().deriveFont(Font.PLAIN, 16f));
        f.setColumns(1);
    }

    public void setOnSend(Consumer<String> onSend) { this.onSend = onSend; }
    public void setOnAttach(Consumer<String> onAttach) { this.onAttach = onAttach; }

    public void setEnabledForConversation(boolean enabled) {
        input.setEnabled(enabled);
        send.setEnabled(enabled);
        attach.setEnabled(enabled);
        if (!enabled) input.setText("");
    }
}
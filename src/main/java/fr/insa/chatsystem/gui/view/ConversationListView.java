package fr.insa.chatsystem.gui.view;

import fr.insa.chatsystem.gui.api.ConversationSummaryUI;
import fr.insa.chatsystem.gui.view.theme.Theme;
import fr.insa.chatsystem.gui.view.theme.ThemeManager;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

public final class ConversationListView extends JPanel {

    private Consumer<String> onSelect = id -> {};
    private String filter = "";
    private Theme th = ThemeManager.get();

    private final JTextField search = new JTextField();

    public ConversationListView() {
        setLayout(new BorderLayout());
        setOpaque(true);
        setBackground(Color.WHITE);

        // ---- iMessage-like search bar ----
        SearchBarView searchBar = new SearchBarView(search, "Recherche");

        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { update(); }
            @Override public void removeUpdate(DocumentEvent e) { update(); }
            @Override public void changedUpdate(DocumentEvent e) { update(); }

            private void update() {
                String raw = search.getText().trim();
                filter = raw.equalsIgnoreCase("Recherche") ? "" : raw.toLowerCase(Locale.ROOT);
                revalidate();
                repaint();
            }
        });

        add(searchBar, BorderLayout.NORTH);
    }

    public void setOnSelect(Consumer<String> onSelect) {
        this.onSelect = onSelect;
    }

    public void render(List<ConversationSummaryUI> conversations, String selectedIdOrNull) {
        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(true);
        listPanel.setBackground(Color.WHITE);

        for (var c : conversations) {
            if (!matchesFilter(c)) continue;

            boolean selected = selectedIdOrNull != null
                    && selectedIdOrNull.equals(c.conversationId());

            ConversationRowView row = new ConversationRowView(c, selected);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
            row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            row.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                    onSelect.accept(c.conversationId());
                }
            });

            listPanel.add(row);
            listPanel.add(new JSeparator(SwingConstants.HORIZONTAL));
        }

        listPanel.add(Box.createVerticalGlue());

        if (getComponentCount() > 1) remove(1);
        add(listPanel, BorderLayout.CENTER);

        revalidate();
        repaint();
    }

    private boolean matchesFilter(ConversationSummaryUI c) {
        if (filter.isEmpty()) return true;

        String t = c.title().toLowerCase(Locale.ROOT);
        String p = c.lastPreview().toLowerCase(Locale.ROOT);

        return t.contains(filter) || p.contains(filter);
    }

    /**
     * Rounded search bar container with icon + placeholder.
     */
    private static final class SearchBarView extends JPanel {

        private final JTextField field;
        private final String placeholder;

        private Theme th = ThemeManager.get();

        SearchBarView(JTextField field, String placeholder) {
            this.field = field;
            this.placeholder = placeholder;

            setOpaque(false);
            setLayout(new BorderLayout());
            setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // outer padding

            RoundedBubblePanel pill = new RoundedBubblePanel(th.inputTextBg(), 22);
            pill.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
            pill.setLayout(new BorderLayout(8, 0));

            JLabel icon = new JLabel("\uD83D\uDD0D"); // 🔍
            icon.setForeground(new Color(0x8E8E93));
            icon.setFont(icon.getFont().deriveFont(14f));

            field.setBorder(BorderFactory.createEmptyBorder());
            field.setOpaque(false);
            field.setBackground(new Color(0, 0, 0, 0));
            field.setFont(field.getFont().deriveFont(14f));

            // Placeholder (simple + reliable in Swing)
            field.setText(placeholder);
            field.setForeground(th.whisperTextFont());

            field.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override public void focusGained(java.awt.event.FocusEvent e) {
                    if (field.getText().equals(placeholder)) {
                        field.setText("");
                        field.setForeground(new Color(0x3A3A3C));
                    }
                }

                @Override public void focusLost(java.awt.event.FocusEvent e) {
                    if (field.getText().trim().isEmpty()) {
                        field.setText(placeholder);
                        field.setForeground(new Color(0x8E8E93));
                    }
                }
            });

            pill.add(icon, BorderLayout.WEST);
            pill.add(field, BorderLayout.CENTER);

            add(pill, BorderLayout.CENTER);
        }
    }
}
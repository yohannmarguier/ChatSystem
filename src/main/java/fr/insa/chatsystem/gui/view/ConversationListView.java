package fr.insa.chatsystem.gui.view;

import fr.insa.chatsystem.gui.api.ConversationSummaryUI;
import fr.insa.chatsystem.gui.view.theme.Theme;
import fr.insa.chatsystem.gui.view.theme.ThemeManager;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

public final class ConversationListView extends JPanel {

    private Consumer<String> onSelect = id -> {};
    private String filter = "";
    private Theme th = ThemeManager.get();

    private final JTextField search = new JTextField();

    // Keep last data so search can re-render the list
    private List<ConversationSummaryUI> lastConversations = List.of();
    private String lastSelectedIdOrNull = null;

    public ConversationListView() {
        setLayout(new BorderLayout());
        setOpaque(true);
        setBackground(Color.WHITE);

        // ---- iMessage-like search bar ----
        SearchBarView searchBar = new SearchBarView(search, "Recherche");

        // Re-render list when search changes (NOT just repaint)
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { onSearchChanged(); }
            @Override public void removeUpdate(DocumentEvent e) { onSearchChanged(); }
            @Override public void changedUpdate(DocumentEvent e) { onSearchChanged(); }
        });

        // ESC: exit search (lose focus), keep current search text/filter
        installEscapeToExitSearch(search);

        add(searchBar, BorderLayout.NORTH);
    }

    public void setOnSelect(Consumer<String> onSelect) {
        this.onSelect = onSelect;
    }

    public void render(List<ConversationSummaryUI> conversations, String selectedIdOrNull) {
        // store for live filtering
        this.lastConversations = (conversations == null) ? List.of() : conversations;
        this.lastSelectedIdOrNull = selectedIdOrNull;

        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(true);
        listPanel.setBackground(Color.WHITE);

        for (var c : lastConversations) {
            if (!matchesFilter(c)) continue;

            boolean selected = lastSelectedIdOrNull != null
                    && lastSelectedIdOrNull.equals(c.conversationId());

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

    private void onSearchChanged() {
        String raw = search.getText();
        if (raw == null) raw = "";
        raw = raw.trim();

        // IMPORTANT: the placeholder logic is handled inside SearchBarView via foreground color.
        // Here, we treat placeholder as empty if its color is the placeholder color.
        boolean isPlaceholder = SearchBarView.isPlaceholder(search);

        filter = isPlaceholder ? "" : raw.toLowerCase(Locale.ROOT);

        // Rebuild the list with the new filter
        render(lastConversations, lastSelectedIdOrNull);
    }

    private boolean matchesFilter(ConversationSummaryUI c) {
        if (filter.isEmpty()) return true;

        String t = safeLower(c.title());
        String p = safeLower(c.lastPreview());

        return t.contains(filter) || p.contains(filter);
    }

    private static String safeLower(String s) {
        if (s == null) return "";
        return s.toLowerCase(Locale.ROOT);
    }

    private static void installEscapeToExitSearch(JTextField field) {
        InputMap im = field.getInputMap(JComponent.WHEN_FOCUSED);
        ActionMap am = field.getActionMap();

        im.put(KeyStroke.getKeyStroke("ESCAPE"), "exitSearch");
        am.put("exitSearch", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                // Keep the current search text as-is, just exit focus.
                field.getCaret().setVisible(false);
                field.getCaret().setSelectionVisible(false);
                field.transferFocus(); // moves focus to next component
            }
        });
    }

    /**
     * Rounded search bar container with icon + placeholder.
     */
    private static final class SearchBarView extends JPanel {

        private final JTextField field;
        private final String placeholder;

        private Theme th = ThemeManager.get();

        // We use a stable placeholder color to detect placeholder state outside.
        private static final Color PLACEHOLDER_COLOR = new Color(0x8E8E93);
        private static final Color TEXT_COLOR = new Color(0x3A3A3C);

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
            icon.setForeground(PLACEHOLDER_COLOR);
            icon.setFont(icon.getFont().deriveFont(14f));

            field.setBorder(BorderFactory.createEmptyBorder());
            field.setOpaque(false);
            field.setBackground(new Color(0, 0, 0, 0));
            field.setFont(field.getFont().deriveFont(14f));

            // Placeholder init
            setPlaceholder(field, placeholder);

            field.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override public void focusGained(java.awt.event.FocusEvent e) {
                    if (isPlaceholder(field)) {
                        field.setText("");
                        field.setForeground(TEXT_COLOR);
                    }
                    field.getCaret().setVisible(true);
                }

                @Override public void focusLost(java.awt.event.FocusEvent e) {
                    if (field.getText().trim().isEmpty()) {
                        setPlaceholder(field, placeholder);
                    }
                }
            });

            pill.add(icon, BorderLayout.WEST);
            pill.add(field, BorderLayout.CENTER);

            add(pill, BorderLayout.CENTER);
        }

        private static void setPlaceholder(JTextField field, String placeholder) {
            field.setText(placeholder);
            field.setForeground(PLACEHOLDER_COLOR);
        }

        static boolean isPlaceholder(JTextField field) {
            // Most reliable: check the placeholder color (not the text equality)
            return PLACEHOLDER_COLOR.equals(field.getForeground());
        }
    }
}
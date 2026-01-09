package fr.insa.chatsystem.gui.view;

import fr.insa.chatsystem.gui.api.ConversationSummaryUI;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

public final class ConversationListView extends JPanel {

    private final DefaultListModel<ConversationSummaryUI> model = new DefaultListModel<>();
    private final JList<ConversationSummaryUI> list = new JList<>(model);

    private Consumer<String> onSelect = id -> {};
    private boolean programmaticSelection = false;

    public ConversationListView() {
        setLayout(new BorderLayout());

        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setCellRenderer(new ConversationCellRenderer());

        list.addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            if (programmaticSelection) return;

            ConversationSummaryUI selected = list.getSelectedValue();
            if (selected != null) onSelect.accept(selected.conversationId());
        });

        add(list, BorderLayout.CENTER);
    }

    public void setOnSelect(Consumer<String> onSelect) {
        this.onSelect = onSelect;
    }

    public void render(List<ConversationSummaryUI> conversations, String selectedId) {
        model.clear();
        for (var c : conversations) model.addElement(c);

        // keep selection stable
        if (selectedId != null) {
            for (int i = 0; i < model.size(); i++) {
                if (selectedId.equals(model.get(i).conversationId())) {
                    programmaticSelection = true;
                    list.setSelectedIndex(i);
                    list.ensureIndexIsVisible(i);
                    programmaticSelection = false;
                    break;
                }
            }
        } else {
            programmaticSelection = true;
            list.clearSelection();
            programmaticSelection = false;
        }
    }

    private static final class ConversationCellRenderer extends JPanel implements ListCellRenderer<ConversationSummaryUI> {

        private final JLabel title = new JLabel();
        private final JLabel preview = new JLabel();
        private final JLabel badge = new JLabel();

        ConversationCellRenderer() {
            setLayout(new BorderLayout(8, 0));

            var center = new JPanel();
            center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
            title.setFont(title.getFont().deriveFont(Font.BOLD));
            preview.setFont(preview.getFont().deriveFont(Font.PLAIN, 12f));
            preview.setForeground(Color.DARK_GRAY);

            center.setOpaque(false);
            center.add(title);
            center.add(preview);

            badge.setFont(badge.getFont().deriveFont(Font.BOLD, 12f));
            badge.setHorizontalAlignment(SwingConstants.CENTER);
            badge.setOpaque(true);

            add(center, BorderLayout.CENTER);
            add(badge, BorderLayout.EAST);

            setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        }

        @Override
        public Component getListCellRendererComponent(
                JList<? extends ConversationSummaryUI> list,
                ConversationSummaryUI value,
                int index,
                boolean isSelected,
                boolean cellHasFocus
        ) {
            title.setText(value.title());
            preview.setText(value.lastPreview());

            int unread = value.unreadCount();
            if (unread > 0) {
                badge.setVisible(true);
                badge.setText(String.valueOf(unread));
                badge.setBackground(new Color(0x1E90FF)); // temporaire, remplacé par Theme plus tard
                badge.setForeground(Color.WHITE);
                badge.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
            } else {
                badge.setVisible(false);
            }

            setOpaque(true);
            setBackground(isSelected ? new Color(0xDDEBFF) : Color.WHITE); // temporaire, remplacé par Theme
            return this;
        }
    }
}

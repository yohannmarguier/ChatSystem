package fr.insa.chatsystem.gui.view;

import fr.insa.chatsystem.gui.api.MessageUI;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.function.BiConsumer;

public final class MessageListView extends JPanel {

    private JScrollPane owningScroll;
    private List<MessageUI> lastMessages = List.of();
    private BiConsumer<String, String> onReact = (msgId, emojiOrNull) -> {};

    public MessageListView() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(true);
        setBackground(Color.WHITE); // temporaire

        // re-render when resized (keeps bubble width correct)
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent e) {
                if (!lastMessages.isEmpty()) render(lastMessages);
            }
        });
    }

    public void setOnReact(BiConsumer<String, String> onReact) {
        this.onReact = onReact;
    }

    public void setOwningScrollPane(JScrollPane scrollPane) {
        this.owningScroll = scrollPane;
    }

    public void render(List<MessageUI> messages) {
        this.lastMessages = messages;

        boolean stickToBottom = isScrolledToBottom();

        removeAll();

        int maxBubbleWidth = computeMaxBubbleWidth();

        for (var m : messages) {
            add(Box.createVerticalStrut(6));
            add(new MessageBubbleView(m, maxBubbleWidth, (msgId, emojiOrNull) -> onReact.accept(msgId, emojiOrNull)));
        }

        revalidate();
        repaint();

        if (stickToBottom) scrollToBottom();
    }

    private int computeMaxBubbleWidth() {
        int w = 700;
        if (owningScroll != null && owningScroll.getViewport() != null) {
            int vw = owningScroll.getViewport().getWidth();
            if (vw > 0) w = vw;
        }
        return Math.max(220, (int) (w * 0.65));
    }

    private boolean isScrolledToBottom() {
        if (owningScroll == null) return true;
        JScrollBar bar = owningScroll.getVerticalScrollBar();
        int value = bar.getValue();
        int extent = bar.getModel().getExtent();
        int max = bar.getMaximum();
        return value + extent >= max - 20;
    }

    private void scrollToBottom() {
        if (owningScroll == null) return;
        SwingUtilities.invokeLater(() -> {
            JScrollBar bar = owningScroll.getVerticalScrollBar();
            bar.setValue(bar.getMaximum());
        });
    }
}
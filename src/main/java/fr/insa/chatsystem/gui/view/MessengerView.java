package fr.insa.chatsystem.gui.view;

import javax.swing.*;
import javax.swing.border.MatteBorder;
import java.awt.*;

public final class MessengerView extends JPanel {

    private final ConversationListView conversationList = new ConversationListView();
    private final MessageListView messageList = new MessageListView();
    private final ComposerView composer = new ComposerView();

    public MessengerView() {
        setLayout(new BorderLayout());

        var left = new JScrollPane(conversationList);
        left.setPreferredSize(new Dimension(260, 0));

        // ✅ only a subtle right border (iMessage-like split)
        left.setBorder(new MatteBorder(0, 0, 0, 1, new Color(0xD0D0D0)));
        left.setViewportBorder(null);

        var messagesScroll = new JScrollPane(messageList);
        messageList.setOwningScrollPane(messagesScroll);

        // make the message scrollbar invisible (still scrollable)
        messagesScroll.setBorder(BorderFactory.createEmptyBorder());
        messagesScroll.setViewportBorder(BorderFactory.createEmptyBorder());
        messagesScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        messagesScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);

        // Optional: remove any LAF background/border artifacts
        messagesScroll.setOpaque(false);
        messagesScroll.getViewport().setOpaque(true); // keep white background from MessageListView

        // Make scrollbars take 0px if some LAF still tries to display them
        JScrollBar zero = new JScrollBar() {
            @Override public Dimension getPreferredSize() { return new Dimension(0, 0); }
        };
        zero.setOpaque(false);
        messagesScroll.setVerticalScrollBar(zero);
        messagesScroll.setHorizontalScrollBar(new JScrollBar() {
            @Override public Dimension getPreferredSize() { return new Dimension(0, 0); }
        });

        var right = new JPanel(new BorderLayout());
        right.add(messagesScroll, BorderLayout.CENTER);
        right.add(composer, BorderLayout.SOUTH);
        right.setBackground(Color.WHITE);

        add(left, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);
    }

    public ConversationListView conversationList() { return conversationList; }
    public MessageListView messageList() { return messageList; }
    public ComposerView composer() { return composer; }
}
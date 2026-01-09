package fr.insa.chatsystem.gui.view;

import javax.swing.*;
import java.awt.*;

public final class MessengerView extends JPanel {

    private final ConversationListView conversationList = new ConversationListView();
    private final MessageListView messageList = new MessageListView();
    private final ComposerView composer = new ComposerView();

    public MessengerView() {
        setLayout(new BorderLayout());

        var left = new JScrollPane(conversationList);
        left.setPreferredSize(new Dimension(260, 0));

        // ✅ remove default scrollpane borders
        left.setBorder(null);
        left.setViewportBorder(null);

        // ✅ add ONLY a thin right divider border (like iMessage)
        left.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(0xE0E0E0)));

        // White background (list)
        conversationList.setOpaque(true);
        conversationList.setBackground(Color.WHITE);
        left.getViewport().setOpaque(true);
        left.getViewport().setBackground(Color.WHITE);

        var messagesScroll = new JScrollPane(messageList);
        messageList.setOwningScrollPane(messagesScroll);

        // ✅ remove borders (messages)
        messagesScroll.setBorder(null);
        messagesScroll.setViewportBorder(null);
        messagesScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        // White background (messages)
        messageList.setOpaque(true);
        messageList.setBackground(Color.WHITE);
        messagesScroll.getViewport().setOpaque(true);
        messagesScroll.getViewport().setBackground(Color.WHITE);

        var right = new JPanel(new BorderLayout());
        right.setOpaque(true);
        right.setBackground(Color.WHITE);

        right.add(messagesScroll, BorderLayout.CENTER);
        right.add(composer, BorderLayout.SOUTH);

        add(left, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);
    }

    public ConversationListView conversationList() { return conversationList; }
    public MessageListView messageList() { return messageList; }
    public ComposerView composer() { return composer; }
}
package fr.insa.chatsystem.gui.view;

import javax.swing.*;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.util.Objects;

public final class MessengerView extends JPanel {

    private final ConversationListView conversationList = new ConversationListView();
    private final MessageListView messageList = new MessageListView();
    private final ComposerView composer = new ComposerView();

    // new: top bar button
    private final JButton menuBtn = new JButton("⋯");
    private Runnable onDisconnect = () -> {};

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

        // --- Top bar (right) ---
        JPanel topBar = buildTopBar();

        var right = new JPanel(new BorderLayout());
        right.add(topBar, BorderLayout.NORTH);
        right.add(messagesScroll, BorderLayout.CENTER);
        right.add(composer, BorderLayout.SOUTH);
        right.setBackground(Color.WHITE);

        add(left, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);
    }

    private JPanel buildTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(true);
        topBar.setBackground(Color.WHITE);

        // subtle bottom hairline (like iMessage)
        topBar.setBorder(new MatteBorder(0, 0, 1, 0, new Color(0xEEEEEE)));

        // Right-aligned menu button
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        right.setOpaque(false);

        styleTopButton(menuBtn);
        right.add(menuBtn);

        topBar.add(right, BorderLayout.EAST);

        // Popup menu
        JPopupMenu menu = new JPopupMenu();
        JMenuItem disconnect = new JMenuItem("Disconnect");
        disconnect.addActionListener(e -> onDisconnect.run());
        menu.add(disconnect);

        menuBtn.addActionListener(e -> menu.show(menuBtn, 0, menuBtn.getHeight()));

        return topBar;
    }

    private static void styleTopButton(JButton b) {
        b.setFocusable(false);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setMargin(new Insets(0, 8, 0, 8));
        b.setFont(b.getFont().deriveFont(Font.PLAIN, 18f));
        b.setForeground(new Color(0x3A3A3C));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        // Slightly bigger hitbox without visual border:
        b.setPreferredSize(new Dimension(44, 28));
    }

    // presenter will call this
    public void setOnDisconnect(Runnable r) {
        this.onDisconnect = Objects.requireNonNull(r, "onDisconnect");
    }

    public ConversationListView conversationList() { return conversationList; }
    public MessageListView messageList() { return messageList; }
    public ComposerView composer() { return composer; }
}
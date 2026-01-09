package fr.insa.chatsystem.gui.view;

import fr.insa.chatsystem.gui.api.ConversationSummaryUI;

import javax.swing.*;
import java.awt.*;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public final class ConversationRowView extends JPanel {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM");

    public ConversationRowView(ConversationSummaryUI c, boolean selected) {
        setLayout(new BorderLayout());
        setOpaque(true);

        // selection background (simple)
        setBackground(selected ? new Color(0xE9E9EB) : Color.WHITE);

        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        // Left: title + preview
        JLabel title = new JLabel(c.title());
        title.setFont(title.getFont().deriveFont(Font.BOLD, 14f));

        JLabel preview = new JLabel(ellipsis(c.lastPreview(), 42));
        preview.setFont(preview.getFont().deriveFont(Font.PLAIN, 12f));
        preview.setForeground(new Color(0x6E6E73));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(title);
        left.add(Box.createVerticalStrut(2));
        left.add(preview);

        // Right: time + unread badge
        JLabel time = new JLabel(formatWhen(c.lastTimestampOrNull()));
        time.setFont(time.getFont().deriveFont(Font.PLAIN, 12f));
        time.setForeground(new Color(0x6E6E73));

        JLabel badge = new JLabel(c.unreadCount() > 0 ? String.valueOf(c.unreadCount()) : "");
        badge.setVisible(c.unreadCount() > 0);
        badge.setOpaque(true);
        badge.setBackground(new Color(0xFF3B30)); // iMessage red-ish
        badge.setForeground(Color.WHITE);
        badge.setFont(badge.getFont().deriveFont(Font.BOLD, 11f));
        badge.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.add(time);
        right.add(Box.createVerticalStrut(6));
        right.add(badge);
        right.setAlignmentY(TOP_ALIGNMENT);

        add(left, BorderLayout.CENTER);
        add(right, BorderLayout.EAST);
    }

    private static String formatWhen(Instant ts) {
        if (ts == null) return "";
        var zone = ZoneId.systemDefault();
        var dt = ts.atZone(zone);
        var today = LocalDate.now(zone);
        if (dt.toLocalDate().equals(today)) {
            return TIME_FMT.format(dt);
        }
        return DATE_FMT.format(dt);
    }

    private static String ellipsis(String s, int max) {
        if (s == null) return "";
        if (s.length() <= max) return s;
        return s.substring(0, Math.max(0, max - 1)) + "…";
    }
}
package com.boi.client;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.*;

/** Reads chat lines like "Bought 1 Totem of Undying for $43.7K" and "Sold ... for $...". */
public class Auction {
    // group 1 = sold|bought|purchased, group 2 = item text, group 3 = amount
    // Edit here if the server wording differs.
    static final Pattern P = Pattern.compile(
        "(?i)^\\W*(?:you\\s+)?(sold|bought|purchased)\\s+(.+?)\\s+for\\s+\\$([\\d.,]+\\s?[kmbt]?)");

    public static boolean handle(State s, String line) {
        s.rollDay();
        Matcher m = P.matcher(line.trim());
        if (!m.find()) return false;
        double amt = parse(m.group(3));
        boolean sell = m.group(1).equalsIgnoreCase("sold");
        if (sell) { s.sales += amt; s.sold++; } else { s.spent += amt; s.bought++; }
        State.Tx t = new State.Tx();
        t.type = sell ? "SOLD" : "BOUGHT"; t.item = m.group(2); t.amount = amt;
        t.time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        s.txs.add(t);
        while (s.txs.size() > 100) s.txs.remove(0);
        s.save();
        return true;
    }

    public static double parse(String x) {
        x = x.trim().toLowerCase().replace(",", "");
        double mult = 1;
        if (!x.isEmpty()) switch (x.charAt(x.length() - 1)) {
            case 'k' -> mult = 1e3; case 'm' -> mult = 1e6; case 'b' -> mult = 1e9; case 't' -> mult = 1e12;
        }
        if (mult != 1) x = x.substring(0, x.length() - 1).trim();
        try { return Double.parseDouble(x) * mult; } catch (Exception e) { return 0; }
    }

    public static String fmt(double v) {
        double a = Math.abs(v);
        if (a >= 1e12) return String.format("%.2fT", a / 1e12);
        if (a >= 1e9) return String.format("%.2fB", a / 1e9);
        if (a >= 1e6) return String.format("%.2fM", a / 1e6);
        if (a >= 1e3) return String.format("%.1fK", a / 1e3);
        return String.format("%.0f", a);
    }
}

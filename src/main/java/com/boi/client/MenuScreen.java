package com.boi.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MenuScreen extends Screen {
    final State s;
    int tab = 0; // 0 = Modules, 1 = Profit of the Day
    public MenuScreen(State s) { super(Text.literal("Boi Client")); this.s = s; }

    @Override protected void init() {
        int cx = width / 2, top = height / 2 - 100;
        addDrawableChild(ButtonWidget.builder(Text.literal(tab == 0 ? "> Modules" : "Modules"), b -> { tab = 0; clearAndInit(); })
            .dimensions(cx - 105, top + 16, 103, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal(tab == 1 ? "> Profit of the Day" : "Profit of the Day"), b -> { tab = 1; clearAndInit(); })
            .dimensions(cx + 2, top + 16, 103, 20).build());
        if (tab != 0) return;
        for (int i = 0; i < State.MODULES.length; i++) {
            String m = State.MODULES[i];
            int col = i % 2, row = i / 2;
            addDrawableChild(ButtonWidget.builder(label(m), btn -> {
                s.enabled.put(m, !s.on(m)); s.save(); btn.setMessage(label(m));
            }).dimensions(cx - 105 + col * 107, top + 44 + row * 24, 103, 20).build());
        }
        int ty = top + 44 + 3 * 24 + 18;
        for (int i = 0; i < State.THEME_NAMES.length; i++) {
            int idx = i;
            addDrawableChild(ButtonWidget.builder(Text.literal(State.THEME_NAMES[i]), btn -> { s.theme = idx; s.save(); })
                .dimensions(cx - 105 + (i % 2) * 107, ty + (i / 2) * 24, 103, 20).build());
        }
    }

    Text label(String m) { return Text.literal(m + ": " + (s.on(m) ? "ON" : "OFF")); }

    @Override public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        int cx = width / 2, top = height / 2 - 100;
        ctx.drawCenteredTextWithShadow(textRenderer, "Boi Client", cx, top + 4, s.accent());
        if (tab == 0) {
            ctx.drawCenteredTextWithShadow(textRenderer, "Theme", cx, top + 44 + 3 * 24 + 5, 0xFFB0B8C0);
            return;
        }
        s.rollDay();
        double p = s.sales - s.spent;
        int y = top + 48;
        ctx.drawCenteredTextWithShadow(textRenderer, "Today (" + s.date + ")", cx, y, 0xFFB0B8C0); y += 14;
        ctx.drawCenteredTextWithShadow(textRenderer, (p < 0 ? "-" : "+") + "$" + Auction.fmt(p), cx, y, p < 0 ? 0xFFF0746C : 0xFF5FD68A); y += 16;
        ctx.drawCenteredTextWithShadow(textRenderer, "Sold " + s.sold + " for $" + Auction.fmt(s.sales), cx, y, 0xFFFFFFFF); y += 11;
        ctx.drawCenteredTextWithShadow(textRenderer, "Bought " + s.bought + " for $" + Auction.fmt(s.spent), cx, y, 0xFFFFFFFF); y += 18;
        ctx.drawCenteredTextWithShadow(textRenderer, "Previous days", cx, y, s.accent()); y += 12;
        List<Map.Entry<String, Double>> days = new ArrayList<>(s.daily.entrySet());
        if (days.isEmpty()) ctx.drawCenteredTextWithShadow(textRenderer, "No finished days yet", cx, y, 0xFFB0B8C0);
        for (int i = days.size() - 1; i >= 0 && i >= days.size() - 7; i--) {
            double v = days.get(i).getValue();
            ctx.drawCenteredTextWithShadow(textRenderer, days.get(i).getKey() + "   " + (v < 0 ? "-" : "+") + "$" + Auction.fmt(v), cx, y, v < 0 ? 0xFFF0746C : 0xFF5FD68A);
            y += 11;
        }
    }

    @Override public boolean shouldPause() { return false; }
}

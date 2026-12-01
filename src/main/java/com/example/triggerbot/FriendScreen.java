package com.example.triggerbot;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public final class FriendScreen extends Screen {
    private TextFieldWidget input;

    public FriendScreen() {
        super(Text.literal("Друзья"));
    }

    @Override
    protected void init() {
        int cx = width / 2;
        input = new TextFieldWidget(textRenderer, cx - 100, 30, 140, 20, Text.literal("Ник"));
        input.setMaxLength(16);
        addDrawableChild(input);
        setInitialFocus(input);

        addDrawableChild(ButtonWidget.builder(Text.literal("Добавить"), b -> {
            if (FriendConfig.add(input.getText())) {
                input.setText("");
                clearAndInit();
            }
        }).dimensions(cx + 45, 30, 55, 20).build());

        int y = 60;
        for (String name : FriendConfig.snapshot()) {
            if (y > height - 30) break;
            final String n = name;
            addDrawableChild(ButtonWidget.builder(Text.literal(n + "  [x]"), b -> {
                FriendConfig.remove(n);
                clearAndInit();
            }).dimensions(cx - 100, y, 200, 20).build());
            y += 24;
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 12, 0xFFFFFFFF);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}

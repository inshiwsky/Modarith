package com.moderant;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ConfigScreen extends Screen {
    public ConfigScreen() { super(Component.literal("Moderant")); }

    @Override
    protected void init() {
        Config c = Moderant.config;
        int x = width / 2 - 100, y = height / 2 - 40;
        addButton(x, y, "HUD: " + (c.enabled ? "On" : "Off"), () -> c.enabled = !c.enabled);
        addButton(x, y + 24, "Show: " + (c.percent ? "Percentage" : "Numbers"), () -> c.percent = !c.percent);
        addButton(x, y + 48, "Position: " + c.corner.name().replace('_', ' '),
                () -> c.corner = Config.Corner.values()[(c.corner.ordinal() + 1) % 4]);
        addButton(x, y + 80, "Done", this::onClose);
    }

    private void addButton(int x, int y, String label, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> {
            action.run();
            Moderant.config.save();
            if (minecraft.screen == this) rebuildWidgets();
        }).bounds(x, y, 200, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, height / 2 - 60, 0xFFFFFFFF);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}

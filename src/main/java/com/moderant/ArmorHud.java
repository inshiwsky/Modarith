package com.moderant;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class ArmorHud {
    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };
    private static final int RANGE = 48;

    public static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        Config c = Moderant.config;
        if (!c.enabled || mc.player == null || mc.level == null
                || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) return;

        Player target = findTarget(mc);
        if (target == null) return;

        String name = target.getName().getString();
        int width = Math.max(mc.font.width(name), 80);
        int height = 12 + SLOTS.length * 18;
        boolean right = c.corner == Config.Corner.TOP_RIGHT || c.corner == Config.Corner.BOTTOM_RIGHT;
        boolean bottom = c.corner == Config.Corner.BOTTOM_LEFT || c.corner == Config.Corner.BOTTOM_RIGHT;
        int x = right ? g.guiWidth() - width - 6 : 6;
        int y = bottom ? g.guiHeight() - height - 6 : 6;

        g.fill(x - 3, y - 3, x + width + 3, y + height + 1, 0x80000000);
        g.drawString(mc.font, name, x, y, 0xFFFFFFFF);
        y += 12;

        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = target.getItemBySlot(slot);
            String text = "-";
            int color = 0xFFAAAAAA;
            if (!stack.isEmpty()) {
                g.renderItem(stack, x, y);
                if (stack.isDamageableItem()) {
                    int max = stack.getMaxDamage();
                    int left = max - stack.getDamageValue();
                    int pct = (int) Math.ceil(left * 100.0 / max);
                    text = c.percent ? pct + "%" : left + "/" + max;
                    color = pct > 50 ? 0xFF55FF55 : pct > 25 ? 0xFFFFFF55 : 0xFFFF5555;
                }
            }
            g.drawString(mc.font, text, x + 22, y + 4, color);
            y += 18;
        }
    }

    // The player closest to your crosshair, otherwise the nearest one you can see.
    private static Player findTarget(Minecraft mc) {
        Vec3 eye = mc.player.getEyePosition();
        Vec3 look = mc.player.getViewVector(1.0f);
        Player aimed = null, nearest = null;
        double bestAim = 0.97, bestDist = RANGE * RANGE;
        for (Player p : mc.level.players()) {
            if (p == mc.player || p.isSpectator() || p.isInvisible() || !p.isAlive()) continue;
            double dist = mc.player.distanceToSqr(p);
            if (dist > RANGE * RANGE || !mc.player.hasLineOfSight(p)) continue;
            double aim = look.dot(p.getBoundingBox().getCenter().subtract(eye).normalize());
            if (aim > bestAim) { bestAim = aim; aimed = p; }
            if (dist < bestDist) { bestDist = dist; nearest = p; }
        }
        return aimed != null ? aimed : nearest;
    }
}

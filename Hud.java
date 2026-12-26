package pl.plut.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.EntityHitResult;

public class Hud {
    public static void render(DrawContext ctx, RenderTickCounter counter) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity p = client.player;
        if (p == null || client.options.hudHidden) return;
        Config c = PlutVisuals.config;
        int w = client.getWindow().getScaledWidth();
        int h = client.getWindow().getScaledHeight();

        if (c.info) {
            int ping = 0;
            if (client.getNetworkHandler() != null) {
                PlayerListEntry e = client.getNetworkHandler().getPlayerListEntry(p.getUuid());
                if (e != null) ping = e.getLatency();
            }
            line(ctx, client, "Plut-visuals", 4, c.argb());
            line(ctx, client, "FPS: " + client.getCurrentFps() + "  Ping: " + ping + " ms", 16, 0xFFFFFFFF);
            line(ctx, client, String.format("XYZ: %.0f %.0f %.0f", p.getX(), p.getY(), p.getZ()), 28, 0xFFFFFFFF);
        }

        if (c.armor) {
            int y = h / 2 - 36;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack s = p.getEquippedStack(slot);
                if (!s.isEmpty()) {
                    ctx.drawItem(s, 4, y);
                    if (s.isDamageable()) {
                        ctx.drawTextWithShadow(client.textRenderer, String.valueOf(s.getMaxDamage() - s.getDamage()), 24, y + 4, 0xFFFFFFFF);
                    }
                }
                y += 18;
            }
        }

        if (c.targetHud && client.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity t) {
            int x = w / 2 + 14, y = h / 2 + 10;
            ctx.fill(x, y, x + 120, y + 32, 0x90000000);
            ctx.fill(x, y, x + 2, y + 32, c.argb());
            ctx.drawTextWithShadow(client.textRenderer, t.getName(), x + 8, y + 5, 0xFFFFFFFF);
            float ratio = Math.min(1f, t.getHealth() / Math.max(1f, t.getMaxHealth()));
            ctx.fill(x + 8, y + 19, x + 112, y + 25, 0xFF333333);
            ctx.fill(x + 8, y + 19, x + 8 + (int) (104 * ratio), y + 25, c.argb());
        }

        if (c.ringCrosshair && client.options.getPerspective().isFirstPerson() && client.currentScreen == null) {
            for (int i = 0; i < 40; i++) {
                double a = Math.PI * 2 * i / 40;
                int x = w / 2 + (int) Math.round(Math.cos(a) * 9);
                int y = h / 2 + (int) Math.round(Math.sin(a) * 9);
                ctx.fill(x, y, x + 1, y + 1, c.argb());
            }
        }
    }

    private static void line(DrawContext ctx, MinecraftClient client, String text, int y, int color) {
        ctx.drawTextWithShadow(client.textRenderer, text, 4, y, color);
    }
}

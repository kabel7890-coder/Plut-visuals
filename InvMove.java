package pl.plut.visuals;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

/** Ruch przy otwartym ekwipunku. Działa tylko w zwykłym ekwipunku gracza. */
public class InvMove {
    public static void tick(MinecraftClient client) {
        if (!PlutVisuals.config.invMove || client.player == null) return;
        if (!(client.currentScreen instanceof InventoryScreen)) return;
        GameOptions o = client.options;
        for (KeyBinding key : new KeyBinding[]{o.forwardKey, o.backKey, o.leftKey, o.rightKey, o.jumpKey, o.sprintKey}) {
            InputUtil.Key bound = KeyBindingHelper.getBoundKeyOf(key);
            if (bound.getCategory() == InputUtil.Type.KEYSYM && bound.getCode() != InputUtil.UNKNOWN_KEY.getCode()) {
                key.setPressed(InputUtil.isKeyPressed(client.getWindow(), bound.getCode()));
            }
        }
    }
}

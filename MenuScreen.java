package pl.plut.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class MenuScreen extends Screen {
    private static int tab = 0;
    private static final String[] TABS = {"Obraz", "View model", "Kosmetyki", "HUD / inne"};
    private int row;

    public MenuScreen() { super(Text.literal("Plut-visuals")); }

    @Override
    protected void init() {
        Config c = PlutVisuals.config;
        for (int i = 0; i < TABS.length; i++) {
            final int n = i;
            add(width / 2 - 164 + i * 82, 28, 80, (tab == i ? "> " : "") + TABS[i], () -> tab = n);
        }
        row = 56;
        if (tab == 0) {
            toggle("Color saturation", () -> c.saturationOn, v -> c.saturationOn = v);
            stepper("Nasycenie: " + c.saturation * 10 + "%", () -> c.saturation = Math.max(0, c.saturation - 1), () -> c.saturation = Math.min(20, c.saturation + 1));
            stepper("Kolor: " + Config.COLOR_NAMES[Math.floorMod(c.color, Config.COLORS.length)], () -> c.color--, () -> c.color++);
        } else if (tab == 1) {
            toggle("View model", () -> c.viewModelOn, v -> c.viewModelOn = v);
            stepper(fmt("X", c.vmX), () -> c.vmX -= 0.05f, () -> c.vmX += 0.05f);
            stepper(fmt("Y", c.vmY), () -> c.vmY -= 0.05f, () -> c.vmY += 0.05f);
            stepper(fmt("Z", c.vmZ), () -> c.vmZ -= 0.05f, () -> c.vmZ += 0.05f);
            stepper(fmt("Rozmiar", c.vmScale), () -> c.vmScale = Math.max(0.1f, c.vmScale - 0.05f), () -> c.vmScale += 0.05f);
            stepper(fmt("Obrót X", c.vmRotX), () -> c.vmRotX -= 5, () -> c.vmRotX += 5);
            stepper(fmt("Obrót Y", c.vmRotY), () -> c.vmRotY -= 5, () -> c.vmRotY += 5);
        } else if (tab == 2) {
            toggle("China hat", () -> c.chinaHat, v -> c.chinaHat = v);
            toggle("Aureola", () -> c.halo, v -> c.halo = v);
            toggle("Skrzydła", () -> c.wings, v -> c.wings = v);
            toggle("Trail", () -> c.trail, v -> c.trail = v);
            toggle("Jump circles", () -> c.jumpCircles, v -> c.jumpCircles = v);
            toggle("Hit particles", () -> c.hitParticles, v -> c.hitParticles = v);
            toggle("Hit sound", () -> c.hitSound, v -> c.hitSound = v);
        } else {
            toggle("Info (FPS, ping, XYZ)", () -> c.info, v -> c.info = v);
            toggle("Armor HUD", () -> c.armor, v -> c.armor = v);
            toggle("Target HUD", () -> c.targetHud, v -> c.targetHud = v);
            toggle("Ring crosshair", () -> c.ringCrosshair, v -> c.ringCrosshair = v);
            toggle("InvMove", () -> c.invMove, v -> c.invMove = v);
        }
    }

    private static String fmt(String name, float v) { return name + ": " + String.format("%.2f", v); }

    private void add(int x, int y, int w, String label, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
            action.run();
            clearAndInit();
        }).dimensions(x, y, w, 20).build());
    }

    private void toggle(String name, Supplier<Boolean> get, Consumer<Boolean> set) {
        add(width / 2 - 100, row, 200, name + ": " + (get.get() ? "WŁ" : "WYŁ"), () -> set.accept(!get.get()));
        row += 22;
    }

    private void stepper(String label, Runnable minus, Runnable plus) {
        add(width / 2 - 100, row, 20, "-", minus);
        add(width / 2 - 78, row, 156, label, () -> {});
        add(width / 2 + 80, row, 20, "+", plus);
        row += 22;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 12, PlutVisuals.config.argb());
    }

    @Override
    public void removed() { PlutVisuals.config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}

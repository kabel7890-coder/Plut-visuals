package pl.plut.visuals;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public boolean saturationOn = true;
    public int saturation = 13; // 0..20 -> 0%..200%

    public boolean viewModelOn = true;
    public float vmX = 0, vmY = 0, vmZ = 0, vmScale = 1, vmRotX = 0, vmRotY = 0;

    public boolean invMove = false;

    public boolean chinaHat, halo, wings, trail;
    public boolean jumpCircles = true, hitParticles = true, hitSound = false;

    public boolean info = true, armor = true, targetHud = true, ringCrosshair = false;
    public int color = 0;

    public static final int[] COLORS = {0xA855F7, 0x3B82F6, 0x22C55E, 0xEF4444, 0xF59E0B, 0xEC4899, 0xFFFFFF};
    public static final String[] COLOR_NAMES = {"Fioletowy", "Niebieski", "Zielony", "Czerwony", "Pomarańczowy", "Różowy", "Biały"};

    public int rgb() { return COLORS[Math.floorMod(color, COLORS.length)]; }
    public int argb() { return 0xFF000000 | rgb(); }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path path() { return FabricLoader.getInstance().getConfigDir().resolve("plutvisuals.json"); }

    public static Config load() {
        try {
            if (Files.exists(path())) {
                Config c = GSON.fromJson(Files.readString(path()), Config.class);
                if (c != null) return c;
            }
        } catch (Exception e) {
            System.err.println("[Plut-visuals] config: " + e);
        }
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(path(), GSON.toJson(this));
        } catch (Exception e) {
            System.err.println("[Plut-visuals] config: " + e);
        }
    }
}

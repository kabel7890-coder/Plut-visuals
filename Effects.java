package pl.plut.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;

/** Kosmetyki i efekty oparte na cząsteczkach (widoczne tylko u ciebie). */
public class Effects {
    private static boolean wasOnGround = true;
    private static int age;

    public static void tick(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null || client.world == null || client.isPaused()) return;
        Config c = PlutVisuals.config;
        age++;

        boolean jumped = wasOnGround && !p.isOnGround() && p.getVelocity().y > 0;
        wasOnGround = p.isOnGround();
        if (c.jumpCircles && jumped) {
            for (int i = 0; i < 32; i++) {
                double a = Math.PI * 2 * i / 32;
                dust(client, p.getX() + Math.cos(a) * 0.8, p.getY() + 0.05, p.getZ() + Math.sin(a) * 0.8, 0.8f);
            }
        }

        // kosmetyki tylko w widoku z trzeciej osoby, żeby nie zasłaniały ekranu
        if (client.options.getPerspective().isFirstPerson() || age % 3 != 0) return;
        double x = p.getX(), y = p.getY(), z = p.getZ(), h = p.getHeight();
        double yaw = Math.toRadians(p.getBodyYaw());

        if (c.halo) {
            for (int i = 0; i < 14; i++) {
                double a = Math.PI * 2 * i / 14;
                dust(client, x + Math.cos(a) * 0.32, y + h + 0.35, z + Math.sin(a) * 0.32, 0.45f);
            }
        }
        if (c.chinaHat) {
            for (int ring = 1; ring <= 4; ring++) {
                double r = ring * 0.14;
                for (int i = 0; i < ring * 6; i++) {
                    double a = Math.PI * 2 * i / (ring * 6);
                    dust(client, x + Math.cos(a) * r, y + h + 0.3 - ring * 0.07, z + Math.sin(a) * r, 0.35f);
                }
            }
        }
        if (c.wings) {
            double fx = -Math.sin(yaw), fz = Math.cos(yaw);   // przód
            double sx = Math.cos(yaw), sz = Math.sin(yaw);    // bok
            for (int side = -1; side <= 1; side += 2) {
                for (int i = 1; i <= 8; i++) {
                    double out = i * 0.11 * side;
                    double top = 1.25 + Math.sin(i / 8.0 * Math.PI) * 0.45;
                    double bottom = 1.1 - i * 0.05;
                    for (double wy : new double[]{top, bottom}) {
                        dust(client, x - fx * 0.3 + sx * out, y + wy, z - fz * 0.3 + sz * out, 0.45f);
                    }
                }
            }
        }
        if (c.trail && p.getVelocity().horizontalLengthSquared() > 0.001) {
            dust(client, x, y + 0.15, z, 1.0f);
        }
    }

    public static void onHit(Entity target) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) return;
        Config c = PlutVisuals.config;
        if (c.hitParticles) {
            for (int i = 0; i < 20; i++) {
                double x = target.getX() + (Math.random() - 0.5) * 0.8;
                double y = target.getY() + Math.random() * target.getHeight();
                double z = target.getZ() + (Math.random() - 0.5) * 0.8;
                dust(client, x, y, z, 0.9f);
                if (i % 4 == 0) client.world.addParticleClient(ParticleTypes.CRIT, x, y, z, 0, 0.2, 0);
            }
        }
        if (c.hitSound) client.player.playSound(SoundEvents.ENTITY_ARROW_HIT_PLAYER, 0.5f, 1.2f);
    }

    private static void dust(MinecraftClient client, double x, double y, double z, float size) {
        client.world.addParticleClient(new DustParticleEffect(PlutVisuals.config.rgb(), size), x, y, z, 0, 0, 0);
    }
}

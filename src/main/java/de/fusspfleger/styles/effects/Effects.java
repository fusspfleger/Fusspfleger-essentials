package de.fusspfleger.styles.effects;

import de.fusspfleger.styles.config.Config;
import de.fusspfleger.styles.config.Config.EffectCfg;
import de.fusspfleger.styles.config.Config.EffectType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class Effects {

    private static final List<Active> ACTIVE = new ArrayList<>();
    private static Entity lastTarget;
    private static long lastTargetTime;

    private Effects() {
    }

    // ---- triggers --------------------------------------------------

    public static void onAttack(Player player, Entity target) {
        Minecraft mc = Minecraft.getInstance();
        if (player != mc.player || mc.level == null) {
            return;
        }
        lastTarget = target;
        lastTargetTime = mc.level.getGameTime();
        if (player.getMainHandItem().is(Items.MACE) && player.fallDistance > 1.5) {
            EffectCfg c = Config.get().mace;
            if (c.enabled) {
                spawn(c, target.getX(), target.getY(), target.getZ());
            }
        }
    }

    public static void onDeath(LivingEntity entity) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || entity != lastTarget) {
            return;
        }
        if (mc.level.getGameTime() - lastTargetTime > 100) {
            return;
        }
        lastTarget = null;
        EffectCfg c = Config.get().kill;
        if (!c.enabled) {
            return;
        }
        if (entity instanceof Player ? !c.players : !c.mobs) {
            return;
        }
        spawn(c, entity.getX(), entity.getY(), entity.getZ());
    }

    public static void onTotemPop(LivingEntity entity) {
        EffectCfg c = Config.get().totem;
        if (!c.enabled || Minecraft.getInstance().level == null) {
            return;
        }
        spawn(c, entity.getX(), entity.getY(), entity.getZ());
    }

    private static void spawn(EffectCfg c, double x, double y, double z) {
        ACTIVE.add(new Active(c.type, c.size / 100.0, c.density / 100.0, c.speed / 100.0, c.rgb(), x, y, z));
    }

    // ---- ticking ---------------------------------------------------

    public static void tick(Minecraft mc) {
        if (mc.level == null) {
            ACTIVE.clear();
            return;
        }
        Iterator<Active> it = ACTIVE.iterator();
        while (it.hasNext()) {
            if (!it.next().step(mc.level)) {
                it.remove();
            }
        }
    }

    private static final class Active {
        final EffectType type;
        final double size;
        final double density;
        final double speed;
        final int rgb;
        final double x;
        final double y;
        final double z;
        int age = 0;

        Active(EffectType type, double size, double density, double speed, int rgb, double x, double y, double z) {
            this.type = type;
            this.size = size;
            this.density = density;
            this.speed = speed;
            this.rgb = rgb;
            this.x = x;
            this.y = y;
            this.z = z;
        }

        boolean step(ClientLevel level) {
            DustParticleOptions opt = new DustParticleOptions(rgb & 0xFFFFFF, 1.0F);
            switch (type) {
                case SHOCKWAVE -> {
                    double r = 0.4 + age * 0.35 * speed;
                    double maxR = 3.5 * size;
                    if (r > maxR) {
                        return false;
                    }
                    int n = (int) Math.max(8, (8 + 40 * density) * (0.5 + r / 3.0));
                    ring(level, opt, x, y + 0.1, z, r, n, 0);
                }
                case BURST -> {
                    if (age > 0) {
                        return false;
                    }
                    ThreadLocalRandom rnd = ThreadLocalRandom.current();
                    int n = (int) (15 + 120 * density);
                    double v = 0.12 * speed * size;
                    for (int i = 0; i < n; i++) {
                        double theta = rnd.nextDouble() * Math.PI * 2;
                        double u = rnd.nextDouble() * 2 - 1;
                        double s = Math.sqrt(1 - u * u);
                        level.addParticle(opt, x, y + 1.0, z,
                                s * Math.cos(theta) * v, u * v, s * Math.sin(theta) * v);
                    }
                }
                case PILLAR -> {
                    double h = age * 0.12 * speed;
                    if (h > 3 * size) {
                        return false;
                    }
                    ring(level, opt, x, y + h, z, 0.9 * size, (int) (8 + 30 * density), age * 0.3);
                }
                case SPIRAL -> {
                    int sub = 1 + (int) (density * 3);
                    for (int s = 0; s < sub; s++) {
                        double t = (age + s / (double) sub) * speed;
                        if (t > 40) {
                            return false;
                        }
                        for (int k = 0; k < 2; k++) {
                            double a = t * 0.5 + k * Math.PI;
                            double r = 0.9 * size;
                            level.addParticle(opt, x + Math.cos(a) * r, y + t * 0.08, z + Math.sin(a) * r, 0, 0, 0);
                        }
                    }
                }
            }
            age++;
            return true;
        }

        private static void ring(ClientLevel level, DustParticleOptions opt,
                                 double cx, double cy, double cz, double r, int n, double phase) {
            for (int i = 0; i < n; i++) {
                double a = phase + Math.PI * 2 * i / n;
                level.addParticle(opt, cx + Math.cos(a) * r, cy, cz + Math.sin(a) * r, 0, 0, 0);
            }
        }
    }
}

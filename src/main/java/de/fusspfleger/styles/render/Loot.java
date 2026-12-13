package de.fusspfleger.styles.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.fusspfleger.styles.config.Config;
import de.fusspfleger.styles.config.Config.LootStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

public final class Loot {

    private Loot() {
    }

    /** Returns the active non-vanilla style for this item or null when vanilla rendering applies. */
    public static LootStyle style(String id) {
        Config c = Config.get();
        if (!c.droppedLootOn || id == null) {
            return null;
        }
        LootStyle s = c.itemLootStyles.getOrDefault(id, c.defaultLootStyle);
        return s == LootStyle.ITEMS_3D ? null : s;
    }

    public static float scale(String id) {
        Config c = Config.get();
        if (!c.droppedScaleOn || id == null) {
            return 1f;
        }
        Integer v = c.droppedScales.get(id);
        return v == null ? 1f : v / 100f;
    }

    public static boolean noSpin(LootStyle s) {
        return s != null;
    }

    private static float cameraYaw() {
        Minecraft mc = Minecraft.getInstance();
        Entity e = mc.getCameraEntity();
        if (e == null) {
            return 0f;
        }
        float pt = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        return e.getViewYRot(pt);
    }

    public static void apply(PoseStack pose, LootStyle s) {
        switch (s) {
            case ITEMS_2D -> pose.scale(1f, 1f, 0.03f);
            case FACING_3D -> pose.mulPose(Axis.YP.rotationDegrees(180f - cameraYaw()));
            case FACING_2D -> {
                pose.mulPose(Axis.YP.rotationDegrees(180f - cameraYaw()));
                pose.scale(1f, 1f, 0.03f);
            }
            case FLAT -> {
                pose.translate(0f, 0.05f, 0f);
                pose.mulPose(Axis.XP.rotationDegrees(-90f));
                pose.translate(0f, -0.4f, 0f);
                pose.scale(1f, 1f, 0.05f);
            }
            default -> {
            }
        }
    }
}

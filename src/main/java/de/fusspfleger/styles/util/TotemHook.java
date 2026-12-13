package de.fusspfleger.styles.util;

import de.fusspfleger.styles.config.Config;
import de.fusspfleger.styles.duck.ScreenEffectAccess;

public final class TotemHook {

    /** Set by the ScreenEffectRenderer mixin once the game is running. */
    public static Object instance;

    private TotemHook() {
    }

    public static float scale() {
        Config c = Config.get();
        return c.totemPopOn ? c.totemPopSize / 100f : 1f;
    }

    public static boolean replay() {
        if (instance instanceof ScreenEffectAccess access) {
            access.fusspfleger$replay();
            return true;
        }
        return false;
    }
}

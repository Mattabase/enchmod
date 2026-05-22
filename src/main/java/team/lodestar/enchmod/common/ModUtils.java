package team.lodestar.enchmod.common;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

public class ModUtils {

    public static int getTotalExperience(Player player) {
        int n = player.experienceLevel - 1;
        int levelAsXp;

        if (n < 15)
            levelAsXp = (n + 1) * (n + 7);
        else if (n < 30)
            levelAsXp = 315 + (5 * n * n - 71 * n + 14) / 2;
        else
            levelAsXp = 1395 + ((9 * n * n - 307 * n + 1334) / 2);

        return levelAsXp + Mth.floor(player.experienceProgress * (float)player.getXpNeededForNextLevel());
    }

    public static int ditherFloatToInt(float value, long step) {
        int base = (int) Math.floor(value);
        float frac = value - base;
        double phase = (step * frac) % 1.0;
        return (phase < frac) ? base + 1 : base;
    }
}

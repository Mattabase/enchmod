package team.lodestar.enchmod.common;

import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Unit;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;

import java.util.Optional;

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


    //TODO: this is awesome move it to lodestone
    public static <O> Codec<Optional<O>> optionalCodec(Codec<O> codec) {
        return Codec.either(
            codec,
            Codec.unit(Unit.INSTANCE)
        ).xmap(
            e -> e.map(Optional::of, u -> Optional.empty()),
            o -> o.map(Either::<O, Unit>left).orElse(Either.right(Unit.INSTANCE))
        );
    }

    public static int ditherFloatToInt(float value, long step) {
        int base = (int) Math.floor(value);
        float frac = value - base;
        double phase = (step * frac) % 1.0;
        return (phase < frac) ? base + 1 : base;
    }

    //TODO: move to lodestone
    public static String intToRoman(int num) {
        String[] sym = {"I", "IV", "V", "IX", "X", "XL", "L", "XC", "C", "CD", "D", "CM", "M"};
        int[] val = {1, 4, 5, 9, 10, 40, 50, 90, 100, 400, 500, 900, 1000};
        StringBuilder res = new StringBuilder();
        int idx = val.length - 1;
        while(num > 0 && idx >= 0){
            if(num < val[idx]) idx -= 1;
            else{
                num -= val[idx];
                res.append(sym[idx]);
            }
        }
        return res.toString();
    }
}

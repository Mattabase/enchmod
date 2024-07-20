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

    public static <O> Codec<Optional<O>> optionalCodec(Codec<O> codec) {
        return Codec.either(
            codec,
            Codec.unit(Unit.INSTANCE)
        ).xmap(
            e -> e.map(Optional::of, u -> Optional.empty()),
            o -> o.map(Either::<O, Unit>left).orElse(Either.right(Unit.INSTANCE))
        );
    }

    public static Optional<BlockPos> locateNearbyEnchantingTable(LevelAccessor level, BlockPos pos, int radius) {
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    BlockPos checked = pos.offset(x, y, z);
                    if (level.getBlockState(checked).is(Blocks.ENCHANTING_TABLE))
                        return Optional.of(checked);
                }
            }
        }

        return Optional.empty();
    }
}

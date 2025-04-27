package team.lodestar.enchmod.common.enchanting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;
import team.lodestar.enchmod.common.ModUtils;
import team.lodestar.enchmod.core.listeners.EnchantmentBrickDataReloadListener;
import team.lodestar.lodestone.helpers.block.BlockEntityHelper;
import team.lodestar.lodestone.helpers.block.BlockStateHelper;

import java.util.Optional;

public record EnchantmentTableInfo(int bookshelfCount) {

    public static Codec<EnchantmentTableInfo> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.INT.fieldOf("bookshelfCount").forGetter(EnchantmentTableInfo::bookshelfCount)
            ).apply(obj, EnchantmentTableInfo::new));

    public static final StreamCodec<ByteBuf, EnchantmentTableInfo> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    public static final EnchantmentTableInfo DEFAULT = new EnchantmentTableInfo(0);
    public static final int CHECKED_RADIUS = 2;

    public static EnchantmentTableInfo getNearbyInfo(LevelAccessor level, BlockPos pos) {
        int bookshelfCount = 0;

        for (int x = -CHECKED_RADIUS; x <= CHECKED_RADIUS; x++) {
            for (int y = -CHECKED_RADIUS; y <= CHECKED_RADIUS; y++) {
                for (int z = -CHECKED_RADIUS; z <= CHECKED_RADIUS; z++) {
                    BlockState block = level.getBlockState(pos.offset(x, y, z));
                    bookshelfCount += (int) block.getEnchantPowerBonus(level, pos);
                }
            }
        }

        return new EnchantmentTableInfo(bookshelfCount);
    }
    public static Optional<EnchantingTableBlockEntity> locateNearbyEnchantingTable(Level level, BlockPos pos, int radius) {
        return BlockEntityHelper.getBlockEntitiesStream(EnchantingTableBlockEntity.class, level, pos, radius).findFirst();
    }
}

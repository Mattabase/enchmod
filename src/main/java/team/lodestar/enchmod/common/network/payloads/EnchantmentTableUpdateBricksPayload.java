package team.lodestar.enchmod.common.network.payloads;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import team.lodestar.enchmod.client.screen.enchanting.NewEnchantingTableScreen;
import team.lodestar.enchmod.common.menu.NewEnchantingTableMenu;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.enchmod.mixin_extras.EnchantingTableAccessor;
import team.lodestar.lodestone.systems.network.OneSidedPayloadData;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EnchantmentTableUpdateBricksPayload extends OneSidedPayloadData {

    private final BlockPos pos;
    private final List<Optional<EnchantmentBrick>> bricks;
    private final int scribbleSeed;

    public EnchantmentTableUpdateBricksPayload(BlockPos pos, List<Optional<EnchantmentBrick>> bricks, int scribbleSeed) {
        this.pos = pos;
        this.bricks = bricks;
        this.scribbleSeed = scribbleSeed;
    }

    public EnchantmentTableUpdateBricksPayload(FriendlyByteBuf buf) {
        this.pos = BlockPos.STREAM_CODEC.decode(buf);
        this.bricks = EnchantmentBrick.LIST_STREAM_LOOKUP_CODEC.decode(buf);
        this.scribbleSeed = buf.readInt();
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void handle(IPayloadContext iPayloadContext) {
        Level level = iPayloadContext.player().level();
        if (level.getBlockEntity(pos) instanceof EnchantingTableAccessor accessor) {
            accessor.enchmod$setScribbleSeed(scribbleSeed);
            accessor.enchmod$setBricks(bricks);
        }
        if (Minecraft.getInstance().screen instanceof NewEnchantingTableScreen screen) {
            if (screen.getEnchantingTablePos().equals(pos)) {
                if (screen.getMenu() instanceof NewEnchantingTableMenu menu) {
                    menu.setBricks(new ArrayList<>(bricks), false);
                }
                screen.createNewBookWidgets(bricks);
            }
        }
    }

    @Override
    public void serialize(RegistryFriendlyByteBuf buf) {
        BlockPos.STREAM_CODEC.encode(buf, pos);
        EnchantmentBrick.LIST_STREAM_LOOKUP_CODEC.encode(buf, bricks);
        buf.writeInt(scribbleSeed);
    }
}
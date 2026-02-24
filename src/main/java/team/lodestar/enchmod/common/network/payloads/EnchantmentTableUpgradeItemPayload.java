package team.lodestar.enchmod.common.network.payloads;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import team.lodestar.enchmod.client.screen.enchanting.NewEnchantingTableScreen;
import team.lodestar.lodestone.systems.network.OneSidedPayloadData;

public class EnchantmentTableUpgradeItemPayload extends OneSidedPayloadData {

    private final BlockPos pos;

    public EnchantmentTableUpgradeItemPayload(BlockPos pos) {
        this.pos = pos;
    }

    public EnchantmentTableUpgradeItemPayload(FriendlyByteBuf buf) {
        this.pos = BlockPos.STREAM_CODEC.decode(buf);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void handle(IPayloadContext iPayloadContext) {
        if (Minecraft.getInstance().screen instanceof NewEnchantingTableScreen screen) {
            if (screen.getEnchantingTablePos().equals(pos)) {
                screen.onItemUpgrade();
            }
        }
    }

    @Override
    public void serialize(RegistryFriendlyByteBuf buf) {
        BlockPos.STREAM_CODEC.encode(buf, pos);
    }
}
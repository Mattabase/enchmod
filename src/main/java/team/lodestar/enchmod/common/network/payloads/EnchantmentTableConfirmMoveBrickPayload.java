package team.lodestar.enchmod.common.network.payloads;

import net.minecraft.client.*;
import net.minecraft.core.*;
import net.minecraft.network.*;
import net.minecraft.world.level.*;
import net.neoforged.api.distmarker.*;
import net.neoforged.neoforge.network.handling.*;
import team.lodestar.enchmod.client.screen.enchanting.*;
import team.lodestar.enchmod.common.enchanting.*;
import team.lodestar.enchmod.mixin_extras.*;
import team.lodestar.lodestone.systems.network.*;

import java.util.*;

public class EnchantmentTableConfirmMoveBrickPayload extends OneSidedPayloadData {

    //TODO: this packet probably needs some functionality like oh, some failure state reaction that reloads the inventory or smth.
    // As of right now, all it does is it deselects the brick from the cursor.

    private final BlockPos pos;

    public EnchantmentTableConfirmMoveBrickPayload(BlockPos pos) {
        this.pos = pos;
    }

    public EnchantmentTableConfirmMoveBrickPayload(FriendlyByteBuf buf) {
        this.pos = BlockPos.STREAM_CODEC.decode(buf);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void handle(IPayloadContext iPayloadContext) {
        if (Minecraft.getInstance().screen instanceof NewEnchantingTableScreen screen) {
            if (screen.getEnchantingTablePos().equals(pos)) {
                screen.confirmMove();
            }
        }
    }

    @Override
    public void serialize(RegistryFriendlyByteBuf buf) {
        BlockPos.STREAM_CODEC.encode(buf, pos);
    }
}
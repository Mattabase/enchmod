package team.lodestar.enchmod.common.network.payloads.serverbound;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import team.lodestar.enchmod.common.data.attachment.BubbleItemData;
import team.lodestar.enchmod.core.handlers.enchantment.EnchantmentComponentHandler;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.lodestone.systems.network.OneSidedPayloadData;

import java.util.UUID;

public class AttackWhileUsingItemPayload extends OneSidedPayloadData {
    private final UUID uuid;

    public AttackWhileUsingItemPayload(Player player) {
        this(player.getUUID());
    }

    public AttackWhileUsingItemPayload(UUID uuid) {
        this.uuid = uuid;
    }

    public AttackWhileUsingItemPayload(FriendlyByteBuf buf) {
        this.uuid = buf.readUUID();
    }

    public void handle(IPayloadContext context) {
        Player player = context.player();
        if (player.level() instanceof ServerLevel level) {
            EnchantmentComponentHandler.onShieldAttack(level, player);
        }
    }

    @Override
    public void serialize(RegistryFriendlyByteBuf buf) {
        buf.writeUUID(uuid);
    }
}
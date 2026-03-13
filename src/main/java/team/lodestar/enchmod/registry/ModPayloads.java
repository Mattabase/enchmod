package team.lodestar.enchmod.registry;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.network.payloads.*;
import team.lodestar.enchmod.common.network.payloads.crit.CounterCritParticleDataPayload;
import team.lodestar.enchmod.common.network.payloads.crit.FrenzyCritParticleDataPayload;
import team.lodestar.enchmod.common.network.payloads.serverbound.AttackWhileUsingItemPayload;
import team.lodestar.enchmod.common.network.payloads.serverbound.EnchantmentTableMoveBrickPayload;
import team.lodestar.lodestone.registry.common.LodestoneNetworkPayloads;

@EventBusSubscriber(modid = EnchMod.MODID)
public class ModPayloads {

    public static LodestoneNetworkPayloads.LodestonePayloadRegistryHelper ENCHMOD_CHANNEL = new LodestoneNetworkPayloads.LodestonePayloadRegistryHelper(EnchMod.MODID);

    @SubscribeEvent
    public static void registerNetworkStuff(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");

        ENCHMOD_CHANNEL.playToServer(registrar, "shield_attack", AttackWhileUsingItemPayload.class, AttackWhileUsingItemPayload::new);

        ENCHMOD_CHANNEL.playToServer(registrar, "move_brick", EnchantmentTableMoveBrickPayload.class, EnchantmentTableMoveBrickPayload::new);
        ENCHMOD_CHANNEL.playToClient(registrar, "upgrade_item", EnchantmentTableUpgradeItemPayload.class, EnchantmentTableUpgradeItemPayload::new);
        ENCHMOD_CHANNEL.playToClient(registrar, "update_bricks", EnchantmentTableUpdateBricksPayload.class, EnchantmentTableUpdateBricksPayload::new);
        ENCHMOD_CHANNEL.playToClient(registrar, "move_brick_confirmation", EnchantmentTableConfirmMoveBrickPayload.class, EnchantmentTableConfirmMoveBrickPayload::new);

        ENCHMOD_CHANNEL.playToClient(registrar, "sync_reload_listener_data", SyncReloadListenerDataPayload.class, SyncReloadListenerDataPayload::deserialize);

        ENCHMOD_CHANNEL.playToClient(registrar, "sync_bubble_item_data", SyncBubbleItemDataPayload.class, SyncBubbleItemDataPayload::new);

        ENCHMOD_CHANNEL.playToClient(registrar, "consume_delicious_soul", ConsumeDeliciousSoulPayload.class, ConsumeDeliciousSoulPayload::new);

        ENCHMOD_CHANNEL.playToClient(registrar, "frenzy_crit", FrenzyCritParticleDataPayload.class, FrenzyCritParticleDataPayload::new);
        ENCHMOD_CHANNEL.playToClient(registrar, "counter_crit", CounterCritParticleDataPayload.class, CounterCritParticleDataPayload::new);
    }
}
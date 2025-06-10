package team.lodestar.enchmod.registry;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.network.payloads.*;
import team.lodestar.lodestone.registry.common.LodestoneNetworkPayloads;

@EventBusSubscriber(modid = EnchMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class ModPayloads {

    public static LodestoneNetworkPayloads.PayloadRegistryHelper ENCHMOD_CHANNEL = new LodestoneNetworkPayloads.PayloadRegistryHelper(EnchMod.MOD_ID);

    @SubscribeEvent
    public static void registerNetworkStuff(RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");

        ENCHMOD_CHANNEL.playToClient(registrar, "sync_bricks", EnchantmentTableUpdateBricksPayload.class, EnchantmentTableUpdateBricksPayload::new);
        ENCHMOD_CHANNEL.playToServer(registrar, "move_brick", EnchantmentTableMoveBrickPayload.class, EnchantmentTableMoveBrickPayload::new);
        ENCHMOD_CHANNEL.playToClient(registrar, "move_brick_confirmation", EnchantmentTableConfirmMoveBrickPayload.class, EnchantmentTableConfirmMoveBrickPayload::new);

        ENCHMOD_CHANNEL.playToClient(registrar, "sync_projectile_ricochet_data", SyncProjectileRicochetDataPayload.class, SyncProjectileRicochetDataPayload::new);
        ENCHMOD_CHANNEL.playToClient(registrar, "sync_stun_effect_data", SyncStunEffectDataPayload.class, SyncStunEffectDataPayload::new);
        ENCHMOD_CHANNEL.playToClient(registrar, "sync_arrow_gravity_data", SyncArrowGravityDataPayload.class, SyncArrowGravityDataPayload::new);
        ENCHMOD_CHANNEL.playToClient(registrar, "sync_bubble_item_data", SyncBubbleItemDataPayload.class, SyncBubbleItemDataPayload::new);

        ENCHMOD_CHANNEL.playToClient(registrar, "frenzy_crit", FrenzyCritParticleDataPayload.class, FrenzyCritParticleDataPayload::new);
    }
}
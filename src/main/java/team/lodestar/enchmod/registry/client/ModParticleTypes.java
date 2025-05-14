package team.lodestar.enchmod.registry.client;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.lodestone.systems.particle.world.type.LodestoneWorldParticleType;

public class ModParticleTypes {
    public static DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, EnchMod.MOD_ID);

    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> FORWARD_STRIKE = PARTICLES.register("forward_strike", LodestoneWorldParticleType::new);
    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> THORNS_THORN = PARTICLES.register("thorns_thorn", LodestoneWorldParticleType::new);
    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> RECOIL_PULSE = PARTICLES.register("recoil_pulse", LodestoneWorldParticleType::new);
    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> RECOIL_PULSE_SIDE = PARTICLES.register("recoil_pulse_side", LodestoneWorldParticleType::new);
    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> RICOCHET_BOUNCE = PARTICLES.register("ricochet_bounce", LodestoneWorldParticleType::new);

    public static class ClientOnly {
        public static void registerParticleFactory(RegisterParticleProvidersEvent event) {
            for (DeferredHolder<ParticleType<?>, ? extends ParticleType<?>> entry : PARTICLES.getEntries()) {
                event.registerSpriteSet((LodestoneWorldParticleType)entry.get(), LodestoneWorldParticleType.Factory::new);
            }
        }
    }
}
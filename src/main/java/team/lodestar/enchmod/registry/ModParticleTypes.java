package team.lodestar.enchmod.registry;

import net.minecraft.client.particle.*;
import net.minecraft.core.particles.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.client.particle.*;
import team.lodestar.lodestone.systems.particle.world.type.LodestoneWorldParticleType;

public class ModParticleTypes {
    public static DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, EnchMod.MOD_ID);

    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> THORNS_THORN = PARTICLES.register("thorns_thorn", LodestoneWorldParticleType::new);

    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> SHOCKWAVE_KNOCKBACK = PARTICLES.register("shockwave_knockback", LodestoneWorldParticleType::new);
    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> FORWARD_STRIKE = PARTICLES.register("forward_strike", LodestoneWorldParticleType::new);
    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> SPIN_ATTACK = PARTICLES.register("spin_attack", LodestoneWorldParticleType::new);

    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> RECOIL_PULSE = PARTICLES.register("recoil_pulse", LodestoneWorldParticleType::new);
    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> RECOIL_PULSE_SIDE = PARTICLES.register("recoil_pulse_side", LodestoneWorldParticleType::new);
    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> PETRIFYING_PULSE = PARTICLES.register("petrifying_pulse", LodestoneWorldParticleType::new);
    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> RICOCHET_PULSE = PARTICLES.register("ricochet_pulse", LodestoneWorldParticleType::new);

    public static DeferredHolder<ParticleType<?>, SimpleParticleType> FRENZY_CRIT = register("frenzy_crit");
    public static DeferredHolder<ParticleType<?>, SimpleParticleType> INFINITY_CRIT = register("infinity_crit");

    private static DeferredHolder<ParticleType<?>, SimpleParticleType> register(String key) {
        return PARTICLES.register(key, ()->new SimpleParticleType(false));
    }

    public static class ClientOnly {
        public static void registerParticleFactory(RegisterParticleProvidersEvent event) {
            for (DeferredHolder<ParticleType<?>, ? extends ParticleType<?>> entry : PARTICLES.getEntries()) {
                if (entry.get() instanceof LodestoneWorldParticleType worldParticleType) {
                    event.registerSpriteSet(worldParticleType, LodestoneWorldParticleType.Factory::new);
                }
            }
            event.registerSpriteSet(FRENZY_CRIT.get(), CritParticle.Provider::new);
            event.registerSpriteSet(INFINITY_CRIT.get(), InfinityCritParticle.Provider::new);
        }
    }
}
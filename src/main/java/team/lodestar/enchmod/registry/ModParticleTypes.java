package team.lodestar.enchmod.registry;

import net.minecraft.client.particle.CritParticle;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.client.particle.InfinityCritParticle;
import team.lodestar.lodestone.systems.particle.screen.LodestoneScreenParticleType;
import team.lodestar.lodestone.systems.particle.screen.ScreenParticleOptions;
import team.lodestar.lodestone.systems.particle.screen.ScreenParticleType;
import team.lodestar.lodestone.systems.particle.world.type.LodestoneWorldParticleType;

import static team.lodestar.lodestone.registry.common.particle.LodestoneScreenParticleTypes.*;

public class ModParticleTypes {
    public static DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, EnchMod.MODID);

    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> CURSE_INK_BASE_WORLD = PARTICLES.register("curse_ink_base", LodestoneWorldParticleType::new);
    public static final ScreenParticleType<ScreenParticleOptions> CURSE_INK_BASE = registerType(new LodestoneScreenParticleType());
    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> CURSE_INK_CURSOR_WORLD = PARTICLES.register("curse_ink_cursor", LodestoneWorldParticleType::new);
    public static final ScreenParticleType<ScreenParticleOptions> CURSE_INK_CURSOR = registerType(new LodestoneScreenParticleType());

    //Generic
    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> SMALL_PULSE = PARTICLES.register("small_pulse", LodestoneWorldParticleType::new);
    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> MEDIUM_PULSE = PARTICLES.register("medium_pulse", LodestoneWorldParticleType::new);
    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> LARGE_PULSE = PARTICLES.register("large_pulse", LodestoneWorldParticleType::new);
    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> MOTION_LINES = PARTICLES.register("motion_lines", LodestoneWorldParticleType::new);

    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> EXPLOSION = PARTICLES.register("explosion", LodestoneWorldParticleType::new);
    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> EXPLOSIVE_SPARKS = PARTICLES.register("explosive_sparks", LodestoneWorldParticleType::new);

    //Complex Effects
    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> ACID_DRIP = PARTICLES.register("acid_drip", LodestoneWorldParticleType::new);
    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> ACID_PUDDLE = PARTICLES.register("acid_puddle", LodestoneWorldParticleType::new);

    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> SOFT_AND_WET_POP = PARTICLES.register("soft_and_wet_pop", LodestoneWorldParticleType::new);
    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> SOFT_AND_WET_TRAIL = PARTICLES.register("soft_and_wet_trail", LodestoneWorldParticleType::new);

    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> PETRIFYING_GAZE_EYE = PARTICLES.register("petrifying_gaze_eye", LodestoneWorldParticleType::new);
    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> PETRIFYING_GAZE_SIGHT = PARTICLES.register("petrifying_gaze_sight", LodestoneWorldParticleType::new);

    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> VOLATILE_SOUL_IDLE = PARTICLES.register("soul_idle", LodestoneWorldParticleType::new);
    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> VOLATILE_SOUL_RUPTURE = PARTICLES.register("soul_rupture", LodestoneWorldParticleType::new);
    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> VOLATILE_SOUL_RUPTURE_SMALL = PARTICLES.register("soul_rupture_small", LodestoneWorldParticleType::new);



    //Simple Effects
    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> THORNS = PARTICLES.register("thorns", LodestoneWorldParticleType::new);
    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> GROWTH = PARTICLES.register("growth", LodestoneWorldParticleType::new);
    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> SHOCKWAVE = PARTICLES.register("shockwave", LodestoneWorldParticleType::new);
    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> WHIRLWIND = PARTICLES.register("whirlwind", LodestoneWorldParticleType::new);
    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> TWIN_CATCH = PARTICLES.register("twin_catch", LodestoneWorldParticleType::new);
    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> MARATHON_PUNT = PARTICLES.register("marathon_punt", LodestoneWorldParticleType::new);
    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> MAGIC_BARRIER = PARTICLES.register("magic_barrier", LodestoneWorldParticleType::new);
    public static DeferredHolder<ParticleType<?>, LodestoneWorldParticleType> FORWARD_STRIKE = PARTICLES.register("forward_strike", LodestoneWorldParticleType::new);

    public static DeferredHolder<ParticleType<?>, SimpleParticleType> FRENZY_CRIT = register("frenzy_crit");
    public static DeferredHolder<ParticleType<?>, SimpleParticleType> COUNTER_CRIT = register("counter_crit");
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
            event.registerSpriteSet(COUNTER_CRIT.get(), CritParticle.Provider::new);
            event.registerSpriteSet(INFINITY_CRIT.get(), InfinityCritParticle.Provider::new);

            registerProvider(CURSE_INK_BASE, new LodestoneScreenParticleType.Factory(getSpriteSet(EnchMod.path("curse_ink_base"))));
            registerProvider(CURSE_INK_CURSOR, new LodestoneScreenParticleType.Factory(getSpriteSet(EnchMod.path("curse_ink_cursor"))));
        }
    }
}
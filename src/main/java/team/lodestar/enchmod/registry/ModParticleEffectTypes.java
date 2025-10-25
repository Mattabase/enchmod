package team.lodestar.enchmod.registry;

import team.lodestar.enchmod.common.network.effects.*;
import team.lodestar.enchmod.common.network.effects.PetrifyingGazeParticleEffect;
import team.lodestar.enchmod.common.network.effects.RecoilPulseParticleEffect;
import team.lodestar.enchmod.common.network.effects.marathon.MarathonPrimerParticleEffect;
import team.lodestar.enchmod.common.network.effects.marathon.MarathonPuntParticleEffect;
import team.lodestar.enchmod.common.network.effects.shockwave.RadialShockwaveKnockbackParticleEffect;
import team.lodestar.enchmod.common.network.effects.shockwave.ShockwaveKnockbackParticleEffect;
import team.lodestar.enchmod.common.network.effects.vector_binding.VectorBindingDamageParticleEffect;
import team.lodestar.enchmod.common.network.effects.vector_binding.VectorBindingDisplayParticleEffect;
import team.lodestar.enchmod.common.network.effects.vector_binding.VectorBindingRadialParticleEffect;

public class ModParticleEffectTypes {

    public static final ShockwaveKnockbackParticleEffect SHOCKWAVE_KNOCKBACK = new ShockwaveKnockbackParticleEffect("shockwave_knockback");
    public static final RadialShockwaveKnockbackParticleEffect RADIAL_SHOCKWAVE_KNOCKBACK = new RadialShockwaveKnockbackParticleEffect("radial_shockwave_knockback");

    public static final ShieldBashParticleEffect SHIELD_BASH = new ShieldBashParticleEffect("shield_bash");

    public static final VectorBindingRadialParticleEffect VECTOR_BINDING_RADIAL = new VectorBindingRadialParticleEffect("vector_binding_radial");
    public static final VectorBindingDamageParticleEffect VECTOR_BINDING_DAMAGE = new VectorBindingDamageParticleEffect("vector_binding_damage");
    public static final VectorBindingDisplayParticleEffect VECTOR_BINDING_DISPLAY = new VectorBindingDisplayParticleEffect("vector_binding_display");

    public static final MarathonPrimerParticleEffect MARATHON_PRIMER = new MarathonPrimerParticleEffect("marathon_primer");
    public static final MarathonPuntParticleEffect MARATHON_PUNT = new MarathonPuntParticleEffect("marathon_punt");

    public static final GrowthParticleEffect GROWTH = new GrowthParticleEffect("growth");
    public static final WhirlwindParticleEffect WHIRLWIND = new WhirlwindParticleEffect("whirlwind");
    public static final ThornsRetaliationParticleEffect THORN = new ThornsRetaliationParticleEffect("thorn");
    public static final RecoilPulseParticleEffect RECOIL_PULSE = new RecoilPulseParticleEffect("recoil_pulse");
    public static final SoftAndWetPopParticleEffect SOFT_AND_WET_POP = new SoftAndWetPopParticleEffect("soft_and_wet_pop");
    public static final RicochetBounceParticleEffect RICOCHET_BOUNCE = new RicochetBounceParticleEffect("ricochet_bounce");
    public static final PetrifyingGazeParticleEffect PETRIFYING_PULSE = new PetrifyingGazeParticleEffect("petrifying_pulse");
    public static final ForwardStrikeAttackParticleEffect FORWARD_STRIKE = new ForwardStrikeAttackParticleEffect("forward_strike");

}

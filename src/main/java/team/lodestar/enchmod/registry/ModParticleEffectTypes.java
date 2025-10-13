package team.lodestar.enchmod.registry;

import team.lodestar.enchmod.common.network.effects.*;
import team.lodestar.enchmod.common.network.effects.pulse.PetrifyingGazeParticleEffect;
import team.lodestar.enchmod.common.network.effects.pulse.PulseParticleEffect;
import team.lodestar.enchmod.common.network.effects.pulse.RecoilPulseParticleEffect;
import team.lodestar.enchmod.common.network.effects.shockwave.RadialShockwaveKnockbackParticleEffect;
import team.lodestar.enchmod.common.network.effects.shockwave.ShockwaveKnockbackParticleEffect;

public class ModParticleEffectTypes {

    public static final ForwardStrikeAttackParticleEffect FORWARD_STRIKE = new ForwardStrikeAttackParticleEffect("forward_strike");
    public static final ShockwaveKnockbackParticleEffect SHOCKWAVE_KNOCKBACK = new ShockwaveKnockbackParticleEffect("shockwave_knockback");
    public static final RadialShockwaveKnockbackParticleEffect RADIAL_SHOCKWAVE_KNOCKBACK = new RadialShockwaveKnockbackParticleEffect("radial_shockwave_knockback");
    public static final RicochetBounceParticleEffect RICOCHET_BOUNCE = new RicochetBounceParticleEffect("ricochet_bounce");
    public static final GrowthWaveParticleEffect GROWTH_WAVE = new GrowthWaveParticleEffect("growth_wave");
    public static final ThornsRetaliationParticleEffect THORN = new ThornsRetaliationParticleEffect("thorn");
    public static final SpinAttackParticleEffect SPIN_ATTACK = new SpinAttackParticleEffect("spin_attack");

    public static final PulseParticleEffect GENERIC_PULSE = new PulseParticleEffect("generic_pulse");
    public static final RecoilPulseParticleEffect RECOIL_PULSE = new RecoilPulseParticleEffect("recoil_pulse");
    public static final PetrifyingGazeParticleEffect PETRIFYING_PULSE = new PetrifyingGazeParticleEffect("petrifying_pulse");

}

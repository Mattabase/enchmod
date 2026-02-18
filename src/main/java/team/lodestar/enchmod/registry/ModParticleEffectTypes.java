package team.lodestar.enchmod.registry;

import team.lodestar.enchmod.common.network.effects.*;
import team.lodestar.enchmod.common.network.effects.PetrifyingGazeParticleEffect;
import team.lodestar.enchmod.common.network.effects.RecoilPulseParticleEffect;
import team.lodestar.enchmod.common.network.effects.marathon.MarathonPrimerParticleEffect;
import team.lodestar.enchmod.common.network.effects.marathon.MarathonPuntParticleEffect;
import team.lodestar.enchmod.common.network.effects.shockwave.RadialShockwaveKnockbackParticleEffect;
import team.lodestar.enchmod.common.network.effects.shockwave.ShockwaveKnockbackParticleEffect;
import team.lodestar.enchmod.common.network.effects.vector_reading.VectorReadingDamageParticleEffect;
import team.lodestar.enchmod.common.network.effects.vector_reading.VectorReadingDisplayParticleEffect;
import team.lodestar.enchmod.common.network.effects.vector_reading.VectorReadingRadialParticleEffect;

public class ModParticleEffectTypes {

    //Explosion
    public static final FancyExplosionParticleEffect FANCY_EXPLOSION = new FancyExplosionParticleEffect("fancy_explosion");


    //Shockwave
    public static final ShockwaveKnockbackParticleEffect SHOCKWAVE_KNOCKBACK = new ShockwaveKnockbackParticleEffect("shockwave_knockback");
    public static final RadialShockwaveKnockbackParticleEffect RADIAL_SHOCKWAVE_KNOCKBACK = new RadialShockwaveKnockbackParticleEffect("radial_shockwave_knockback");

    //Marathon
    public static final MarathonPuntParticleEffect MARATHON_PUNT = new MarathonPuntParticleEffect("marathon_punt");
    public static final MarathonPrimerParticleEffect MARATHON_PRIMER = new MarathonPrimerParticleEffect("marathon_primer");


    public static final ShieldBashParticleEffect SHIELD_BASH = new ShieldBashParticleEffect("shield_bash");

    public static final HeadStompParticleEffect HEAD_STOMP = new HeadStompParticleEffect("head_stomp");

    //Get rid of this honestly
    public static final VectorReadingRadialParticleEffect VECTOR_READING_RADIAL = new VectorReadingRadialParticleEffect("vector_reading_radial");
    public static final VectorReadingDamageParticleEffect VECTOR_READING_DAMAGE = new VectorReadingDamageParticleEffect("vector_reading_damage");
    public static final VectorReadingDisplayParticleEffect VECTOR_READING_DISPLAY = new VectorReadingDisplayParticleEffect("vector_reading_display");

    public static final GrowthParticleEffect GROWTH = new GrowthParticleEffect("growth");
    public static final WhirlwindParticleEffect WHIRLWIND = new WhirlwindParticleEffect("whirlwind");
    public static final ThornsRetaliationParticleEffect THORN = new ThornsRetaliationParticleEffect("thorn");
    public static final RecoilPulseParticleEffect RECOIL_PULSE = new RecoilPulseParticleEffect("recoil_pulse");
    public static final MagicBarrierParticleEffect MAGIC_BARRIER = new MagicBarrierParticleEffect("magic_barrier");
    public static final SoftAndWetPopParticleEffect SOFT_AND_WET_POP = new SoftAndWetPopParticleEffect("soft_and_wet_pop");
    public static final RicochetBounceParticleEffect RICOCHET_BOUNCE = new RicochetBounceParticleEffect("ricochet_bounce");
    public static final PetrifyingGazeParticleEffect PETRIFYING_PULSE = new PetrifyingGazeParticleEffect("petrifying_pulse");
    public static final ForwardStrikeAttackParticleEffect FORWARD_STRIKE = new ForwardStrikeAttackParticleEffect("forward_strike");


    public static void init() {

    }
}

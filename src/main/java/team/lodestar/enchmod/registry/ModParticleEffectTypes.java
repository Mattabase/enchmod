package team.lodestar.enchmod.registry;

import team.lodestar.enchmod.effects.networked.ForwardStrikeAttackParticleEffect;
import team.lodestar.enchmod.effects.networked.ThornsRetaliationParticleEffect;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectType;

public class ModParticleEffectTypes {

    public static final ForwardStrikeAttackParticleEffect FORWARD_STRIKE = new ForwardStrikeAttackParticleEffect("forward_strike");
    public static final ThornsRetaliationParticleEffect THORN = new ThornsRetaliationParticleEffect("thorn");
}

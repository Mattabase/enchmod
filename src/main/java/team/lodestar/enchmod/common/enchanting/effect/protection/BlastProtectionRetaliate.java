package team.lodestar.enchmod.common.enchanting.effect.protection;

import com.mojang.serialization.MapCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.network.effects.FancyExplosionParticleEffect;
import team.lodestar.enchmod.core.handlers.ExplosionHandler;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModDamageTypeKeys;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;
import team.lodestar.lodestone.helpers.DamageTypeHelper;
import team.lodestar.lodestone.helpers.SoundHelper;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;

import static team.lodestar.lodestone.systems.enchanting.LodestoneEnchantmentEffectActivator.createEffectActivator;

public record BlastProtectionRetaliate() implements EnchantmentEntityEffect {
    public static final MapCodec<BlastProtectionRetaliate> CODEC = MapCodec.unit(new BlastProtectionRetaliate());

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        var owner = item.owner();
        if (owner != null) {
            var protectionData = owner.getData(ModAttachmentTypes.PROTECTION_DATA);
            if (protectionData.tryTriggerBlastProtection(level, 200)) {
                var explosionCenter = owner.position().add(0, owner.getBbHeight() / 2, 0);
                explosionCenter = explosionCenter.lerp(entity.position().add(0, entity.getBbHeight()/2, 0), 0.5f);
                var damageSource = DamageTypeHelper.create(level, ModDamageTypeKeys.BLAST_PROTECTION_RETALIATION, owner);
                float damage = createEffectActivator(ModEnchantmentComponents.BLAST_PROTECTION_EXPLOSION_DAMAGE.get(), level)
                        .setEntityContext(level, entity)
                        .countValue(owner);
                float radius = 0.5f + createEffectActivator(ModEnchantmentComponents.BLAST_PROTECTION_EXPLOSION_RADIUS.get(), level)
                        .setEntityContext(level, entity)
                        .countValue(owner);
                ExplosionHandler.triggerSimplifiedExplosion(level, owner, damageSource, explosionCenter, damage, radius, false);
                SoundHelper.playSound(owner, ModSoundEvents.METEOR_SLAM.get(), owner.getSoundSource(), 1.0f, 1.0f);

                ModParticleEffectTypes.FANCY_EXPLOSION
                        .createEffect(explosionCenter)
                        .customData(new FancyExplosionParticleEffect.FancyExplosionParticleEffectData(radius))
                        .color(ColorParticleData.createGrayParticleColor(level.random))
                        .spawn(level);
            }
        }
    }

    @Override
    public MapCodec<BlastProtectionRetaliate> codec() {
        return CODEC;
    }
}

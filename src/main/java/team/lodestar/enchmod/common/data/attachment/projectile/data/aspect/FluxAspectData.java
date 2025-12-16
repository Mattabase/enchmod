package team.lodestar.enchmod.common.data.attachment.projectile.data.aspect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import team.lodestar.enchmod.common.enchanting.effect.projectile.aspect.DefineFireAspectEffect;
import team.lodestar.enchmod.common.enchanting.effect.projectile.aspect.DefineFluxAspectEffect;
import team.lodestar.enchmod.common.enchanting.effect.projectile.aspect.DefineFrostAspectEffect;
import team.lodestar.enchmod.registry.ModMobEffectTypes;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;
import team.lodestar.lodestone.systems.enchanting.LodestoneEnchantmentDataHelper;
import team.lodestar.lodestone.systems.enchanting.LodestoneEnchantmentValueEffectHelper;

import java.util.Optional;

public class FluxAspectData {

    public static final Codec<FluxAspectData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.FLOAT.fieldOf("effectDuration").forGetter(c -> c.effectDuration),
            Codec.FLOAT.fieldOf("effectDamage").forGetter(c -> c.effectDamage),
            Codec.FLOAT.fieldOf("damageChainRadius").forGetter(c -> c.damageChainRadius)
    ).apply(obj, FluxAspectData::new));

    public final float effectDuration;
    public final float effectDamage;
    public final float damageChainRadius;

    public FluxAspectData(float effectDuration, float effectDamage, float damageChainRadius) {
        this.effectDuration = effectDuration;
        this.effectDamage = effectDamage;
        this.damageChainRadius = damageChainRadius;
    }

    public void apply(Entity target) {
        if (target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(
                    ModMobEffectTypes.ENFLUXED, Mth.floor(effectDuration * 20)
            ));
        }
    }

    public FluxAspectData copy(float factor) {
        return new FluxAspectData(effectDuration*factor, effectDamage*factor, damageChainRadius*factor);
    }

    public static Optional<FluxAspectData> find(ItemStack stack) {
        return LodestoneEnchantmentDataHelper.findSpecialComponent(stack, ModEnchantmentComponents.DEFINE_FLUX_ASPECT.get())
                .map(DefineFluxAspectEffect::create);
    }
}

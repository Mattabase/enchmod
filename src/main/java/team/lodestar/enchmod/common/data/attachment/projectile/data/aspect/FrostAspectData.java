package team.lodestar.enchmod.common.data.attachment.projectile.data.aspect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import team.lodestar.enchmod.common.enchanting.effect.projectile.aspect.DefineFireAspectEffect;
import team.lodestar.enchmod.common.enchanting.effect.projectile.aspect.DefineFrostAspectEffect;
import team.lodestar.enchmod.registry.ModMobEffectTypes;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;
import team.lodestar.lodestone.systems.enchanting.LodestoneEnchantmentDataHelper;
import team.lodestar.lodestone.systems.enchanting.LodestoneEnchantmentValueEffectHelper;

import java.util.Optional;

public class FrostAspectData {

    public static final Codec<FrostAspectData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.FLOAT.fieldOf("effectDuration").forGetter(c -> c.effectDuration),
            Codec.FLOAT.fieldOf("statueDamage").forGetter(c -> c.statueDamage),
            Codec.FLOAT.fieldOf("statueDuration").forGetter(c -> c.statueDuration)
    ).apply(obj, FrostAspectData::new));

    public final float effectDuration;
    public final float statueDamage;
    public final float statueDuration;

    public FrostAspectData(float effectDuration, float statueDamage, float statueDuration) {
        this.effectDuration = effectDuration;
        this.statueDamage = statueDamage;
        this.statueDuration = statueDuration;
    }

    public void apply(Entity target) {
        if (target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(
                    ModMobEffectTypes.ENFROSTED, Mth.floor(effectDuration * 20)
            ));
        }
    }

    public FrostAspectData copy(float factor) {
        return new FrostAspectData(effectDuration * factor, statueDamage * factor, statueDuration * factor);
    }

    public static Optional<FrostAspectData> find(ItemStack stack) {
        return LodestoneEnchantmentDataHelper.findSpecialComponent(stack, ModEnchantmentComponents.DEFINE_FROST_ASPECT.get())
                .map(DefineFrostAspectEffect::create);
    }
}
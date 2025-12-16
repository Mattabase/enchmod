package team.lodestar.enchmod.common.data.attachment.projectile.data.aspect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import team.lodestar.enchmod.common.enchanting.effect.projectile.aspect.DefineFireAspectEffect;
import team.lodestar.enchmod.common.enchanting.effect.projectile.aspect.DefineFrostAspectEffect;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;
import team.lodestar.lodestone.systems.enchanting.LodestoneEnchantmentDataHelper;
import team.lodestar.lodestone.systems.enchanting.LodestoneEnchantmentValueEffectHelper;

import java.util.Optional;

public class FireAspectData {

    public static final Codec<FireAspectData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.FLOAT.fieldOf("fireDuration").forGetter(c -> c.fireDuration)
    ).apply(obj, FireAspectData::new));

    public final float fireDuration;

    public FireAspectData(float fireDuration) {
        this.fireDuration = fireDuration;
    }

    public FireAspectData copy(float factor) {
        return new FireAspectData(fireDuration * factor);
    }

    public void apply(Entity target) {
        target.igniteForSeconds(fireDuration);
    }

    public static Optional<FireAspectData> find(ItemStack stack) {
        return LodestoneEnchantmentDataHelper.findSpecialComponent(stack, ModEnchantmentComponents.DEFINE_FIRE_ASPECT.get())
                .map(DefineFireAspectEffect::create);
    }
}
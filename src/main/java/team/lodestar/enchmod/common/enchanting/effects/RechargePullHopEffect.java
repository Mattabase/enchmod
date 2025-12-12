package team.lodestar.enchmod.common.enchanting.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.core.handlers.WhirlwindHandler;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.lodestone.systems.enchanting.LodestoneEnchantmentEffectCommonsHelper;

public record RechargePullHopEffect(LevelBasedValue activations) implements EnchantmentEntityEffect {

    public static final MapCodec<RechargePullHopEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("activations").forGetter(RechargePullHopEffect::activations)
    ).apply(obj, RechargePullHopEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        var bunny = item.owner();
        if (bunny != null) {
            int activations = Mth.floor(this.activations.calculate(enchantmentLevel));
            bunny.getData(ModAttachmentTypes.PULL_HOP_DATA).reset(level, activations);
            bunny.syncData(ModAttachmentTypes.PULL_HOP_DATA);
        }
    }

    @Override
    public MapCodec<RechargePullHopEffect> codec() {
        return CODEC;
    }
}

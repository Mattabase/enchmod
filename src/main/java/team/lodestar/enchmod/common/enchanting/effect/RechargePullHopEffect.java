package team.lodestar.enchmod.common.enchanting.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public record RechargePullHopEffect(LevelBasedValue activations, LevelBasedValue velocity) implements EnchantmentEntityEffect {

    public static final MapCodec<RechargePullHopEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("activations").forGetter(RechargePullHopEffect::activations),
            LevelBasedValue.CODEC.fieldOf("velocity").forGetter(RechargePullHopEffect::velocity)
    ).apply(obj, RechargePullHopEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        var bunny = item.owner();
        if (bunny != null) {
            int activations = Mth.floor(this.activations.calculate(enchantmentLevel));
            float velocity = this.velocity.calculate(enchantmentLevel);
            bunny.getData(ModAttachmentTypes.PULL_HOP_DATA).recharge(level, activations, velocity);
            bunny.syncData(ModAttachmentTypes.PULL_HOP_DATA);
        }
    }

    @Override
    public MapCodec<RechargePullHopEffect> codec() {
        return CODEC;
    }
}

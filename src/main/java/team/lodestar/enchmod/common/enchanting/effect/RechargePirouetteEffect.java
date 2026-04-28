package team.lodestar.enchmod.common.enchanting.effect;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import net.minecraft.server.level.*;
import net.minecraft.util.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.item.enchantment.effects.*;
import net.minecraft.world.phys.*;
import team.lodestar.enchmod.registry.*;

public record RechargePirouetteEffect(LevelBasedValue activations, LevelBasedValue velocity, LevelBasedValue timeframe) implements EnchantmentEntityEffect {

    public static final MapCodec<RechargePirouetteEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("activations").forGetter(RechargePirouetteEffect::activations),
            LevelBasedValue.CODEC.fieldOf("velocity").forGetter(RechargePirouetteEffect::velocity),
            LevelBasedValue.CODEC.fieldOf("timeframe").forGetter(RechargePirouetteEffect::timeframe)
    ).apply(obj, RechargePirouetteEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        var bunny = item.owner();
        if (bunny != null) {
            int activations = Mth.floor(this.activations.calculate(enchantmentLevel));
            float velocity = this.velocity.calculate(enchantmentLevel);
            int timeframe = Mth.floor(this.timeframe.calculate(enchantmentLevel) * 20);
            bunny.getData(ModAttachmentTypes.PIROUETTE_DATA).recharge(level, activations, velocity, timeframe);
            bunny.syncData(ModAttachmentTypes.PIROUETTE_DATA);
        }
    }

    @Override
    public MapCodec<RechargePirouetteEffect> codec() {
        return CODEC;
    }
}

package team.lodestar.enchmod.common.enchanting.effects.cloaked;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.effect.CloakedEffect;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public record TickStealthEffect(LevelBasedValue sneakTime, LevelBasedValue cloakDuration) implements EnchantmentEntityEffect {

    public static final MapCodec<TickStealthEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("sneakTime").forGetter(TickStealthEffect::sneakTime),
            LevelBasedValue.CODEC.fieldOf("cloakDuration").forGetter(TickStealthEffect::cloakDuration)
    ).apply(obj, TickStealthEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        var owner = item.owner();

        if (owner == null) {
            return;
        }
        var data = owner.getData(ModAttachmentTypes.PROLONGED_SNEAK_DATA);
        //TODO: Make this reusable for other long-sneak effects if need be. The data should just be given to the entity, then ticked in a common enchantment-unrelated setting
        // The enchantment will still check for sneak duration afterwards
        if (owner.isCrouching() && owner.onGround()) {
            data.increment();
            int sneakTime = Mth.floor(this.sneakTime.calculate(enchantmentLevel)*20f);
            if (data.getSneakTime() >= sneakTime) {
                float cloakDuration = this.cloakDuration.calculate(enchantmentLevel);
                CloakedEffect.applyCloak(owner, cloakDuration);
            }
        }
        else {
            data.reset();
        }
    }

    @Override
    public MapCodec<? extends EnchantmentEntityEffect> codec() {
        return CODEC;
    }
}
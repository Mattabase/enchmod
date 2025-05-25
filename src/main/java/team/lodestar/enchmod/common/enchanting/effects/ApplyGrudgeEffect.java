package team.lodestar.enchmod.common.enchanting.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.core.handlers.GrudgeHandler;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public record ApplyGrudgeEffect(LevelBasedValue maxStacks) implements EnchantmentEntityEffect {

    public static final MapCodec<ApplyGrudgeEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("max_stacks").forGetter(ApplyGrudgeEffect::maxStacks)
    ).apply(obj, ApplyGrudgeEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof LivingEntity livingEntity) {
            LivingEntity attacker = item.owner();
            if (attacker != null) {
                boolean increment = true;
                if (attacker instanceof Player player) {
                    if (player.getAttackStrengthScale(0.5F) <= 0.9F)
                        increment = false;
                }
                GrudgeHandler.applyGrudge(attacker, livingEntity, (int) maxStacks.calculate(enchantmentLevel), increment);
            }
        }
    }

    @Override
    public MapCodec<ApplyGrudgeEffect> codec() {
        return CODEC;
    }
}

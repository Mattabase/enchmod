package team.lodestar.enchmod.common.enchanting.effects;

import com.mojang.serialization.MapCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.core.handlers.SuplexHandler;

public record ApplySuplexEffect() implements EnchantmentEntityEffect {

    public static final MapCodec<ApplySuplexEffect> CODEC = MapCodec.unit(ApplySuplexEffect::new);

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof LivingEntity target) {
            LivingEntity attacker = item.owner();
            if (attacker != null) {
                SuplexHandler.applySuplex(level, attacker, target, item.itemStack());
            }
        }
    }

    @Override
    public MapCodec<ApplySuplexEffect> codec() {
        return CODEC;
    }
}

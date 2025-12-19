package team.lodestar.enchmod.common.enchanting.effect;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.*;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.item.enchantment.effects.*;
import net.minecraft.world.phys.*;
import team.lodestar.enchmod.core.handlers.enchantment.EnchantmentComponentHandler;

public record DropArrowEffect(LevelBasedValue chance) implements EnchantmentEntityEffect {

    public static final MapCodec<DropArrowEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("chance").forGetter(DropArrowEffect::chance)
    ).apply(obj, DropArrowEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof AbstractArrow arrow) {
            float chance = chance().calculate(enchantmentLevel);
            dropArrow(level, arrow, chance);
        }
    }

    public static void dropArrow(ServerLevel level, AbstractArrow arrow, float chance) {
        if (!arrow.pickup.equals(AbstractArrow.Pickup.ALLOWED)) {
            return;
        }
        if (chance >= 1 || level.random.nextFloat() < chance) {
            var drop = new ItemEntity(level, arrow.getX(), arrow.getY() - 0.3f, arrow.getZ(), arrow.getPickupItem());
            drop.setDefaultPickUpDelay();
            var bow = arrow.firedFromWeapon;
            if (arrow.getOwner() instanceof LivingEntity owner && bow != null) {
                //Uniquely triggers the drop spawned enchantment component, activating effects such as Bubble Preservation
                EnchantmentComponentHandler.onDropSpawn(level, drop, owner, bow);
            }
            level.addFreshEntity(drop);
        }
    }

    @Override
    public MapCodec<DropArrowEffect> codec() {
        return CODEC;
    }
}

package team.lodestar.enchmod.enchantment.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.data.attachment.ArrowGravityData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public record ModifyArrowGravity(LevelBasedValue multiplier) implements EnchantmentEntityEffect {
    public static final MapCodec<ModifyArrowGravity> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance.group(LevelBasedValue.CODEC.fieldOf("multiplier").forGetter(ModifyArrowGravity::multiplier)).apply(instance, ModifyArrowGravity::new));

    public ModifyArrowGravity(LevelBasedValue multiplier) {
        this.multiplier = multiplier;
    }

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof AbstractArrow) {
            ArrowGravityData gravityData = entity.getData(ModAttachmentTypes.ARROW_GRAVITY_DATA);
            gravityData.addMultiplier(this.multiplier.calculate(enchantmentLevel));
        }
    }

    public MapCodec<ModifyArrowGravity> codec() {
        return CODEC;
    }

    public LevelBasedValue multiplier() {
        return this.multiplier;
    }
}

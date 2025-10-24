package team.lodestar.enchmod.common.enchanting.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.effect.stun.StunnedEffect;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.helpers.SoundHelper;

import java.util.function.Predicate;

public record RepairItemEffect(LevelBasedValue interval, LevelBasedValue durabilityGain) implements EnchantmentEntityEffect {

    public static final MapCodec<RepairItemEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("interval").forGetter(RepairItemEffect::interval),
            LevelBasedValue.CODEC.fieldOf("durabilityGain").forGetter(RepairItemEffect::durabilityGain)
    ).apply(obj, RepairItemEffect::new));


    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {

        LivingEntity attacker = item.owner();
        if (attacker == null) {
            return;
        }
        int interval = Mth.floor(interval().calculate(enchantmentLevel) * 20);
        if (level.getGameTime() % interval == 0) {
            int durabilityGain = Mth.floor(durabilityGain().calculate(enchantmentLevel));
            ItemStack stack = item.itemStack();
            stack.setDamageValue(stack.getDamageValue() - durabilityGain);
        }
    }

    @Override
    public MapCodec<RepairItemEffect> codec() {
        return CODEC;
    }
}
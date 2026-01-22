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

public record TriggerSafetyShellEffect(LevelBasedValue downTime) implements EnchantmentEntityEffect {
    public static final MapCodec<TriggerSafetyShellEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("downTime").forGetter(TriggerSafetyShellEffect::downTime)
    ).apply(obj, TriggerSafetyShellEffect::new));

    @Override
    public void apply(ServerLevel serverLevel, int i, EnchantedItemInUse enchantedItemInUse, Entity entity, Vec3 vec3) {
        var owner = enchantedItemInUse.owner();
        if (owner == null) return;

        var data = owner.getData(ModAttachmentTypes.COOLDOWN_DATA);
        data.shellCooldownLength = Mth.floor(downTime.calculate(i) * 20F);
        owner.syncData(ModAttachmentTypes.COOLDOWN_DATA);
    }

    @Override
    public MapCodec<? extends EnchantmentEntityEffect> codec() {
        return CODEC;
    }
}

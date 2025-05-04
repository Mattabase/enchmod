package team.lodestar.enchmod.enchantment.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.data.attachment.RicochetArrowData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public record AddRicochets(LevelBasedValue amount) implements EnchantmentEntityEffect {
    public static final MapCodec<AddRicochets> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance.group(LevelBasedValue.CODEC.fieldOf("amount").forGetter(AddRicochets::force)).apply(instance, AddRicochets::new));

    public AddRicochets(LevelBasedValue amount) {
        this.amount = amount;
    }

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        RicochetArrowData ricochetData = entity.getData(ModAttachmentTypes.RICOCHET_ARROW_DATA);
        ricochetData.addMaxRicochets((int) this.amount.calculate(enchantmentLevel));
    }

    public MapCodec<AddRicochets> codec() {
        return CODEC;
    }

    public LevelBasedValue force() {
        return this.amount;
    }
}

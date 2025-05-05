package team.lodestar.enchmod.enchantment.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.data.attachment.ProjectileRicochetData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public record AddRicochetsToProjectile(LevelBasedValue amount) implements EnchantmentEntityEffect {
    public static final MapCodec<AddRicochetsToProjectile> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance.group(LevelBasedValue.CODEC.fieldOf("amount").forGetter(AddRicochetsToProjectile::force)).apply(instance, AddRicochetsToProjectile::new));

    public AddRicochetsToProjectile(LevelBasedValue amount) {
        this.amount = amount;
    }

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity instanceof Projectile) {
            ProjectileRicochetData ricochetData = entity.getData(ModAttachmentTypes.PROJECTILE_RICOCHET_DATA);
            ricochetData.addMaxRicochets((int) this.amount.calculate(enchantmentLevel));
        }
    }

    public MapCodec<AddRicochetsToProjectile> codec() {
        return CODEC;
    }

    public LevelBasedValue force() {
        return this.amount;
    }
}

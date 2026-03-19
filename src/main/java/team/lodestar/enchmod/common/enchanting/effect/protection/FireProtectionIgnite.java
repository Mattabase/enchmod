package team.lodestar.enchmod.common.enchanting.effect.protection;

import com.mojang.serialization.MapCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;

import static team.lodestar.lodestone.modules.toolkit.enchanting.LodestoneEnchantmentEffectActivator.createEffectActivator;

/**
 * A version of the {@link net.minecraft.world.item.enchantment.effects.Ignite} effect that adds up across different armor pieces.
 */
public record FireProtectionIgnite() implements EnchantmentEntityEffect {
    public static final MapCodec<FireProtectionIgnite> CODEC = MapCodec.unit(new FireProtectionIgnite());

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        var owner = item.owner();
        if (owner != null) {
            var protectionData = owner.getData(ModAttachmentTypes.PROTECTION_DATA);
            if (protectionData.tryTriggerFireProtection(level, 2)) {
                float ignite = createEffectActivator(ModEnchantmentComponents.FIRE_PROTECTION_IGNITE_DURATION.get(), level)
                        .setEntityContext(level, entity)
                        .countValue(owner);
                entity.igniteForSeconds(ignite);
            }
        }
    }

    @Override
    public MapCodec<FireProtectionIgnite> codec() {
        return CODEC;
    }
}

package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import team.lodestar.enchmod.common.data.component.EnchantmentBrickDataComponent;
import team.lodestar.enchmod.registry.ModDataComponents;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentKeys;

import static team.lodestar.enchmod.common.network.effects.ThornsRetaliationParticleEffect.ThornsRetaliationEffectData.DEFAULT;

public class ThornsHandler {

    public static void spawnParticle(LivingDamageEvent.Post event) {
        DamageSource source = event.getSource();
        if (source.getEntity() instanceof ServerPlayer player) {
            Level level = player.level();
            if (!source.is(DamageTypes.THORNS)) {
                return;
            }
            int thornsLevel = getThornsLevel(level, player.getItemBySlot(EquipmentSlot.CHEST));
            if (thornsLevel > 0) {
                var target = event.getEntity();
                ModParticleEffectTypes.THORN.createEffect(target)
                        .customData(DEFAULT.withThornCount(thornsLevel))
                        .originatesFrom(player)
                        .forwardOffset(-0.3f)
                        .upwardOffset(-0.4f)
                        .verticalDeviation(0.4f)
                        .spawn(player.serverLevel());
            }
        }
    }

    public static int getThornsLevel(Level level, ItemStack stack) {
        EnchantmentBrickDataComponent data = stack.get(ModDataComponents.ENCHANTMENT_BRICKS);
        if (data != null) {
            return ModEnchantmentKeys.getEnchantmentLevel(level, Enchantments.THORNS, stack);
        }
        return 0;
    }
}

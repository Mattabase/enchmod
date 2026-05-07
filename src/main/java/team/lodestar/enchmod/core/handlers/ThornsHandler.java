package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentKeys;
import team.lodestar.lodestone.modules.toolkit.enchanting.LodestoneEnchantmentDataHelper;

import static team.lodestar.enchmod.common.network.effects.ThornsRetaliationParticleEffect.ThornsRetaliationEffectData.DEFAULT;

public class ThornsHandler {

    //TODO: Enchant-Data-ify this
    public static void spawnParticle(LivingDamageEvent.Post event, ServerLevel level) {
        DamageSource source = event.getSource();
        if (source.getEntity() instanceof ServerPlayer player) {
            if (!source.is(DamageTypes.THORNS)) {
                return;
            }
            int thornsLevel = LodestoneEnchantmentDataHelper.getEnchantmentLevel(level, Enchantments.THORNS, player.getItemBySlot(EquipmentSlot.CHEST));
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
}

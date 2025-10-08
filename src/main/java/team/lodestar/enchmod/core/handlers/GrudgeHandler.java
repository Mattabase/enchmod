package team.lodestar.enchmod.core.handlers;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import team.lodestar.enchmod.common.network.payloads.FrenzyCritParticleDataPayload;
import team.lodestar.enchmod.registry.ModMobEffectTypes;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;

import static team.lodestar.enchmod.core.handlers.EnchantmentComponentHandler.createEffectActivator;

public class GrudgeHandler {

    public static void applyGrudge(ServerLevel level, LivingEntity attacker, LivingEntity target, ItemStack weapon) {
        var grudge = ModMobEffectTypes.GRUDGE;
        var effect = target.getEffect(grudge);
        int amplifier = 0;
        if (effect != null) {
            amplifier = effect.amplifier+1;
        }

        float threshold = createEffectActivator(ModEnchantmentComponents.GRUDGE_THRESHOLD.get(), level)
                .setItemContext(weapon)
                .countValue(weapon, attacker);
        if (amplifier > threshold*2) {
            amplifier = Mth.floor(threshold*2);
        }
        target.addEffect(new MobEffectInstance(grudge, 600, amplifier));
    }

    public static void handleGrudgeDamage(LivingDamageEvent.Pre event) {
        if (event.getEntity() instanceof LivingEntity target) {
            if (target.level() instanceof ServerLevel level) {
                var source = event.getSource();
                if (source.getEntity() instanceof LivingEntity attacker) {
                    var grudge = target.getEffect(ModMobEffectTypes.GRUDGE);
                    if (grudge != null) {
                        var weapon = source.getWeaponItem();
                        float threshold = createEffectActivator(ModEnchantmentComponents.GRUDGE_THRESHOLD.get(), level)
                                .setItemContext(weapon)
                                .countValue(weapon, attacker);
                        //Grudge stacks are applied at the end of a damage cycle
                        //The damage bonus happens at the start, so we offset the threshold by 1 to compensate
                        //Effect Amplifiers also start at 0 rather than 1, so we offset by 2 actually
                        if (grudge.getAmplifier() >= threshold-2) {
                            if (attacker instanceof Player player) {
                                player.sendSystemMessage(Component.literal("Gruge :3 "));
                            }
                            float damageBonus = createEffectActivator(ModEnchantmentComponents.GRUDGE_DAMAGE.get(), level)
                                    .setItemContext(weapon)
                                    .countValue(weapon, attacker);
                            event.setNewDamage(event.getNewDamage() + damageBonus);
                            PacketDistributor.sendToPlayersTrackingEntity(target, new FrenzyCritParticleDataPayload(target));
                        }
                    }
                }
            }
        }
    }
}
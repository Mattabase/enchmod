package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.ArrowLooseEvent;
import team.lodestar.enchmod.common.network.effects.RecoilPulseParticleEffect;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.enchant.*;

import java.awt.*;

import static team.lodestar.lodestone.systems.enchanting.LodestoneEnchantmentEffectActivator.createEffectActivator;


public class RecoilHandler {

    public static void handleRecoil(ArrowLooseEvent event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            if (!(event.getBow().getItem() instanceof BowItem) || event.getCharge() >= 18) {
                RecoilHandler.applyRecoil(serverLevel, event.getBow(), event.getEntity());
            }
        }
    }

    public static void applyRecoil(ServerLevel level, ItemStack bow, LivingEntity entity) {
        float recoilValue = createEffectActivator(ModEnchantmentComponents.RECOIL_FORCE.get(), level)
                .setItemContext(bow)
                .countValue(bow, entity);
        if (recoilValue > 0) {
            float f = (float) Math.sqrt(recoilValue * 1.5f) * (-0.5F);
            float yRot = entity.getYRot();
            float xRot = entity.getXRot();
            float xPush = -Mth.sin(yRot * ((float) Math.PI / 180F)) * Mth.cos(xRot * ((float) Math.PI / 180F));
            float yPush = -Mth.sin(xRot * ((float) Math.PI / 180F));
            float zPush = Mth.cos(yRot * ((float) Math.PI / 180F)) * Mth.cos(xRot * ((float) Math.PI / 180F));
            float norm = Mth.sqrt(xPush * xPush + yPush * yPush + zPush * zPush);
            xPush *= f / norm;
            yPush *= f / norm;
            zPush *= f / norm;
            if (entity.onGround()) {
                xPush *= 0.5F;
                yPush *= 0.3F;
                zPush *= 0.5F;
            }

            entity.push(xPush, yPush, zPush);
            entity.hurtMarked = true;

            var particleDirection = new Vec3(xPush * (-0.5f), yPush * (-0.5f), zPush * (-0.5f));
            float particleAlpha = entity.onGround() ? 0.25f : 0.5f;
            spawnParticle(level, entity, particleDirection, particleAlpha, recoilValue);
        }
    }

    public static void spawnParticle(ServerLevel level, LivingEntity entity, Vec3 velocity, float alpha, float power) {
        ModParticleEffectTypes.RECOIL_PULSE.createEffect(entity)
                .at(entity.getEyePosition())
                .color(Color.WHITE)
                .customData(new RecoilPulseParticleEffect.RecoilPulseParticleEffectData(velocity, alpha, power))
                .spawn(level);
    }
}

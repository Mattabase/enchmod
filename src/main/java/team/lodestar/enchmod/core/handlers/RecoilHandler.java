package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.mutable.MutableFloat;
import team.lodestar.enchmod.effects.networked.RecoilPulseParticleEffect;
import team.lodestar.enchmod.registry.ModEnchantmentEffects;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;

import java.awt.*;

public class RecoilHandler {

    public static void spawnParticle(ServerLevel level, LivingEntity entity, Vec3 velocity, float alpha, float power) {
        ModParticleEffectTypes.RECOIL_PULSE.createEffect(entity)
                .at(entity.getEyePosition())
                .color(Color.WHITE)
                .customData(new RecoilPulseParticleEffect.RecoilRingParticleEffectData(velocity, alpha, power))
                .spawn(level);
    }

    public static void applyRecoil(ServerLevel level, ItemStack firedFromWeapon, LivingEntity entity) {
        float recoilValue = getRecoilValue(level, firedFromWeapon, entity);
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

            spawnParticle(level, entity, new Vec3( xPush * (-0.5f), yPush * (-0.5f), zPush * (-0.5f)), entity.onGround() ? 0.25f : 0.5f, recoilValue);
        }
    }

    public static float getRecoilValue(ServerLevel level, ItemStack firedFromWeapon, LivingEntity entity) {
        MutableFloat recoil = new MutableFloat(0);
        EnchantmentHelper.runIterationOnItem(firedFromWeapon, (enchantment, enchantmentLevel) -> modifyRecoilValue(recoil, enchantment.value(), level, enchantmentLevel, firedFromWeapon, entity));
        return recoil.getValue();
    }

    public static void modifyRecoilValue(MutableFloat recoil, Enchantment enchantment, ServerLevel level, int enchantmentLevel, ItemStack firedFromWeapon, Entity entity) {
        Enchantment.applyEffects(enchantment.getEffects(ModEnchantmentEffects.RECOIL.get()), Enchantment.itemContext(level, enchantmentLevel, firedFromWeapon), (p_346231_) -> recoil.setValue(p_346231_.process(enchantmentLevel, entity.getRandom(), recoil.getValue())));
    }
}

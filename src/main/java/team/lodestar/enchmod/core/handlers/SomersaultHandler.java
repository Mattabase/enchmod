package team.lodestar.enchmod.core.handlers;

import net.minecraft.core.HolderGetter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import team.lodestar.enchmod.client.FakeLootContext;
import team.lodestar.enchmod.common.data.attachment.SomersaultData;
import team.lodestar.enchmod.common.enchanting.effects.whirlwind.TriggerWhirlwindEffect;
import team.lodestar.enchmod.common.enchanting.helper.EnchantmentEffectCommonsHelper;
import team.lodestar.enchmod.common.enchanting.helper.EnchantmentEntityEffectHelper;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentEffects;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentKeys;

import java.util.List;

import static team.lodestar.enchmod.common.enchanting.helper.EnchantmentEntityEffectHelper.fetchEnchantmentEffectValues;

public class SomersaultHandler {

    public static void doSomersaultFlip(Entity entity, float launch, float recoil, float spinSpeed, ItemStack item) {
        Vec3 velocity = entity.getDeltaMovement();
        float yaw = (float) Math.toRadians(-entity.getYRot());
        double x = velocity.x() - Mth.sin(yaw) * recoil;
        double z = velocity.z() - Mth.cos(yaw) * recoil;
        velocity = new Vec3(x, launch, z);
        entity.setDeltaMovement(velocity);
        entity.hurtMarked = true;
        boolean whirlwind = false;
        if (ModEnchantmentKeys.hasEnchantment(entity.level(), ModEnchantmentKeys.WHIRLWIND, item)) {
            if (entity.hasData(ModAttachmentTypes.WHIRLWIND_DATA)) {
                var whirlwindData = entity.getData(ModAttachmentTypes.WHIRLWIND_DATA.get());
                if (whirlwindData.consumeWhirlwindCharges()) {
                    whirlwind = true;
                }
            }
        }
        entity.setData(ModAttachmentTypes.SOMERSAULT_DATA, new SomersaultData(spinSpeed, whirlwind));
    }

    public static void handleSomersault(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity entity)) return;
        if (!entity.hasData(ModAttachmentTypes.SOMERSAULT_DATA)) return;
        SomersaultData data = entity.getData(ModAttachmentTypes.SOMERSAULT_DATA);
        if (data.isGrounded() || entity.onGround() || entity.onClimbable() || entity.isInWater() || entity.isPassenger()) {
            if (data.incrementGroundTime()) {
                entity.removeData(ModAttachmentTypes.SOMERSAULT_DATA);
                return;
            }
        }
        if (entity.level().isClientSide) {
            data.updateAngle(entity.onGround());
        }
        else if (entity.level() instanceof ServerLevel serverLevel) {
            if (data.whirlwindActive() && data.incrementWhirlwindTime() && !data.isGrounded()) {
                var weapon = entity.getMainHandItem();
                var lookup = serverLevel.registryAccess().asGetterLookup();
                float[] values = fetchEnchantmentEffectValues(lookup, weapon, ModEnchantmentEffects.TRIGGER_WHIRLWIND.value(),
                        new float[]{2f, 1f});
                //Radius, Power
                WhirlwindHandler.triggerWhirlwind(serverLevel, weapon, entity, values[0], values[1] * 0.5f, true);
            }
        }
        entity.setData(ModAttachmentTypes.SOMERSAULT_DATA, data);
    }

    public static void enableSomersaultCrit(CriticalHitEvent event) {
        var attacker = event.getEntity();
        var target = event.getTarget();
        var weaponItem = attacker.getMainHandItem();
        //Slightly less strict attack strength scale requirement,
        // !onGround !onClimbable !inWater !isPassenger !isSprinting checks replaced with a check for somersault data
        if (ModEnchantmentKeys.hasEnchantment(attacker.level(), ModEnchantmentKeys.SOMERSAULT, weaponItem)) {
            boolean canCrit = EnchantmentEffectCommonsHelper.isChargedAttack(attacker, 0.75f)
                    && attacker.hasData(ModAttachmentTypes.SOMERSAULT_DATA)
                    && !attacker.hasEffect(MobEffects.BLINDNESS)
                    && target instanceof LivingEntity;
            if (!event.isCriticalHit()) {
                event.setCriticalHit(canCrit);
            }
        }
    }
}

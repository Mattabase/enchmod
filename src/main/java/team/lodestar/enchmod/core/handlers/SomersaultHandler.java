package team.lodestar.enchmod.core.handlers;

import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import team.lodestar.enchmod.common.data.attachment.SomersaultData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentKeys;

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
        if (ModEnchantmentKeys.hasEnchantment(entity.level(), ModEnchantmentKeys.WHIRLWIND, item))
            whirlwind = true;
        entity.setData(ModAttachmentTypes.SOMERSAULT_DATA, new SomersaultData(spinSpeed, whirlwind));
    }

    public static void handleSomersault(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity entity)) return;
        if (!entity.hasData(ModAttachmentTypes.SOMERSAULT_DATA)) return;
        SomersaultData data = entity.getData(ModAttachmentTypes.SOMERSAULT_DATA);
        if (entity.onGround() || entity.onClimbable() || entity.isInWater() || entity.isPassenger()) {
            data.incrementGroundTime();
            if (data.canBeRemoved()) {
                entity.removeData(ModAttachmentTypes.SOMERSAULT_DATA);
                return;
            }
        }
        if (entity.level().isClientSide) {
            data.updateAngle(entity.onGround());
        }
        entity.setData(ModAttachmentTypes.SOMERSAULT_DATA, data);
    }

    public static void enableSomersaultCrit(CriticalHitEvent event) {
        var entity = event.getEntity();
        var target = event.getTarget();
        var weaponItem = entity.getMainHandItem();
        //Slightly less strict attack strength scale requirement,
        // !onGround !onClimbable !inWater !isPassenger !isSprinting checks replaced with a check for somersault data
        if (ModEnchantmentKeys.hasEnchantment(entity.level(), ModEnchantmentKeys.SOMERSAULT, weaponItem)) {
            boolean canCrit = entity.getAttackStrengthScale(0) > 0.8f
                    && entity.hasData(ModAttachmentTypes.SOMERSAULT_DATA)
                    && !entity.hasEffect(MobEffects.BLINDNESS)
                    && target instanceof LivingEntity;
            if (!event.isCriticalHit()) {
                event.setCriticalHit(canCrit);
            }
        }
    }
}

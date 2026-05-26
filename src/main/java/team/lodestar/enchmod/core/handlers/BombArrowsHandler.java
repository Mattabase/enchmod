package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.level.ExplosionKnockbackEvent;
import team.lodestar.enchmod.common.data.attachment.projectile.ArrowProjectileData;
import team.lodestar.enchmod.common.data.attachment.projectile.EnchantedAspectData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModDamageTypeKeys;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.lodestone.helpers.DamageTypeHelper;
import team.lodestar.lodestone.helpers.SoundHelper;

public class BombArrowsHandler {

    public static final float ASPECT_POTENCY = 1.5f;

    public static void tickBombArrows(ServerLevel level, AbstractArrow arrow) {
        if (!arrow.inGround) return;
        if (!arrow.hasData(ModAttachmentTypes.ARROW_PROJECTILE_DATA)) return;

        var arrowData = arrow.getData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
        var bombData = arrowData.bombData;
        if (bombData == null) {
            return;
        }
        if (bombData.bombTimer++ == bombData.delay) {
            var aspectData = arrow.getData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA).copy(ASPECT_POTENCY);
            ItemStack weapon = arrow.firedFromWeapon == null ? ItemStack.EMPTY : arrow.firedFromWeapon;
            detonate(level, arrow.getOwner(), weapon, arrowData, aspectData, arrow.position(), InfinityHandler.isInfinityProjectile(arrow));
            arrow.remove(Entity.RemovalReason.DISCARDED);
        }
    }

    public static void applyBombAttachment(LivingDamageEvent.Post event, ServerLevel level) {
        LivingEntity target = event.getEntity();
        if (event.getSource().getDirectEntity() instanceof AbstractArrow arrow) {
            if (!arrow.hasData(ModAttachmentTypes.ARROW_PROJECTILE_DATA)) {
                return;
            }
            if (arrow.getPierceLevel() > 0) {
                return;
            }
            var data = arrow.getData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);

            if (data.bombData == null) {
                return;
            }
            arrow.getExistingData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA).ifPresent(EnchantedAspectData::disableNaturalTrigger);

            var bombAttachmentData = target.getData(ModAttachmentTypes.BOMB_ATTACHMENT_DATA);
            bombAttachmentData.addBombAttachment(arrow, target);
            target.syncData(ModAttachmentTypes.BOMB_ATTACHMENT_DATA);

            data.removeBomb();
            arrow.syncData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
        }
    }

    public static void tickBombAttachments(ServerLevel level, LivingEntity stuckTarget) {
        if (!stuckTarget.hasData(ModAttachmentTypes.BOMB_ATTACHMENT_DATA)) {
            return;
        }

        var data = stuckTarget.getData(ModAttachmentTypes.BOMB_ATTACHMENT_DATA);
        if (data.isEmpty()) {
            return;
        }
        boolean needsUpdate = data.tickBombAttachments(b -> {
            Entity attacker = level.getEntity(b.attacker());
            Vec3 explosionPosition = stuckTarget.position().add(0, stuckTarget.getBbHeight() / 2, 0).add(b.attachmentDirection().scale(-0.75f));
            detonate(level, attacker, b.weapon(), b.arrowData(), b.aspectData(), explosionPosition, b.isInfinity());
        });
        if (needsUpdate) {
            stuckTarget.syncData(ModAttachmentTypes.BOMB_ATTACHMENT_DATA);
        }
    }

    public static boolean preventArrowSticking(AbstractArrow arrow) {
        if (arrow.hasData(ModAttachmentTypes.ARROW_PROJECTILE_DATA)) {
            var data = arrow.getData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
            return data.bombData != null;
        }
        return false;
    }

    public static void detonate(ServerLevel level, Entity owner, ItemStack weapon,
                                ArrowProjectileData arrowData, EnchantedAspectData aspectData, Vec3 position, boolean isInfinity) {
        var damageSource = DamageTypeHelper.create(level, ModDamageTypeKeys.BOMB_ARROWS, owner);
        var bombData = arrowData.bombData;
        if (bombData == null) {
            throw new IllegalArgumentException("Bomb Arrow somehow detonated without bomb data.");
        }
        ExplosionHandler
                .createExplosion()
                .figureOutInfinity(level, weapon)
                .setAspectData(aspectData)
                .setOwner(owner)
                .spawnExplosion(level, damageSource, position, bombData.damage, bombData.radius);
        if (arrowData.bubbleData != null) {
            BubbleArrowsHandler.spawnAllBubbles(level, position, owner, aspectData, arrowData.bubbleData, isInfinity, 2f);
        }
        SoundHelper.playSound(owner, ModSoundEvents.BOMB_ARROW_DETONATION.get(), owner.getSoundSource(), 1.0f, 1.0f);
    }
}
package team.lodestar.enchmod.core.handlers;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.data.attachment.SuplexData;
import team.lodestar.enchmod.common.network.payloads.FrenzyCritParticleDataPayload;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModMobEffectTypes;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;

import java.util.UUID;

import static team.lodestar.enchmod.core.handlers.EnchantmentComponentHandler.createEffectActivator;

public class SuplexHandler {

    public static void applySuplex(ServerLevel level, LivingEntity attacker, LivingEntity target, ItemStack weapon) {
        float strength = createEffectActivator(ModEnchantmentComponents.SUPLEX_STRENGTH.get(), level)
            .setItemContext(weapon)
            .countValue(weapon, attacker);

        int duration = (int)createEffectActivator(ModEnchantmentComponents.SUPLEX_DURATION.get(), level)
                .setItemContext(weapon)
                .countValue(weapon, attacker);
        var movement = attacker.getDeltaMovement();
        if (attacker instanceof ServerPlayer player) {
            movement = player.getKnownMovement();
        }
        float horizontal = (float) Math.sqrt(movement.x * movement.x + movement.z * movement.z) + attacker.getSpeed();
        float vertical = (float) Math.sqrt(movement.y * movement.y);
        float speed = horizontal * 0.6f + vertical * 0.4f;
        var direction = attacker.getLookAngle();
        if (vertical > 0.1f) {
            float change = movement.y > 0 ? 0.5f : -0.5f;
            direction = direction.add(0, change, 0).normalize();
        }
        float suplexStrength = strength * speed;
        if (target.isBaby()) {
            suplexStrength *= 3;
        }
        SuplexData data = new SuplexData(suplexStrength, duration, direction, attacker.getUUID());
        target.setData(ModAttachmentTypes.SUPLEX_DATA, data);
    }

    public static void handleSuplex(EntityTickEvent event) {
        if (!(event.getEntity() instanceof LivingEntity entity)) return;
        if (!(entity.level() instanceof ServerLevel level)) return;
        if (!entity.hasData(ModAttachmentTypes.SUPLEX_DATA)) return;

        SuplexData data = entity.getData(ModAttachmentTypes.SUPLEX_DATA);

        boolean expired = data.decrementDuration();

        Vec3 push = data.getVelocity();
        Vec3 velocity = entity.getDeltaMovement();
        velocity = velocity.add(push);
        velocity = velocity.normalize().scale(push.length());
        entity.setDeltaMovement(velocity);

        Entity attacker = level.getEntity(data.getAttacker());
        if (attacker != null && attacker.isAlive()) {
            data.interpolateDirection(attacker.getLookAngle());
        }

        if (expired) {
            entity.removeData(ModAttachmentTypes.SUPLEX_DATA);
        }
    }
}
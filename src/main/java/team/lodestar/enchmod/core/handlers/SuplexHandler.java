package team.lodestar.enchmod.core.handlers;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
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
        float speed = Math.min((float)attacker.getDeltaMovement().length(), 1.0f);
        SuplexData data = new SuplexData(strength * speed, duration, attacker.getViewVector(1.0F).normalize(), attacker.getUUID());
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
            Vec3 lookVec = attacker.getViewVector(1.0F).normalize();
            data.interpolateDirection(lookVec);
        }

        if (expired) {
            entity.removeData(ModAttachmentTypes.SUPLEX_DATA);
        }
    }
}
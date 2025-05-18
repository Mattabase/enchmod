package team.lodestar.enchmod.common.enchanting.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import net.minecraft.network.protocol.game.*;
import net.minecraft.server.level.*;
import net.minecraft.util.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.decoration.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.item.enchantment.effects.*;
import net.minecraft.world.phys.*;

import java.util.*;
import java.util.function.*;

public record RadialKnockbackEffect(LevelBasedValue force) implements EnchantmentEntityEffect {

    public static final MapCodec<RadialKnockbackEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("force").forGetter(RadialKnockbackEffect::force)
    ).apply(obj, RadialKnockbackEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        LivingEntity attacker = item.owner();
        if (attacker == null) {
            return;
        }
        level.levelEvent(2013, entity.getOnPos(), 750);
        var area = entity.getBoundingBox().inflate(3.5);
        level.getEntitiesOfClass(LivingEntity.class, area, knockbackPredicate(attacker, entity))
                .forEach(target -> {
                    Vec3 vec3 = target.position().subtract(entity.position());
                    double d0 = getKnockbackPower(attacker, target, vec3);
                    Vec3 vec31 = vec3.normalize().scale(d0);
                    if (d0 > 0.0) {
                        target.push(vec31.x, 0.7F, vec31.z);
                        if (target instanceof ServerPlayer serverplayer) {
                            serverplayer.connection.send(new ClientboundSetEntityMotionPacket(serverplayer));
                        }
                    }
                });
    }

    @Override
    public MapCodec<RadialKnockbackEffect> codec() {
        return CODEC;
    }

    private static Predicate<LivingEntity> knockbackPredicate(LivingEntity attacker, Entity target) {
        return entity -> {
            if (entity.isSpectator()) {
                return false;
            }
            if (entity == attacker || entity == target) {
                return false;
            }
            if (attacker.isAlliedTo(entity)) {
                return false;
            }
            if (entity instanceof TamableAnimal tamableanimal && tamableanimal.isTame() && attacker.getUUID().equals(tamableanimal.getOwnerUUID())) {
                return false;
            }
            if (entity instanceof ArmorStand armorstand && armorstand.isMarker()) {
                return false;
            }
            return target.distanceTo(entity) <= 3.5;
        };
    }

    private static double getKnockbackPower(LivingEntity attacker, LivingEntity entity, Vec3 entityPos) {
        return (3.5 - entityPos.length())
                * 0.7F
                * (double) (attacker.fallDistance > 5.0F ? 2 : 1)
                * (1.0 - entity.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
    }
}


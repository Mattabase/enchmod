package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import team.lodestar.enchmod.common.data.attachment.ArrowProjectileData;
import team.lodestar.enchmod.common.entity.AcidDroplet;
import team.lodestar.enchmod.common.network.effects.GrowthParticleEffect;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.lodestone.helpers.SoundHelper;

import java.awt.*;

public class AcidRainHandler {

    public static final Color ACID_COLOR = new Color(55, 232, 74);

    public static void countAcidRain(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof AbstractArrow arrow)) return;
        if (!(arrow.level() instanceof ServerLevel level)) return;
        if (arrow.inGround) return;
        if (!arrow.hasData(ModAttachmentTypes.ARROW_PROJECTILE_DATA)) return;

        var data = arrow.getData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
        float dropletInterval = data.acidDropletInterval.getValue();
        int dropletLimit = Mth.floor(data.acidDropletLimit.getValue());
        if (dropletInterval <= 0 || dropletLimit <= 0) return;

        int counter = data.acidRainCounter;
        if (counter < dropletLimit) {
            var lastPos = new Vec3(arrow.xOld, arrow.yOld, arrow.zOld);
            var currentPos = arrow.position();
            double movedDistance = currentPos.distanceTo(lastPos);
            data.acidRainDistance += movedDistance;
            double threshold = (counter + 2f) * dropletInterval;
            if (data.acidRainDistance > threshold) {
                spawnAcidDroplet(arrow);
                data.increaseAcidRainCounter();
            }
        }
    }

    public static void spawnAcidDroplet(Entity entity) {
        Level level = entity.level();
        SoundHelper.playSound(entity, ModSoundEvents.ACID_RAIN_DRIP.get(), 4f, 1f);
        AcidDroplet droplet = new AcidDroplet(level, entity.position());
        level.addFreshEntity(droplet);
    }
}

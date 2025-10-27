package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import team.lodestar.enchmod.common.entity.AcidDroplet;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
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
        int acidLimit = Mth.floor(data.acidLimit.getValue());
        int acidDuration = Mth.floor(data.acidDuration.getValue());
        if (acidDuration <= 0 || acidLimit <= 0) return;

        int counter = data.acidRainCounter;
        if (counter < acidLimit) {
            var lastPos = new Vec3(arrow.xOld, arrow.yOld, arrow.zOld);
            var currentPos = arrow.position();
            double movedDistance = currentPos.distanceTo(lastPos);
            data.acidRainDistance += movedDistance;

            if (data.acidRainDistance > 2f) {
                if (data.acidRainDistance > counter + 2f) {
                    data.increaseAcidRainCounter();
                }
                var start = lastPos.subtract(arrow.getDeltaMovement());
                var end = currentPos.add(arrow.getDeltaMovement());
                float upwardsOffset = 0;
                boolean invisible = false;
                for (int i = 0; i < 10; i++) {
                    float delta = i / 10f;
                    var lerp = start.lerp(end, delta);
                    int x = Mth.floor(lerp.x);
                    int z = Mth.floor(lerp.z);
                    if (data.checkAcid(x, z)) {
                        double y = lerp.y;
                        var acid = spawnAcidDroplet(arrow, acidDuration, x, y, z, invisible);
                        if (invisible) {
                            continue;
                        }
                        SoundHelper.playSound(acid, ModSoundEvents.ACID_RAIN_DRIP.get(), 4f, 1f);
                        invisible = true;
                    }
                }
            }
        }
    }

    public static AcidDroplet spawnAcidDroplet(Entity entity, int acidLifetime, int acidX, float acidY, int acidZ, boolean invisible) {
        var level = entity.level();
        var position = new Vec3(entity.getX(), acidY, entity.getZ());
        var droplet = new AcidDroplet(level, position, acidLifetime, acidX, acidZ);
        droplet.setInvisible(invisible);
        level.addFreshEntity(droplet);
        return droplet;
    }
}

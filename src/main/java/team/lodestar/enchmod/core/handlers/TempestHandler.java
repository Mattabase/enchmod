package team.lodestar.enchmod.core.handlers;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;

import java.util.List;

import static team.lodestar.enchmod.core.handlers.EnchantmentComponentHandler.createEffectActivator;

public class TempestHandler {

    public static void blockHitTempest(LivingShieldBlockEvent event) {
        var player = event.getEntity();
        var source = event.getDamageSource().getDirectEntity();
        if (source == null || !event.getBlocked()) return;

        var shield = player.getMainHandItem().is(Items.SHIELD) ? player.getMainHandItem()
                : player.getOffhandItem().is(Items.SHIELD) ? player.getOffhandItem()
                : null;

        if (shield == null || (int) createEffectActivator(ModEnchantmentComponents.TEMPEST.get(), (ServerLevel) player.level())
                .setItemContext(shield)
                .countValue(shield, player) <= 0) return;

        ServerLevel level = (ServerLevel) player.level();

        Vec3 dirToPlayer = player.position().subtract(source.position()).normalize();

        Vec3 particlePos = source.position().add(dirToPlayer.scale(0.5));

        level.sendParticles(
                ParticleTypes.GUST,
                particlePos.x(),
                particlePos.y() + source.getBbHeight() / 2.0,
                particlePos.z(),
                1, 0.0, 0.0, 0.0, 0.0
        );

        Vec3 pushDir = dirToPlayer.scale(-1);
        source.setDeltaMovement(pushDir.scale(1.2f));

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.WIND_CHARGE_BURST, player.getSoundSource(), 1f, 1f);
    }



    private static List<Entity> getExplosionAffectedEntities(Level level, Entity source, Vec3 pos, float radius) {
        double f2 = radius * 2.0;
        int k1 = Mth.floor(pos.x - f2 - 1.0);
        int l1 = Mth.floor(pos.x + f2 + 1.0);
        int i2 = Mth.floor(pos.y - f2 - 1.0);
        int i1 = Mth.floor(pos.y + f2 + 1.0);
        int j2 = Mth.floor(pos.z - f2 - 1.0);
        int j1 = Mth.floor(pos.z + f2 + 1.0);
        return level.getEntities(source, new AABB(k1, i2, j2, l1, i1, j1));
    }
}

package team.lodestar.enchmod.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.UUID;

public class ClientHelper {

    public static LivingEntity findTarget(Level level, UUID uuid) {
        if (level instanceof ClientLevel clientLevel) {
            if (clientLevel.getEntities().get(uuid) instanceof LivingEntity target) {
                return target;
            }
        }
        return null;
    }
}

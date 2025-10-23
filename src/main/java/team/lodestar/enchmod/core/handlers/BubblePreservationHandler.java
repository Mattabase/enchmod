package team.lodestar.enchmod.core.handlers;

import net.minecraft.network.protocol.game.*;
import net.minecraft.server.level.*;
import net.minecraft.util.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.network.bundle.*;
import team.lodestar.enchmod.common.data.attachment.*;
import team.lodestar.enchmod.common.network.payloads.*;
import team.lodestar.enchmod.registry.*;

import java.util.*;

public class BubblePreservationHandler {

    public static void addToBubble(ItemEntity entity, int lifetime, float velocity) {
        var data = entity.getData(ModAttachmentTypes.BUBBLE_ITEM_DATA);
        data.placeInBubble(lifetime, velocity);
        entity.setNoGravity(true);
        entity.setDeltaMovement(entity.getDeltaMovement().multiply(0.3f, 0.4f, 0.3f));
    }

    @SuppressWarnings("UnstableApiUsage")
    public static void syncBubble(Entity entity, PacketAndPayloadAcceptor<ClientGamePacketListener> acceptor) {
        if (entity instanceof ItemEntity) {
            var optional = entity.getExistingData(ModAttachmentTypes.BUBBLE_ITEM_DATA);
            if (optional.isPresent()) {
                var data = optional.get();
                if (data.isBubbled()) {
                    acceptor.accept(new SyncBubbleItemDataPayload(entity.getId(), data));
                }
            }
        }
    }

    public static void markNearbyBubbles(Player player) {
        if (player.level() instanceof ServerLevel level) {
            if (level.getGameTime() % 40L == 0) {
                var radius = getRadiusForBubblePickup(player);
                var items = level.getEntitiesOfClass(ItemEntity.class, radius);
                for (ItemEntity entity : items) {
                    var data = entity.getData(ModAttachmentTypes.BUBBLE_ITEM_DATA);
                    if (data.isBubbled()) {
                        var owner = data.getBubbleOwner(level);
                        if (owner == null) {
                            data.setBubbleOwner(player.getUUID());
                            continue;
                        }
                        if (owner.isAlive()) {
                            var itemPosition = entity.position().add(0, entity.getBbHeight() / 2f, 0);
                            var currentOwnerPosition = owner.position().add(0, owner.getBbHeight() / 2f, 0);
                            var newOwnerPosition = player.position().add(0, player.getBbHeight() / 2f, 0);
                            double distanceToOwner = currentOwnerPosition.subtract(itemPosition).length();
                            double distanceToNewOwner = newOwnerPosition.subtract(itemPosition).length();
                            if (distanceToOwner > distanceToNewOwner) {
                                data.setBubbleOwner(player.getUUID());
                            }
                        }
                    }
                }
            }
        }
    }

    public static void tick(ItemEntity entity) {
        if (entity.level() instanceof ServerLevel level) {
            var optional = entity.getExistingData(ModAttachmentTypes.BUBBLE_ITEM_DATA);
            if (optional.isPresent()) {
                var data = optional.get();
                if (data.tick(level, entity)) {
                    entity.removeData(ModAttachmentTypes.BUBBLE_ITEM_DATA);
                    entity.setNoGravity(false);
                }
            }
        }
    }

    public static AABB getRadiusForBubblePickup(Player player){
        AABB radius;
        var playerAABB = player.getBoundingBox();
        var vehicle = player.getVehicle();
        if (vehicle != null && !vehicle.isRemoved()) {
            radius = playerAABB.minmax(vehicle.getBoundingBox()).inflate(1f, 0f, 1f);
        } else {
            radius = playerAABB.inflate(1f, 0.5f, 1f);
        }
        return radius.inflate(3f);
    }
}
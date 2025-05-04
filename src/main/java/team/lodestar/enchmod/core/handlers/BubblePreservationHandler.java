package team.lodestar.enchmod.core.handlers;

import net.minecraft.client.*;
import net.minecraft.server.level.*;
import net.minecraft.tags.*;
import net.minecraft.util.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.item.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.event.entity.*;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.network.*;
import team.lodestar.enchmod.common.data.attachment.*;
import team.lodestar.enchmod.common.data.component.*;
import team.lodestar.enchmod.common.network.*;
import team.lodestar.enchmod.registry.*;
import team.lodestar.enchmod.registry.key.*;
import team.lodestar.lodestone.helpers.*;

import java.util.*;

public class BubblePreservationHandler {

    public static void addToBubble(ItemEntity entity, float bubblePower) {
        var data = createBubbleData(bubblePower);
        entity.setData(ModAttachmentTypes.BUBBLE_ITEM_DATA, data);
        entity.setNoGravity(true);
    }

    public static void syncBubble(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof ItemEntity entity) {
            if (entity.level() instanceof ServerLevel level) {
                var data = entity.getData(ModAttachmentTypes.BUBBLE_ITEM_DATA);
                if (data.isBubbled()) {
                    PacketDistributor.sendToPlayersTrackingChunk(level, level.getChunk(entity.blockPosition()).getPos(), new SyncBubbleItemDataPayload(entity.getId(), data));
                }
            }
        }
    }

    public static void markNearbyBubbles(Player player) {
        if (player.level() instanceof ServerLevel level) {
            if (level.getGameTime() % 40L == 0) {
                AABB aabb;
                if (player.isPassenger() && !player.getVehicle().isRemoved()) {
                    aabb = player.getBoundingBox().minmax(player.getVehicle().getBoundingBox()).inflate(1.0, 0.0, 1.0);
                } else {
                    aabb = player.getBoundingBox().inflate(1.0, 0.5, 1.0);
                }
                aabb = aabb.inflate(3, 2, 3);
                List<Entity> list = level.getEntities(player, aabb);
                for (Entity entity : list) {
                    if (entity instanceof ItemEntity itemEntity) {
                        final BubbleItemData data = itemEntity.getData(ModAttachmentTypes.BUBBLE_ITEM_DATA);
                        if (data.isBubbled()) {
                            if (data.getOwner() == null) {
                                data.setOwner(player.getUUID());
                                return;
                            }
                            Entity owner = level.getEntity(data.getOwner());
                            if (owner != null && owner.isAlive()) {
                                var itemPosition = itemEntity.position().add(0, itemEntity.getBbHeight() / 2f, 0);
                                var ownerPosition = owner.position().add(0, owner.getBbHeight() / 2f, 0);
                                var newOwnerPosition = player.position().add(0, player.getBbHeight() / 2f, 0);
                                float distanceToOwner = (float) ownerPosition.subtract(itemPosition).length();
                                float distanceToNewOwner = (float) newOwnerPosition.subtract(itemPosition).length();
                                if (distanceToOwner > distanceToNewOwner) {
                                    data.setOwner(player.getUUID());
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public static void tick(ItemEntity entity) {
        final BubbleItemData data = entity.getData(ModAttachmentTypes.BUBBLE_ITEM_DATA);
        if (data.isBubbled()) {
            data.tick();
            entity.setDeltaMovement(entity.getDeltaMovement().multiply(0.98f, 0.9f, 0.98f));
            if (entity.level() instanceof ServerLevel level) {
                if (data.getOwner() != null) {
                    var owner = level.getEntity(data.getOwner());
                    if (owner != null) {
                        var itemPos = entity.position().add(0, entity.getBbHeight() / 2f, 0);
                        var ownerPos = owner.position().add(0, owner.getBbHeight() / 2f, 0);
                        var direction = ownerPos.subtract(itemPos).normalize();
                        var itemVelocity = entity.getDeltaMovement();
                        double scalar = Mth.clamp(itemVelocity.length(), 0.5f, 2);
                        entity.setDeltaMovement(itemVelocity.add(direction.scale(data.getVelocity() / scalar * 0.02f)));
                    }
                }
            }
            entity.hurtMarked = true;
        }
    }

    public static BubbleItemData createBubbleData(float bubblePower) {
        return new BubbleItemData(0, (int) (600 * bubblePower), 0.08f * bubblePower);
    }
}
package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.data.attachment.projectile.CommonProjectileData;
import team.lodestar.enchmod.common.data.attachment.projectile.EnchantedAspectData;
import team.lodestar.enchmod.common.data.attachment.projectile.data.BubbleArrowData;
import team.lodestar.enchmod.common.entity.SoftAndWetBubble;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentKeys;
import team.lodestar.lodestone.modules.core.easing.*;
import team.lodestar.lodestone.modules.toolkit.enchanting.LodestoneEnchantmentDataHelper;

public class BubbleArrowsHandler {

    public static void tickBubbleArrows(ServerLevel level, AbstractArrow arrow) {
        if (!arrow.inGround) return;
        if (!arrow.hasData(ModAttachmentTypes.ARROW_PROJECTILE_DATA)) return;

        trySpawnBubble(level, arrow, false, true);
    }

    public static void trySpawnBubble(ServerLevel level, AbstractArrow arrow, boolean forceSpawn, boolean reduceStock) {
        var data = arrow.getData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
        var bubbleData = data.bubbleData;
        if (bubbleData == null) {
            return;
        }
        if (data.bombData != null) {
            //Bomb arrows manually triggers bubbles
            return;
        }
        if (bubbleData.spawnedBubbles < bubbleData.count) {
            if (forceSpawn || bubbleData.bubbleTimer++ >= 4) {
                bubbleData.bubbleTimer = 0;
                if (reduceStock) {
                    bubbleData.spawnedBubbles++;
                }
                spawnBubble(level, arrow, bubbleData);
            }
        }
    }

    public static void spawnAllBubbles(ServerLevel level, Vec3 position, Entity owner,
                                       EnchantedAspectData aspectData, BubbleArrowData bubbleData,
                                       boolean isInfinity, float bubbleMultiplier) {
        int spawnedAmount = Mth.floor(bubbleData.count * bubbleMultiplier);
        createBubble()
                .copyData(aspectData)
                .setOwner(owner)
                .setInfinity(isInfinity)
                .spawnBubbles(level, position, bubbleData.damage, bubbleData.lifetime, spawnedAmount);
        bubbleData.spawnedBubbles += spawnedAmount;
    }

    public static void spawnBubble(ServerLevel level, AbstractArrow arrow, BubbleArrowData data) {
        var direction = arrow.getLookAngle();
        var bubblePosition = arrow.position().add(0, 0.25f, 0).subtract(direction.scale(0.25f));
        var bubbleVelocity = direction.scale(-0.2f);
        createBubble()
                .copyData(arrow)
                .setOwner(arrow.getOwner())
                .figureOutInfinity(arrow)
                .spawnBubble(level, bubblePosition, bubbleVelocity, data.damage, data.lifetime);
    }

    public static BubbleSpawner createBubble() {
        return new BubbleSpawner();
    }

    public static class BubbleSpawner {
        public Entity owner;
        public CommonProjectileData commonData;
        public EnchantedAspectData aspectData;
        public boolean isInfinity;
        public int delay = -1;
        public boolean addUpwardsVelocity = true;

        public BubbleSpawner setOwner(Entity owner) {
            this.owner = owner;
            return this;
        }

        public BubbleSpawner copyData(Entity aspectBearer) {
            return copyData(aspectBearer.getData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA))
                    .copyData(aspectBearer.getData(ModAttachmentTypes.COMMON_PROJECTILE_DATA));
        }

        public BubbleSpawner copyData(ItemStack aspectBearer) {
            return copyData(new EnchantedAspectData(aspectBearer));
        }

        public BubbleSpawner copyData(CommonProjectileData commonData) {
            this.commonData = commonData;
            return this;
        }

        public BubbleSpawner copyData(EnchantedAspectData aspectData) {
            this.aspectData = aspectData;
            return this;
        }

        public BubbleSpawner figureOutInfinity(ServerLevel level, ItemStack stack) {
            if (LodestoneEnchantmentDataHelper.getEnchantmentLevel(level, Enchantments.INFINITY, stack) > 0) {
                return setInfinity(true);
            }
            return this;
        }
        public BubbleSpawner figureOutInfinity(Entity entity) {
            if (entity instanceof InfinityHandler.IInfinityState infinity) {
                return setInfinity(infinity.isInfinitySourced());
            }
            return this;
        }

        public BubbleSpawner setInfinity(boolean infinity) {
            isInfinity = infinity;
            return this;
        }

        public BubbleSpawner setDelay(int delay) {
            this.delay = delay;
            return this;
        }

        public BubbleSpawner noUpwardsVelocity() {
            addUpwardsVelocity = false;
            return this;
        }

        public void spawnBubbles(ServerLevel level, Vec3 center, float bubbleDamage, float bubbleLifetime, int bubbleCount) {
            for (int i = 0; i < bubbleCount; i++) {
                double angle = i * 6.28f / bubbleCount;
                float v = 0.25f;
                Vec3 velocity = new Vec3(Math.sin(angle) * v, v, Math.cos(angle) * v);
                var position = center.add(velocity.scale(2f));
                spawnBubble(level, position, velocity, bubbleDamage, bubbleLifetime);
            }
        }

        public void spawnBubble(ServerLevel level, Vec3 bubblePosition, Vec3 bubbleVelocity, float bubbleDamage, float bubbleLifetime) {
            var random = level.getRandom();
            float speed = Easing.QUAD_IN_OUT.asWeighedRandom(random, 1.5f, 3f);
            var spawnDelay = delay > 0 ? delay : Easing.SINE_IN_OUT.asWeighedRandom(random, 2, 8);
            int lifetime = Mth.floor(bubbleLifetime * Easing.SINE_IN_OUT.asWeighedRandom(random, 0.8f, 1.2f));
            var bubble = new SoftAndWetBubble(level, bubblePosition, bubbleVelocity, owner,
                    speed, bubbleDamage, lifetime, spawnDelay, isInfinity);
            if (commonData != null) {
                bubble.setData(ModAttachmentTypes.COMMON_PROJECTILE_DATA, commonData);
            }
            if (aspectData != null) {
                bubble.setData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA, aspectData.copy(0.5f));
            }
            if (addUpwardsVelocity) {
                bubble.setDeltaMovement(
                        Easing.SINE_IN_OUT.asWeighedRandom(level.random, -0.1f, 0.1f),
                        Easing.SINE_IN_OUT.asWeighedRandom(level.random, 0.2f, 0.4f),
                        Easing.SINE_IN_OUT.asWeighedRandom(level.random, -0.1f, 0.1f)
                );
            }
            level.addFreshEntity(bubble);
            bubble.hurtMarked = true;
        }
    }
}
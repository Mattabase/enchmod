package team.lodestar.enchmod.core.handlers;

import com.mojang.datafixers.util.Either;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.data.attachment.projectile.AspectProjectileData;
import team.lodestar.enchmod.common.data.attachment.projectile.data.aspect.FireAspectData;
import team.lodestar.enchmod.common.entity.SoftAndWetBubble;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentKeys;
import team.lodestar.lodestone.helpers.RandomHelper;

import java.util.Optional;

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
        float bubbleDamage = bubbleData.damage;
        int bubbleLifetime = bubbleData.lifetime;

        if (bubbleData.spawnedBubbles < bubbleData.count) {
            if (forceSpawn || bubbleData.bubbleTimer++ >= 4) {
                bubbleData.bubbleTimer = 0;
                if (reduceStock) {
                    bubbleData.spawnedBubbles++;
                }
                spawnBubble(level, arrow, bubbleDamage, bubbleLifetime);
            }
        }
    }

    public static void spawnBubble(ServerLevel level, AbstractArrow arrow, float bubbleDamage, float bubbleLifetime) {
        var direction = arrow.getLookAngle();
        var bubblePosition = arrow.position().add(0, 0.25f, 0).subtract(direction.scale(0.25f));
        var bubbleVelocity = direction.scale(-0.2f);
        createBubble()
                .setAspectBearer(arrow)
                .setOwner(arrow.getOwner())
                .figureOutInfinity(arrow)
                .spawnBubble(level, bubblePosition, bubbleVelocity, bubbleDamage, bubbleLifetime);
    }

    public static BubbleSpawner createBubble() {
        return new BubbleSpawner();
    }

    public static class BubbleSpawner {
        public Entity owner;
        public Either<Entity, ItemStack> aspectBearer;
        public boolean isInfinity;
        public int delay = -1;
        public boolean addUpwardsVelocity = true;

        public BubbleSpawner setOwner(Entity owner) {
            this.owner = owner;
            return this;
        }

        public BubbleSpawner setAspectBearer(Entity aspectBearer) {
            this.aspectBearer = Either.left(aspectBearer);
            return this;
        }

        public BubbleSpawner setAspectBearer(ItemStack aspectBearer) {
            this.aspectBearer = Either.right(aspectBearer);
            return this;
        }

        public BubbleSpawner figureOutInfinity(ServerLevel level, ItemStack stack) {
            if (ModEnchantmentKeys.getEnchantmentLevel(level, Enchantments.INFINITY, stack) > 0) {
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

        public void spawnBubble(ServerLevel level, Vec3 bubblePosition, Vec3 bubbleVelocity, float bubbleDamage, float bubbleLifetime) {
            float speed = RandomHelper.randomBetween(level.getRandom(), 1.5f, 3f);
            var spawnDelay = delay > 0 ? delay : RandomHelper.randomBetween(level.getRandom(), 2, 8);
            int lifetime = Mth.floor(bubbleLifetime * RandomHelper.randomBetween(level.getRandom(), 0.8f, 1.2f));
            var bubble = new SoftAndWetBubble(level, bubblePosition, bubbleVelocity, owner,
                    speed, bubbleDamage, lifetime, spawnDelay, isInfinity);
            if (aspectBearer != null) {
                Optional<AspectProjectileData> aspectData = aspectBearer.map(
                        entity -> entity.getExistingData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA),
                        item -> Optional.of(new AspectProjectileData(item))
                );
                aspectData.ifPresent(data -> bubble.setData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA, data.copy(0.5f)));
            }
            if (addUpwardsVelocity) {
                bubble.setDeltaMovement(
                        RandomHelper.randomBetween(level.random, -0.1f, 0.1f),
                        RandomHelper.randomBetween(level.random, 0.2f, 0.4f),
                        RandomHelper.randomBetween(level.random, -0.1f, 0.1f)
                );
            }
            level.addFreshEntity(bubble);
            bubble.hurtMarked = true;
        }
    }
}
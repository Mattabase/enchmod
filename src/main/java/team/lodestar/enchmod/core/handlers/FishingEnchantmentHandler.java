package team.lodestar.enchmod.core.handlers;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import team.lodestar.enchmod.common.network.effects.PullHookParticleEffect;
import team.lodestar.enchmod.common.network.effects.marathon.MarathonPuntParticleEffect;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;
import team.lodestar.lodestone.helpers.SoundHelper;
import team.lodestar.lodestone.modules.core.easing.Easing;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;

import java.awt.*;
import java.util.Collection;
import java.util.Collections;

import static team.lodestar.lodestone.modules.toolkit.enchanting.LodestoneEnchantmentEffectActivator.createEffectActivator;

public class FishingEnchantmentHandler {

    public static ObjectArrayList<ItemStack> adjustFishingLoot(ObjectArrayList<ItemStack> loot, FishingHook hook, ItemStack rod, LootParams params, LootTable lootTable) {
        if (!(hook.level() instanceof ServerLevel level)) {
            return loot;
        }
        var player = hook.getPlayerOwner();
        if (player == null) {
            return loot;
        }
        ObjectArrayList<ItemStack> adjusted = loot.clone();
        adjusted.addAll(triggerTwinCatch(level, player, hook, rod, params, lootTable));
        return adjusted;
    }

    public static Collection<ItemStack> triggerTwinCatch(ServerLevel level, Player player, FishingHook hook, ItemStack rod, LootParams params, LootTable lootTable) {
        float twinCatchValue = createEffectActivator(ModEnchantmentComponents.TWIN_CATCH_CHANCE.get(), level).setItemContext().countValue(rod, player);
        if (twinCatchValue > 0) {
            if (level.random.nextFloat() <= twinCatchValue) {
                SoundHelper.playSound(hook, ModSoundEvents.TRIGGER_TWIN_CATCH.get(), 1.0f, 1.0f);
                var particlePos = hook.position().add(new Vec3(0f, 0.05f, 0f));
                int fix = 5;
                while ((fix > 0) && (level.isWaterAt(new BlockPos((int) particlePos.x(), (int) particlePos.y(), (int) particlePos.z())))) {
                    fix--;
                    particlePos = new Vec3(particlePos.x(), Math.ceil(particlePos.y()) + 0.05f, particlePos.z());
                }
                ModParticleEffectTypes.TWIN_CATCH.createEffect(particlePos)
                        .color(Color.WHITE)
                        .spawn(level);
                return lootTable.getRandomItems(params);
            }
        }
        return Collections.emptyList();
    }

    public static Vec3 modifyHookVelocity(FishingHook hook, Player player, Vec3 velocity) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return velocity;
        }
        var level = serverPlayer.serverLevel();
        var rod = player.getMainHandItem();
        if (!rod.is(Tags.Items.TOOLS_FISHING_ROD)) {
            rod = player.getOffhandItem();
        }

        float bobberVelocity = 1 + createEffectActivator(ModEnchantmentComponents.BOBBER_VELOCITY.get(), level).setItemContext().countValue(rod, player);
        return velocity.scale(bobberVelocity);
    }

    public static boolean triggerPullHook(FishingHook hook, Player player, Entity entity, ItemStack rod) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return false;
        }
        var level = serverPlayer.serverLevel();
        float pullHookVelocity = createEffectActivator(ModEnchantmentComponents.PULL_HOOK_VELOCITY.get(), level).setItemContext().countValue(rod, player);
        if (!(pullHookVelocity > 0)) {
            return false;
        }
        float pitch = Easing.SINE_IN_OUT.asWeighedRandom(hook.getRandom(), 0.8f, 1.2f);
        SoundHelper.playSound(hook, ModSoundEvents.TRIGGER_PULL_HOOK.get(), 0.5f, pitch);
        SoundHelper.playSound(player, ModSoundEvents.TRIGGER_PULL_HOOK.get(), 0.5f, pitch);
        Vec3 distance = new Vec3(hook.getX() - player.getX(), hook.getY() - player.getY(), hook.getZ() - player.getZ());
        float horizontal = 0.15f * pullHookVelocity;
        float vertical = 0.2f * pullHookVelocity;
        float yBonus = 0.1f;
        var velocity = distance.normalize().scale(distance.length()+2).multiply(horizontal, vertical, horizontal).add(0, yBonus, 0);
        player.push(velocity);
        serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(serverPlayer));

        var color = ColorParticleData.createGrayParticleColor(entity.getRandom(), 0.8f, 1f);
        ModParticleEffectTypes.PULL_HOOK.createEffect(player)
                .customData(new PullHookParticleEffect.PullHookParticleEffectData(player.getId()))
                .color(color)
                .spawn(level);

        return true;
    }
}
package team.lodestar.enchmod.core.handlers;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;
import team.lodestar.lodestone.helpers.SoundHelper;
import team.lodestar.lodestone.modules.core.easing.Easing;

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
                float pitch = Easing.SINE_IN_OUT.asWeighedRandom(hook.getRandom(), 0.9f, 1.1f);
                SoundHelper.playSound(hook, ModSoundEvents.TRIGGER_TWIN_CATCH.get(), 1.0f, pitch);
                return lootTable.getRandomItems(params);
            }
        }
        return Collections.emptyList();
    }

    public static boolean triggerPullHook(FishingHook hook, Player player, Entity entity, ItemStack rod) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return false;
        }
        var level = serverPlayer.serverLevel();
        float pullHookVelocity = createEffectActivator(ModEnchantmentComponents.PULL_HOOK_VELOCITY.get(), level).setItemContext().countValue(rod, player);
        if (pullHookVelocity > 0) {
            float pitch = Easing.SINE_IN_OUT.asWeighedRandom(hook.getRandom(), 0.8f, 1.2f);
            SoundHelper.playSound(hook, ModSoundEvents.TRIGGER_PULL_HOOK.get(), 0.5f, pitch);
            SoundHelper.playSound(player, ModSoundEvents.TRIGGER_PULL_HOOK.get(), 0.5f, pitch);
            Vec3 distance = new Vec3(hook.getX() - player.getX(), hook.getY() - player.getY(), hook.getZ() - player.getZ());
            var velocity = distance.normalize().scale(distance.length()+2).scale(0.15 * pullHookVelocity);
            player.push(velocity);
            serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(serverPlayer));
            return true;
        }
        return false;
    }
}
package team.lodestar.enchmod.core.handlers;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.network.effects.MagicBarrierParticleEffect;
import team.lodestar.enchmod.common.network.effects.PetrifyingGazeParticleEffect;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;
import team.lodestar.lodestone.systems.rendering.VFXBuilders;

import java.awt.*;

//TODO add death message (refer to doc)
public class MagicBarrierHandler {

    private static final ResourceLocation TEXTURE = EnchMod.path("textures/gui/sprites/hud/magic_barrier.png");

    public static void tickMagicBarrier(ServerLevel level, LivingEntity living) {
        if (!hasBarrierChestplate(living)) return;
        var data = living.getData(ModAttachmentTypes.COOLDOWN_DATA);
        int length = data.barrierCooldownLength;
        if (length <= 0) return;
        if (data.barrierCooldown == 0) {
            spawnParticle(level, living);
            living.syncData(ModAttachmentTypes.COOLDOWN_DATA);
            return;
        }

        data.barrierCooldown--;
    }

    public static void handleDamageReduction(LivingDamageEvent.Pre event) {
        LivingEntity living = event.getEntity();
        if (living.level() instanceof ServerLevel) {
            if (!hasBarrierChestplate(living)) {
                return;
            }
            var data = living.getData(ModAttachmentTypes.COOLDOWN_DATA);
            if (data.barrierCooldown == 0) {
                float oldDamage = event.getNewDamage();
                float damageToReduce = (75F * oldDamage) / 100F;
                event.setNewDamage(oldDamage - damageToReduce);
                data.barrierCooldown = data.barrierCooldownLength;
                living.syncData(ModAttachmentTypes.COOLDOWN_DATA);
            }
        }

    }

    //TODO: This needs to be in a dedicated class, you can't reference Minecraft or other rendering thingies without the server complaining lest this be loaded
    public static void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        var minecraft = Minecraft.getInstance();
        var poseStack = guiGraphics.pose();
        if (!minecraft.options.hideGui) {
            var player = minecraft.player;
            if (player == null) return;
            if (!player.isCreative() && !player.isSpectator()) {
                var data = player.getData(ModAttachmentTypes.COOLDOWN_DATA);
                float armor = (float) player.getAttribute(Attributes.ARMOR).getValue();
                if (data.barrierCooldown == 0 && armor > 0 && hasBarrierChestplate(player)) {
                    int left = guiGraphics.guiWidth() / 2 - 91;
                    int top = guiGraphics.guiHeight() - minecraft.gui.leftHeight;

                    int armorOffset = (int) Math.ceil(armor / 2.0f) * 8 - 8;

                    poseStack.pushPose();
                    var builder = VFXBuilders.createScreen();
                    builder.setPositionWithWidth(left + armorOffset , top + 9, 9, 11);
                    builder.setShader(GameRenderer::getPositionTexShader).setTexture(TEXTURE).blit(poseStack);
                    poseStack.popPose();
                }
            }
        }
    }

    public static void spawnParticle(ServerLevel level, LivingEntity owner) {
        ModParticleEffectTypes.MAGIC_BARRIER.createEffect(owner)
                .at(owner.getHitbox().getCenter())
                .color(ColorParticleData.create(Color.WHITE))
                .customData(new MagicBarrierParticleEffect.MagicBarrierParticleEffectData(owner.getUUID()))
                .spawn(level);
    }

    public static boolean hasBarrierChestplate(LivingEntity entity) {
        ItemStack stack = entity.getItemBySlot(EquipmentSlot.CHEST);
        if (stack.isEmpty()) return false;
        return EnchantmentHelper.has(stack, ModEnchantmentComponents.HAS_MAGIC_BARRIER.get());
    }

}

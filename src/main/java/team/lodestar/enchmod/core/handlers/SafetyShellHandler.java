package team.lodestar.enchmod.core.handlers;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;
import team.lodestar.lodestone.systems.rendering.VFXBuilders;

//TODO add death message (refer to doc)
public class SafetyShellHandler {
    private static final ResourceLocation TEXTURE = EnchMod.path("textures/gui/sprites/hud/safety_shell.png");

    public static void tickSafetyShell(ServerLevel level, LivingEntity living) {
        if (!hasShellChestplate(living)) return;
        var data = living.getData(ModAttachmentTypes.COOLDOWN_DATA);
        int length = data.shellCooldownLength;
        if (length <= 0) return;
        if (data.shellCooldown == 0) {
            living.syncData(ModAttachmentTypes.COOLDOWN_DATA);
            return;
        }

        data.shellCooldown--;
    }

    public static void handleDamageReduction(LivingDeathEvent event) {
        LivingEntity living = event.getEntity();
        DamageSource source = event.getSource();
        if (living.level() instanceof ServerLevel) {
            if (source.is(Tags.DamageTypes.IS_TECHNICAL)) return;
            if (!hasShellChestplate(living)) return;
            if (source.is(DamageTypes.FALL)) return;

            var data = living.getData(ModAttachmentTypes.COOLDOWN_DATA);
            if (data.shellCooldown == 0) {
                event.setCanceled(true);
                living.setHealth(1.0F);
                data.shellCooldown = data.shellCooldownLength;
                living.syncData(ModAttachmentTypes.COOLDOWN_DATA);
            }
        }
    }

    public static boolean hasShellChestplate(LivingEntity entity) {
        ItemStack stack = entity.getItemBySlot(EquipmentSlot.CHEST);
        if (stack.isEmpty()) return false;
        return EnchantmentHelper.has(stack, ModEnchantmentComponents.HAS_SAFETY_SHELL.get());
    }

    public static class Client {
        public static void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
            var minecraft = Minecraft.getInstance();
            var poseStack = guiGraphics.pose();
            if (!minecraft.options.hideGui) {
                var player = minecraft.player;
                if (player == null) return;
                if (!player.isCreative() && !player.isSpectator()) {
                    var data = player.getData(ModAttachmentTypes.COOLDOWN_DATA);
                    float currentHealth = player.getHealth();
                    if (data.shellCooldown == 0 && hasShellChestplate(player)) {
                        int left = guiGraphics.guiWidth() / 2 - 91;
                        int top = guiGraphics.guiHeight() - minecraft.gui.leftHeight;
                        poseStack.pushPose();
                        var builder = VFXBuilders.createScreen();
                        builder.setPositionWithWidth(left, top + 20, 9, 9);
                        builder.setShader(GameRenderer::getPositionTexShader).setTexture(TEXTURE).blit(poseStack);
                        poseStack.popPose();
                    }
                }
            }
        }
    }
}

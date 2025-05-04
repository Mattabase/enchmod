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
import team.lodestar.enchmod.common.data.attachment.*;
import team.lodestar.enchmod.common.data.component.*;
import team.lodestar.enchmod.registry.*;
import team.lodestar.enchmod.registry.key.*;
import team.lodestar.lodestone.helpers.*;

import java.util.*;

public class BubblePreservationHandler {

    public static void addToBubble(Entity entity, float bubblePower) {
        if (entity instanceof ItemEntity itemEntity) {
            addToBubbleWithOwner(itemEntity, Minecraft.getInstance().player, bubblePower); //TODO: Replace with owner search I guess
        }
    }

    public static void addToBubbleWithOwner(ItemEntity entity, LivingEntity owner, float bubblePower) {
        entity.setData(ModAttachmentTypes.BUBBLE_ITEM_DATA, createBubbleData(owner, bubblePower));
        entity.setNoGravity(true);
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
                        entity.hurtMarked = true;
                    }
                }
            }
        }
    }

    public static BubbleItemData createBubbleData(LivingEntity owner, float bubblePower) {
        return new BubbleItemData(0, (int) (600*bubblePower), 0.08f * bubblePower, owner.getUUID());
    }
}

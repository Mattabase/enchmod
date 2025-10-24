package team.lodestar.enchmod.registry;

import net.minecraft.core.registries.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.*;
import net.neoforged.neoforge.event.entity.*;
import net.neoforged.neoforge.registries.*;
import team.lodestar.enchmod.*;
import team.lodestar.enchmod.core.handlers.vanilla.DrawSpeedHandler;
import team.lodestar.enchmod.core.handlers.vanilla.SweepAttackHandler;
import team.lodestar.lodestone.systems.attribute.*;

import static team.lodestar.lodestone.registry.common.LodestoneAttributes.*;

@EventBusSubscriber()
public class ModAttributeTypes {
    public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(BuiltInRegistries.ATTRIBUTE, EnchMod.MOD_ID);

    public static final DeferredHolder<Attribute, Attribute> JUMPING_EXHAUSTION = registerAttribute(ATTRIBUTES,
            LodestoneRangedAttribute.create(EnchMod.path("jumping_exhaustion"), 1.0D, 0.0D, 2048.0D)
                    .forcePercentageDisplay().setSyncable(true));
    public static final DeferredHolder<Attribute, Attribute> SWIMMING_EXHAUSTION = registerAttribute(ATTRIBUTES,
            LodestoneRangedAttribute.create(EnchMod.path("swimming_exhaustion"), 1.0D, 0.0D, 2048.0D)
                    .forcePercentageDisplay().setSyncable(true));
    public static final DeferredHolder<Attribute, Attribute> SPRINTING_EXHAUSTION = registerAttribute(ATTRIBUTES,
            LodestoneRangedAttribute.create(EnchMod.path("sprinting_exhaustion"), 1.0D, 0.0D, 2048.0D)
                    .forcePercentageDisplay().setSyncable(true));

    public static final DeferredHolder<Attribute, Attribute> DRAW_SPEED = registerAttribute(ATTRIBUTES,
            LodestoneRangedAttribute.create(EnchMod.path("draw_speed"), 0.0D, 0.0D, 2048.0D)
                    .setAsBaseAttribute(DrawSpeedHandler.BASE_DRAW_SPEED).forcePercentageDisplay().setSyncable(true));

    public static final DeferredHolder<Attribute, Attribute> SWEEPING_DAMAGE_RADIUS = registerAttribute(ATTRIBUTES,
            LodestoneRangedAttribute.create(EnchMod.path("sweeping_damage_radius"), 0.0D, 0.0D, 2048.0D)
                    .setAsBaseAttribute(SweepAttackHandler.BASE_SWEEP_RADIUS).setSyncable(true));

    public static final DeferredHolder<Attribute, Attribute> EATING_SPEED = registerAttribute(ATTRIBUTES,
            LodestoneRangedAttribute.create(EnchMod.path("eating_speed"), 1.0D, 0.0D, 2048.0D)
                    .forcePercentageDisplay().setSyncable(true));

    public static final DeferredHolder<Attribute, Attribute> DETECTION_RADIUS = registerAttribute(ATTRIBUTES,
            LodestoneRangedAttribute.create(EnchMod.path("detection_radius"), 1.0D, 0.0D, 2048.0D)
                    .forcePercentageDisplay().setSyncable(true));

    public static final DeferredHolder<Attribute, Attribute> PETRIFICATION_SLOWDOWN = registerAttribute(ATTRIBUTES,
            LodestoneRangedAttribute.create(EnchMod.path("petrification_slowdown"), 0.0D, 0.0D, 2048.0D)
                    .forcePercentageDisplay().setSyncable(true));

    @SubscribeEvent
    public static void modifyEntityAttributes(EntityAttributeModificationEvent event) {
        event.getTypes().forEach(e -> {
            for (DeferredHolder<Attribute, ? extends Attribute> entry : ATTRIBUTES.getEntries()) {
                event.add(e, entry);
            }
        });
    }
}
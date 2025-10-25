package team.lodestar.enchmod.registry;

import net.minecraft.core.registries.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.*;
import net.neoforged.neoforge.event.entity.*;
import net.neoforged.neoforge.registries.*;
import team.lodestar.enchmod.*;
import team.lodestar.enchmod.core.handlers.attribute.ArrowStuffHandler;
import team.lodestar.enchmod.core.handlers.attribute.SweepAttackHandler;
import team.lodestar.lodestone.systems.attribute.*;

import static team.lodestar.lodestone.registry.common.LodestoneAttributes.*;

@EventBusSubscriber()
public class ModAttributeTypes {
    public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(BuiltInRegistries.ATTRIBUTE, EnchMod.MOD_ID);

    public static final DeferredHolder<Attribute, Attribute> JUMPING_EXHAUSTION = registerAttribute(ATTRIBUTES,
            LodestoneRangedAttribute.create(EnchMod.path("jumping_exhaustion"), 1.0D, 0.0D, 2048.0D)
                    .forcePercentageDisplay().setSentiment(Attribute.Sentiment.NEGATIVE).setSyncable(true));
    public static final DeferredHolder<Attribute, Attribute> SWIMMING_EXHAUSTION = registerAttribute(ATTRIBUTES,
            LodestoneRangedAttribute.create(EnchMod.path("swimming_exhaustion"), 1.0D, 0.0D, 2048.0D)
                    .forcePercentageDisplay().setSentiment(Attribute.Sentiment.NEGATIVE).setSyncable(true));
    public static final DeferredHolder<Attribute, Attribute> SPRINTING_EXHAUSTION = registerAttribute(ATTRIBUTES,
            LodestoneRangedAttribute.create(EnchMod.path("sprinting_exhaustion"), 1.0D, 0.0D, 2048.0D)
                    .forcePercentageDisplay().setSentiment(Attribute.Sentiment.NEGATIVE).setSyncable(true));

    public static final DeferredHolder<Attribute, Attribute> ARROW_DAMAGE = registerAttribute(ATTRIBUTES,
            LodestoneRangedAttribute.create(EnchMod.path("arrow_damage"), 0.0D, 0.0D, 2048.0D)
                    .setAsBaseAttribute(ArrowStuffHandler.BASE_ARROW_DAMAGE).setSyncable(true));

    public static final DeferredHolder<Attribute, Attribute> ARROW_VELOCITY = registerAttribute(ATTRIBUTES,
            LodestoneRangedAttribute.create(EnchMod.path("arrow_velocity"), 0.0D, 0.0D, 2048.0D)
                    .setAsBaseAttribute(ArrowStuffHandler.BASE_ARROW_VELOCITY).setSyncable(true));

    public static final DeferredHolder<Attribute, Attribute> DRAW_SPEED = registerAttribute(ATTRIBUTES,
            LodestoneRangedAttribute.create(EnchMod.path("draw_speed"), 0.0D, 0.0D, 2048.0D)
                    .setAsBaseAttribute(ArrowStuffHandler.BASE_DRAW_SPEED).setSyncable(true));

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
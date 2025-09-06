package team.lodestar.enchmod.registry;

import net.minecraft.core.registries.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.*;
import net.neoforged.neoforge.event.entity.*;
import net.neoforged.neoforge.registries.*;
import team.lodestar.enchmod.*;
import team.lodestar.lodestone.systems.attribute.*;

import static team.lodestar.lodestone.registry.common.LodestoneAttributes.*;

@EventBusSubscriber(bus = EventBusSubscriber.Bus.MOD)
public class ModAttributeTypes {
    public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(BuiltInRegistries.ATTRIBUTE, EnchMod.MOD_ID);

    public static final DeferredHolder<Attribute, Attribute> EATING_SPEED = registerAttribute(ATTRIBUTES,
            LodestoneRangedAttribute.create(EnchMod.path("eating_speed"), 1.0D, 0.0D, 2048.0D).setAsBaseAttribute().forcePercentageDisplay().setSyncable(true));

    public static final DeferredHolder<Attribute, Attribute> STEALTH = registerAttribute(ATTRIBUTES,
            LodestoneRangedAttribute.create(EnchMod.path("stealth"), 1.0D, 0.0D, 2048.0D).setAsBaseAttribute().forcePercentageDisplay().setSyncable(true));

    public static final DeferredHolder<Attribute, Attribute> PETRIFYING_GAZE = registerAttribute(ATTRIBUTES,
            LodestoneRangedAttribute.create(EnchMod.path("petrifying_gaze"), 0.0D, 0.0D, 2048.0D).setAsBaseAttribute().forcePercentageDisplay().setSyncable(true));

    @SubscribeEvent
    public static void modifyEntityAttributes(EntityAttributeModificationEvent event) {
        event.getTypes().forEach(e -> {
            for (DeferredHolder<Attribute, ? extends Attribute> entry : ATTRIBUTES.getEntries()) {
                event.add(e, entry);
            }
        });
    }
}
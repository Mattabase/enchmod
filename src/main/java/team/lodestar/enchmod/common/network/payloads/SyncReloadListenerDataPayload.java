package team.lodestar.enchmod.common.network.payloads;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import team.lodestar.enchmod.common.enchanting.EnchantmentBoon;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.enchmod.common.enchanting.category.EnchantmentCategory;
import team.lodestar.enchmod.common.enchanting.value_display.DisplayTypes;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentData;
import team.lodestar.lodestone.systems.network.OneSidedPayloadData;

import java.util.List;

public class SyncReloadListenerDataPayload extends OneSidedPayloadData {

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncReloadListenerDataPayload> STREAM_CODEC =
            StreamCodec.composite(
                    EnchantmentBoon.LIST_STREAM_CODEC, p -> p.enchantmentBoons,
                    EnchantmentBrick.LIST_STREAM_CODEC, p -> p.enchantmentBricks,
                    EnchantmentCategory.LIST_STREAM_CODEC, p -> p.enchantmentCategories,
                    DisplayTypes.DisplayedAttribute.LIST_STREAM_CODEC, p -> p.displayedAttributes,
                    DisplayTypes.DisplayedValueComponent.LIST_STREAM_CODEC, p -> p.displayedValues,
                    DisplayTypes.DisplayedEntityEffect.LIST_STREAM_CODEC, p -> p.displayedEffects,
                    SyncReloadListenerDataPayload::new
            );

    private final List<EnchantmentBoon> enchantmentBoons;
    private final List<EnchantmentBrick> enchantmentBricks;
    private final List<EnchantmentCategory> enchantmentCategories;
    private final List<DisplayTypes.DisplayedAttribute> displayedAttributes;
    private final List<DisplayTypes.DisplayedValueComponent> displayedValues;
    private final List<DisplayTypes.DisplayedEntityEffect> displayedEffects;

    public SyncReloadListenerDataPayload() {
        this(ImmutableList.copyOf(ModEnchantmentData.ENCHANTMENT_BOONS.values()),
                ImmutableList.copyOf(ModEnchantmentData.ENCHANTMENT_BRICKS.values()),
                ImmutableList.copyOf(ModEnchantmentData.ENCHANTMENT_CATEGORIES.values()),
                ImmutableList.copyOf(ModEnchantmentData.DISPLAYED_ATTRIBUTES.values()),
                ImmutableList.copyOf(ModEnchantmentData.DISPLAYED_VALUE_COMPONENTS.values()),
                ImmutableList.copyOf(ModEnchantmentData.DISPLAYED_ENTITY_EFFECTS.values()));
    }

    public SyncReloadListenerDataPayload(List<EnchantmentBoon> enchantmentBoons, List<EnchantmentBrick> enchantmentBricks, List<EnchantmentCategory> enchantmentCategories, List<DisplayTypes.DisplayedAttribute> displayedAttributes, List<DisplayTypes.DisplayedValueComponent> displayedValues, List<DisplayTypes.DisplayedEntityEffect> displayedEffects) {
        this.enchantmentBoons = enchantmentBoons;
        this.enchantmentBricks = enchantmentBricks;
        this.enchantmentCategories = enchantmentCategories;
        this.displayedAttributes = displayedAttributes;
        this.displayedValues = displayedValues;
        this.displayedEffects = displayedEffects;
    }

    public static SyncReloadListenerDataPayload deserialize(RegistryFriendlyByteBuf buf) {
        return STREAM_CODEC.decode(buf);
    }

    @Override
    public void serialize(RegistryFriendlyByteBuf buf) {
        STREAM_CODEC.encode(buf, this);
    }

    @Override
    public void handle(IPayloadContext context) {
        var clientBoons = ModEnchantmentData.ENCHANTMENT_BOONS;
        var clientBricks = ModEnchantmentData.ENCHANTMENT_BRICKS;
        var clientCategories = ModEnchantmentData.ENCHANTMENT_CATEGORIES;

        var clientAttributeDisplay = ModEnchantmentData.DISPLAYED_ATTRIBUTES;
        var clientValueDisplay = ModEnchantmentData.DISPLAYED_VALUE_COMPONENTS;
        var clientEffectDisplay = ModEnchantmentData.DISPLAYED_ENTITY_EFFECTS;

        clientBoons.clear();
        for (EnchantmentBoon enchantmentBoon : enchantmentBoons) {
            var enchantment = enchantmentBoon.enchantment();
            var appropriated = new EnchantmentBoon(
                    appropriateHolder(enchantment, Registries.ENCHANTMENT),
                    enchantmentBoon.suitableItems(), enchantmentBoon.levelRequirements()
            );
            clientBoons.put(enchantment.getKey(), appropriated);
        }

        clientBricks.clear();
        for (EnchantmentBrick enchantmentBrick : enchantmentBricks) {
            var enchantment = enchantmentBrick.enchantment();
            var appropriated = new EnchantmentBrick(
                    appropriateHolder(enchantment, Registries.ENCHANTMENT),
                    enchantmentBrick.shape(), enchantmentBrick.icon()
            );
            clientBricks.put(enchantment.getKey(), appropriated);
        }

        clientCategories.clear();
        for (EnchantmentCategory enchantmentCategory : enchantmentCategories) {
            clientCategories.put(enchantmentCategory.id(), enchantmentCategory);
        }

        clientAttributeDisplay.clear();
        for (DisplayTypes.DisplayedAttribute displayedAttribute : displayedAttributes) {
            clientAttributeDisplay.put(displayedAttribute.attribute(), displayedAttribute);
        }

        clientValueDisplay.clear();
        for (DisplayTypes.DisplayedValueComponent displayedValue : displayedValues) {
            clientValueDisplay.put(displayedValue.valueComponent(), displayedValue);
        }

        clientEffectDisplay.clear();
        for (DisplayTypes.DisplayedEntityEffect displayedEffect : displayedEffects) {
            clientEffectDisplay.put(displayedEffect.entityEffect(), displayedEffect);
        }
    }

    @SuppressWarnings("DataFlowIssue")
    public <T> Holder.Reference<T> appropriateHolder(Holder<T> thing, ResourceKey<Registry<T>> registryKey) {
        var registryAccess = Minecraft.getInstance().level.registryAccess();
        Registry<T> registry = registryAccess.registry(registryKey).orElseThrow();
        return registry.getHolderOrThrow(thing.getKey());
    }
}
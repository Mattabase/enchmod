package team.lodestar.enchmod.common.network.payloads;

import com.google.common.collect.ImmutableList;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.network.connection.ConnectionType;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.data.attachment.BubbleItemData;
import team.lodestar.enchmod.common.enchanting.EnchantmentBoon;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.enchmod.common.enchanting.category.EnchantmentCategory;
import team.lodestar.enchmod.common.enchanting.modifier.DisplayTypes;
import team.lodestar.enchmod.core.listeners.EnchantmentBoonDataReloadListener;
import team.lodestar.enchmod.core.listeners.EnchantmentBrickDataReloadListener;
import team.lodestar.enchmod.core.listeners.EnchantmentCategoryDataReloadListener;
import team.lodestar.enchmod.core.listeners.EnchantmentModifierDisplayDataReloadListener;
import team.lodestar.lodestone.systems.network.OneSidedPayloadData;

import java.util.LinkedHashMap;
import java.util.List;

//TODO: Switch over to the Neoforge synced data attachment thing
public class SyncReloadListenerDataPayload extends OneSidedPayloadData {

    public static final StreamCodec<ByteBuf, SyncReloadListenerDataPayload> STREAM_CODEC =
            StreamCodec.composite(
                    EnchantmentBoon.LIST_STREAM_CODEC,
                    p -> p.enchantmentBoons,

                    EnchantmentBrick.DIRECT_LIST_STREAM_CODEC,
                    p -> p.enchantmentBricks,

                    EnchantmentCategory.LIST_STREAM_CODEC,
                    p -> p.enchantmentCategories,

                    DisplayTypes.DisplayedAttribute.LIST_STREAM_CODEC,
                    p -> p.displayedAttributes,

                    DisplayTypes.DisplayedValueComponent.LIST_STREAM_CODEC,
                    p -> p.displayedValues,

                    DisplayTypes.DisplayedEntityEffect.LIST_STREAM_CODEC,
                    p -> p.displayedEffects,

                    SyncReloadListenerDataPayload::new
            );
    private final List<EnchantmentBoon> enchantmentBoons;
    private final List<EnchantmentBrick> enchantmentBricks;
    private final List<EnchantmentCategory> enchantmentCategories;
    private final List<DisplayTypes.DisplayedAttribute> displayedAttributes;
    private final List<DisplayTypes.DisplayedValueComponent> displayedValues;
    private final List<DisplayTypes.DisplayedEntityEffect> displayedEffects;

    public SyncReloadListenerDataPayload() {
        this(EnchantmentBoonDataReloadListener.ENCHANTMENT_BOONS,
                ImmutableList.copyOf(EnchantmentBrickDataReloadListener.ENCHANTMENT_DATA.values()),
                ImmutableList.copyOf(EnchantmentCategoryDataReloadListener.CATEGORY_DATA.values()),
                ImmutableList.copyOf(EnchantmentModifierDisplayDataReloadListener.DISPLAYED_ATTRIBUTES.values()),
                ImmutableList.copyOf(EnchantmentModifierDisplayDataReloadListener.DISPLAYED_VALUE_COMPONENTS.values()),
                ImmutableList.copyOf(EnchantmentModifierDisplayDataReloadListener.DISPLAYED_ENTITY_EFFECTS.values()));
    }

    public SyncReloadListenerDataPayload(List<EnchantmentBoon> enchantmentBoons, List<EnchantmentBrick> enchantmentBricks, List<EnchantmentCategory> enchantmentCategories, List<DisplayTypes.DisplayedAttribute> displayedAttributes, List<DisplayTypes.DisplayedValueComponent> displayedValues, List<DisplayTypes.DisplayedEntityEffect> displayedEffects) {
        this.enchantmentBoons = enchantmentBoons;
        this.enchantmentBricks = enchantmentBricks;
        this.enchantmentCategories = enchantmentCategories;
        this.displayedAttributes = displayedAttributes;
        this.displayedValues = displayedValues;
        this.displayedEffects = displayedEffects;
    }

    public static SyncReloadListenerDataPayload deserialize(FriendlyByteBuf buf) {
        return STREAM_CODEC.decode(buf);
    }

    public void handle(IPayloadContext context) {
        var clientBoons = EnchantmentBoonDataReloadListener.ENCHANTMENT_BOONS;
        var clientBricks = EnchantmentBrickDataReloadListener.ENCHANTMENT_DATA;
        var clientCategories = EnchantmentCategoryDataReloadListener.CATEGORY_DATA;

        var clientAttributeDisplay = EnchantmentModifierDisplayDataReloadListener.DISPLAYED_ATTRIBUTES;
        var clientValueDisplay = EnchantmentModifierDisplayDataReloadListener.DISPLAYED_VALUE_COMPONENTS;
        var clientEffectDisplay = EnchantmentModifierDisplayDataReloadListener.DISPLAYED_ENTITY_EFFECTS;

        clientBoons.clear();
        clientBoons.addAll(enchantmentBoons);

        clientBricks.clear();
        for (EnchantmentBrick enchantmentBrick : enchantmentBricks) {
            ResourceKey<Enchantment> key = enchantmentBrick.enchantment().getKey();
            clientBricks.put(key, enchantmentBrick);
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

    @Override
    public void serialize(RegistryFriendlyByteBuf buf) {
        STREAM_CODEC.encode(buf, this);
    }
}
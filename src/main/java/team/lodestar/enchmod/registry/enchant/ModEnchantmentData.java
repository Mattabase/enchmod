package team.lodestar.enchmod.registry.enchant;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import team.lodestar.enchmod.common.enchanting.EnchantmentBoon;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.enchmod.common.enchanting.category.EnchantmentCategory;
import team.lodestar.enchmod.common.enchanting.conversion.EnchantmentConversion;
import team.lodestar.enchmod.common.enchanting.value_display.DisplayedAttribute;
import team.lodestar.enchmod.common.enchanting.value_display.DisplayedEntityEffect;
import team.lodestar.enchmod.common.enchanting.value_display.DisplayedValueComponent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class ModEnchantmentData {

    public static final Map<ResourceKey<Enchantment>, EnchantmentBrick> ENCHANTMENT_BRICKS = new HashMap<>();
//    public static final Map<ResourceKey<Enchantment>, EnchantmentBrick> ENCHANTMENT_BRICKS_REMOTE = new HashMap<>();

    public static final Map<ResourceKey<Enchantment>, EnchantmentBoon> ENCHANTMENT_BOONS = new HashMap<>();
//    public static final Map<ResourceKey<Enchantment>, EnchantmentBoon> ENCHANTMENT_BOONS_REMOTE = new HashMap<>();

    public static final Map<ResourceLocation, EnchantmentCategory> ENCHANTMENT_CATEGORIES = new LinkedHashMap<>();

    public static final ArrayList<EnchantmentConversion> ENCHANTMENT_CONVERSIONS = new ArrayList<>();

    public static final Map<Holder<Attribute>, DisplayedAttribute> DISPLAYED_ATTRIBUTES = new LinkedHashMap<>();

    public static final Map<DataComponentType<?>, DisplayedValueComponent> DISPLAYED_VALUE_COMPONENTS = new LinkedHashMap<>();

    public static final Map<MapCodec<? extends EnchantmentEntityEffect>, DisplayedEntityEffect> DISPLAYED_ENTITY_EFFECTS = new LinkedHashMap<>();

}

package team.lodestar.enchmod.datagen.enchantment.database.display;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.Enchantments;
import team.lodestar.enchmod.common.enchanting.value_display.DisplayedValueComponent;
import team.lodestar.enchmod.common.enchanting.value_display.math.OperationType;
import team.lodestar.enchmod.datagen.enchantment.database.dataentry.display.ValueComponentDisplayJsonBody;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;
import team.lodestar.lodestone.registry.common.tag.LodestoneItemTags;
import team.lodestar.wayward_attributes.registry.WaywardAttributeTypes;

import java.util.function.Supplier;

import static team.lodestar.enchmod.datagen.enchantment.EnchantmentDatagenSystemCommons.*;

public class EnchantmentValueEffectDisplayDatagenData {

    public static void init() {
        addValueDisplay(EnchantmentEffectComponents.DAMAGE_PROTECTION)
                .translation("Damage Resistance")
                .variant(Enchantments.PROTECTION, "Contact Damage Resistance")
                .variant(Enchantments.FEATHER_FALLING, "Fall Damage Resistance")
                .variant(Enchantments.BLAST_PROTECTION, "Blast Damage Resistance")
                .variant(Enchantments.PROJECTILE_PROTECTION, "Projectile Damage Resistance");

        addValueDisplay(EnchantmentEffectComponents.DAMAGE)
                .reader(c -> c
                        .name("arrow_damage", "Arrow Damage")
                        .filter(LodestoneItemTags.RANGED_ENCHANTABLE)
                        .baseAttribute(WaywardAttributeTypes.ARROW_DAMAGE)
                        .postProcessor(WaywardAttributeTypes.ARROW_VELOCITY, OperationType.MULTIPLY)
                        .effectivelyAnAttribute(true)
                )
                .reader(c -> c
                        .baseAttribute(Attributes.ATTACK_DAMAGE)
                        .effectivelyAnAttribute(true)
                )
                .translation("Attack Damage");

        addValueDisplay(EnchantmentEffectComponents.SMASH_DAMAGE_PER_FALLEN_BLOCK).translation("Density Damage Gain");
        addValueDisplay(EnchantmentEffectComponents.KNOCKBACK)
                .reader(c -> c.baseValue(1))
                .translation("Knockback Force");
        addValueDisplay(EnchantmentEffectComponents.ITEM_DAMAGE)
                .translation("Durability");
        addValueDisplay(EnchantmentEffectComponents.AMMO_USE).translation("Ammo Used");
        addValueDisplay(EnchantmentEffectComponents.PROJECTILE_PIERCING).translation("Pierce");
        addValueDisplay(EnchantmentEffectComponents.PROJECTILE_SPREAD)
                .reader(c -> c.baseValue(1)).translation("Spread");
        addValueDisplay(EnchantmentEffectComponents.PROJECTILE_COUNT)
                .reader(c -> c.baseValue(1)).translation("Projectiles");
        addValueDisplay(EnchantmentEffectComponents.TRIDENT_RETURN_ACCELERATION).translation("Trident Speed");
        addValueDisplay(EnchantmentEffectComponents.FISHING_TIME_REDUCTION).translation("Fishing Speed");
        addValueDisplay(EnchantmentEffectComponents.FISHING_LUCK_BONUS).translation("Fishing Luck");
        addValueDisplay(EnchantmentEffectComponents.BLOCK_EXPERIENCE)
                .reader(c -> c.baseValue(1)).translation("Experience Prospecting");
        addValueDisplay(EnchantmentEffectComponents.MOB_EXPERIENCE)
                .reader(c -> c.baseValue(1)).translation("Experience Looting");
        addValueDisplay(EnchantmentEffectComponents.REPAIR_WITH_XP).translation("XP Repair");
        addValueDisplay(EnchantmentEffectComponents.CROSSBOW_CHARGE_TIME).translation("Crossbow Draw Speed")
                .reader(c -> c.baseValue(1));

        addValueDisplay(ModEnchantmentComponents.ITEM_CONTEXT_MOB_EXPERIENCE)
                .reader(c -> c.baseValue(1)).translation("Experience Looting");
        addValueDisplay(ModEnchantmentComponents.FIRE_PROTECTION_IGNITE_DURATION).translation("Burn Time");
        addValueDisplay(ModEnchantmentComponents.BLAST_PROTECTION_EXPLOSION_RADIUS).translation("Blast Radius");
        addValueDisplay(ModEnchantmentComponents.BLAST_PROTECTION_EXPLOSION_DAMAGE).translation("Blast Damage");

        addValueDisplay(ModEnchantmentComponents.DEFINE_FIRE_ASPECT)
                .valueReader(r -> r.id("enchmod:fire_effect_duration"), "Burn Duration");
        addValueDisplay(ModEnchantmentComponents.DEFINE_FROST_ASPECT)
                .valueReader(r -> r.id("enchmod:frost_effect_duration"), "Enfrosted Duration")
                .valueReader(r -> r.id("enchmod:frost_statue_damage"), "Frost Statue Damage")
                .valueReader(r -> r.id("enchmod:frost_statue_duration"), "Frost Statue Lifespan");
        addValueDisplay(ModEnchantmentComponents.DEFINE_FLUX_ASPECT)
                .valueReader(r -> r.id("enchmod:flux_effect_duration"), "Enfluxed Duration")
                .valueReader(r -> r.id("enchmod:flux_effect_damage"), "Zap Damage")
                .valueReader(r -> r.id("enchmod:flux_effect_chain_radius"), "Zap Radius");

        addValueDisplay(ModEnchantmentComponents.RECOIL_FORCE).translation("Recoil Force");
        addValueDisplay(ModEnchantmentComponents.WIND_UP_COOLDOWN).translation("Effect Cooldown");
        addValueDisplay(ModEnchantmentComponents.BOBBER_VELOCITY).translation("Bobber Velocity")
                .reader(c -> c.baseValue(1));

        addValueDisplay(ModEnchantmentComponents.TWIN_CATCH_CHANCE).translation("Twin Catch Chance");
        addValueDisplay(ModEnchantmentComponents.PULL_HOOK_VELOCITY).translation("Reel-in");

        addValueDisplay(ModEnchantmentComponents.BOW_INACCURACY).translation("Innacuracy")
                .reader(c -> c.baseValue(1));

        addValueDisplay(ResourceLocation.parse("farmersdelight:backstabbing")).translation("Backstab Damage")
                .reader(c -> c.baseComponent(EnchantmentEffectComponents.DAMAGE));
    }

    public static <T> ValueComponentDisplayJsonBody addValueDisplay(Supplier<DataComponentType<T>> component) {
        return addValueDisplay(component.get());
    }

    public static <T> ValueComponentDisplayJsonBody addValueDisplay(DataComponentType<T> component) {
        return addValueDisplay(DisplayedValueComponent.getComponentId(component));
    }

    public static ValueComponentDisplayJsonBody addValueDisplay(ResourceLocation key) {
        return addData(key, ValueComponentDisplayJsonBody::new);
    }
}
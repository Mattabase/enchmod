package team.lodestar.enchmod.datagen;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.common.data.LanguageProvider;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.client.screen.enchanting.button.UpgradeButton;
import team.lodestar.enchmod.client.tooltip.enchantment.EnchantmentTooltipHelper;
import team.lodestar.enchmod.common.enchanting.category.EnchantmentCategory;
import team.lodestar.enchmod.datagen.enchantment.EnchantmentDatagenDatabase;
import team.lodestar.enchmod.registry.*;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;
import team.lodestar.lodestone.helpers.DataHelper;
import team.lodestar.wayward_attributes.registry.WaywardAttributeTypes;

import java.util.HashSet;

public class EnchmodLangDatagen extends LanguageProvider {

    public EnchmodLangDatagen(PackOutput gen) {
        super(gen, EnchMod.MODID, "en_us");
    }

    @Override
    protected void addTranslations() {
        var items = new HashSet<>(ModItems.ITEMS.getEntries());
        var sounds = new HashSet<>(ModSoundEvents.SOUNDS.getEntries());
        var effects = new HashSet<>(ModMobEffectTypes.EFFECT_TYPES.getEntries());
        var attributes = new HashSet<>(ModAttributeTypes.ATTRIBUTES.getEntries());
        var entities = new HashSet<>(ModEntityTypes.ENTITY_TYPES.getEntries());

        DataHelper.takeAll(items, i -> i.get() instanceof BlockItem && !(i.get() instanceof ItemNameBlockItem));
        items.forEach(i -> {
            String name = i.get().getDescriptionId().replaceFirst("item\\.enchmod\\.", "");
            name = DataHelper.toTitleCase(name, "_");
            add(i.get().getDescriptionId(), name);
        });

        sounds.forEach(s -> {
            String name = correctSoundName(s.getId().getPath()).replaceAll("_", " ");
            name = name.substring(0, 1).toUpperCase() + name.substring(1);
            add(EnchMod.MODID + ".subtitle." + s.getId().getPath(), name);
        });

        effects.forEach(e -> {
            var name = DataHelper.toTitleCase(makeProperEnglish(e.getId().getPath()), "_");
            add("effect." + EnchMod.MODID + "." + e.getId().getPath(), name);
        });

        attributes.forEach(a -> {
            String name = DataHelper.toTitleCase(a.getId().getPath(), "_");
            add("attribute.name." + EnchMod.MODID + "." + BuiltInRegistries.ATTRIBUTE.getKey(a.get()).getPath(), name);
        });

        entities.forEach(e -> addEntityType(e, simpleTranslation(BuiltInRegistries.ENTITY_TYPE.getKey(e.get()).getPath())));

        for (EnchantmentDatagenDatabase.EnchantmentDatagenData lang : EnchantmentDatagenDatabase.DATA.values()) {
            lang.addLang(this);
        }

        add(UpgradeButton.UPGRADE, "Channel experience into your gear to enhance it:");
        add(EnchantmentTooltipHelper.MAGIC_CAPACITY, "Magic Capacity: %2$s");
        add(EnchantmentTooltipHelper.comparison(EnchantmentTooltipHelper.MAGIC_CAPACITY), "Magic Capacity: %1$s >> %2$s");

        addCategoryNames();
        addAttributeModifierKeys();
        addValueComponentModifierKeys();
        addEntityEffectModifierKeys();

        add("enchmod.container.enchant.reroll", "Stocks new Enchantments to pick from");
        add("enchmod.container.enchant.reroll.bookshelves", "Bookshelves Stock More");

        add("enchmod.container.empty_tome", "An Empty Book, It's Magic Spent");
    }

    public void addCategoryNames() {
        addCategoryName("axe", "Axes");
        addCategoryName("boots", "Boots");
        addCategoryName("bow", "Bows");
        addCategoryName("brush", "Brushes");
        addCategoryName("category_order", "Category Order");
        addCategoryName("chestplate", "Chestplates");
        addCategoryName("compass", "Compasses");
        addCategoryName("crossbow", "Crossbows");
        addCategoryName("elytra", "Elytras");
        addCategoryName("fishing_rod", "Fishing Rods");
        addCategoryName("helmet", "Helmets");
        addCategoryName("hoe", "Hoes");
        addCategoryName("igniter", "Igniters");
        addCategoryName("leggings", "Leggings");
        addCategoryName("mace", "Maces");
        addCategoryName("pickaxe", "Pickaxes");
        addCategoryName("scythe", "Scythes");
        addCategoryName("shears", "Shears");
        addCategoryName("shield", "Shields");
        addCategoryName("shovel", "Shovels");
        addCategoryName("sword", "Swords");
        addCategoryName("trident", "Tridents");
    }

    public void addAttributeModifierKeys() {
        //Attribute Effects
        addModifierKey(Attributes.ARMOR, "Armor");
        addModifierKey(Attributes.ARMOR_TOUGHNESS, "Armor Toughness");
        addModifierKey(Attributes.ATTACK_DAMAGE, "Attack Damage");
        addModifierKey(Attributes.ATTACK_SPEED, "Attack Speed");
        addModifierKey(Attributes.BLOCK_BREAK_SPEED, "Block Break Speed");
        addModifierKey(Attributes.BLOCK_INTERACTION_RANGE, "Block Interaction Range");
        addModifierKey(Attributes.BURNING_TIME, "Burn Time");
        addModifierKey(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, "Explosion Knockback Resistance");
        addModifierKey(Attributes.ENTITY_INTERACTION_RANGE, "Entity Interaction Range");
        addModifierKey(Attributes.FALL_DAMAGE_MULTIPLIER, "Fall Damage Multiplier");
        addModifierKey(Attributes.GRAVITY, "Gravity");
        addModifierKey(Attributes.JUMP_STRENGTH, "Jump Strength");
        addModifierKey(Attributes.KNOCKBACK_RESISTANCE, "Knockback Resistance");
        addModifierKey(Attributes.MAX_HEALTH, "Max Health");
        addModifierKey(Attributes.MINING_EFFICIENCY, "Mining Efficiency");
        addModifierKey(Attributes.MOVEMENT_SPEED, "Movement Speed");
        addModifierKey(Attributes.OXYGEN_BONUS, "Oxygen Bonus");
        addModifierKey(Attributes.SAFE_FALL_DISTANCE, "Safe Fall Distance");
        addModifierKey(Attributes.SCALE, "Scale");
        addModifierKey(Attributes.SNEAKING_SPEED, "Sneaking Speed");
        addModifierKey(Attributes.STEP_HEIGHT, "Step Height");
        addModifierKey(Attributes.SUBMERGED_MINING_SPEED, "Submerged Mining Speed");
        addModifierKey(Attributes.SWEEPING_DAMAGE_RATIO, "Sweeping Damage");
        addModifierKey(Attributes.WATER_MOVEMENT_EFFICIENCY, "Water Movement Efficiency");

        //Modded Attribute Effects
        addModifierKey(WaywardAttributeTypes.ARROW_DAMAGE, "Arrow Damage");
        addModifierKey(WaywardAttributeTypes.ARROW_VELOCITY, "Arrow Velocity");
        addModifierKey(WaywardAttributeTypes.DRAW_SPEED, "Draw Speed");
        addModifierKey(WaywardAttributeTypes.SWEEPING_DAMAGE_RADIUS, "Sweep Radius");

        addModifierKey(WaywardAttributeTypes.EATING_SPEED, "Eating Speed");
        addModifierKey(WaywardAttributeTypes.DETECTION_RADIUS, "Detection Radius");
        addModifierKey(ModAttributeTypes.PETRIFICATION_SLOWDOWN, "Petrification Slowdown");
    }

    public void addValueComponentModifierKeys() {
        addModifierKey(EnchantmentEffectComponents.DAMAGE_PROTECTION, "Protection");
        addModifierKey(EnchantmentEffectComponents.DAMAGE_PROTECTION, Enchantments.PROTECTION, "Physical Damage Resistance");
        addModifierKey(EnchantmentEffectComponents.DAMAGE_PROTECTION, Enchantments.FEATHER_FALLING, "Fall Damage Resistance");
        addModifierKey(EnchantmentEffectComponents.DAMAGE_PROTECTION, Enchantments.BLAST_PROTECTION, "Blast Damage Resistance");
        addModifierKey(EnchantmentEffectComponents.DAMAGE_PROTECTION, Enchantments.PROJECTILE_PROTECTION, "Projectile Damage Resistance");

        addModifierKey(EnchantmentEffectComponents.DAMAGE, "Attack Damage");
        addModifierKey(EnchantmentEffectComponents.DAMAGE, "ranged_damage", "Arrow Damage");

        addModifierKey(EnchantmentEffectComponents.SMASH_DAMAGE_PER_FALLEN_BLOCK, "Density Damage Gain");
        addModifierKey(EnchantmentEffectComponents.KNOCKBACK, "Knockback Strength");
        addModifierKey(EnchantmentEffectComponents.ITEM_DAMAGE, "Durability");
        addModifierKey(EnchantmentEffectComponents.AMMO_USE, "Ammo Used");
        addModifierKey(EnchantmentEffectComponents.PROJECTILE_PIERCING, "Pierce");
        addModifierKey(EnchantmentEffectComponents.PROJECTILE_SPREAD, "Spread");
        addModifierKey(EnchantmentEffectComponents.PROJECTILE_COUNT, "Projectiles");
        addModifierKey(EnchantmentEffectComponents.TRIDENT_RETURN_ACCELERATION, "Trident Speed");
        addModifierKey(EnchantmentEffectComponents.FISHING_TIME_REDUCTION, "Fishing Speed");
        addModifierKey(EnchantmentEffectComponents.FISHING_LUCK_BONUS, "Fishing Luck");
        addModifierKey(EnchantmentEffectComponents.BLOCK_EXPERIENCE, "Experience Prospecting");
        addModifierKey(EnchantmentEffectComponents.MOB_EXPERIENCE, "Experience Looting");
        addModifierKey(EnchantmentEffectComponents.REPAIR_WITH_XP, "Mending");
        addModifierKey(EnchantmentEffectComponents.CROSSBOW_CHARGE_TIME, "Crossbow Draw Speed");

        addModifierKey(ModEnchantmentComponents.ITEM_CONTEXT_MOB_EXPERIENCE.get(), "Experience Looting");

        addModifierKey(ModEnchantmentComponents.FIRE_PROTECTION_IGNITE_DURATION.get(), "Ignite Duration");
        addModifierKey(ModEnchantmentComponents.BLAST_PROTECTION_EXPLOSION_RADIUS.get(), "Retaliatory Explosion Radius");
        addModifierKey(ModEnchantmentComponents.BLAST_PROTECTION_EXPLOSION_DAMAGE.get(), "Retaliatory Explosion Damage");

        addModifierKey("enchmod:fire_effect_duration", "Ignite Duration");
        addModifierKey("enchmod:frost_effect_duration", "Frost Duration");
        addModifierKey("enchmod:frost_statue_damage", "Frost Statue Damage");
        addModifierKey("enchmod:frost_statue_duration", "Frost Statue Duration");
        addModifierKey("enchmod:flux_effect_duration", "Flux Duration");
        addModifierKey("enchmod:flux_effect_damage", "Chain Damage");
        addModifierKey("enchmod:flux_effect_chain_radius", "Chain Radius");

        addModifierKey(ModEnchantmentComponents.RECOIL_FORCE.get(), "Recoil Force");
        addModifierKey(ModEnchantmentComponents.BOW_AUTOFIRE_DELAY.get(), "Autofire Delay");
        addModifierKey(ModEnchantmentComponents.BOW_INACCURACY.get(), "Deviation");
        addModifierKey(ModEnchantmentComponents.WIND_UP_COOLDOWN.get(), "Effect Cooldown");

        addModifierKey(ModEnchantmentComponents.TWIN_CATCH_CHANCE.get(), "Bonus Chance");
        addModifierKey(ModEnchantmentComponents.PULL_HOOK_VELOCITY.get(), "Pull Velocity");
        addModifierKey(ModEnchantmentComponents.BOBBER_VELOCITY.get(), "Pull Velocity");

        addModifierKey("farmersdelight:backstabbing", "Backstab Damage");
    }

    public void addEntityEffectModifierKeys() {
        //Apply Effect
        addModifierKey("enchmod:min_effect_duration", "Minimum Duration");
        addModifierKey("enchmod:max_effect_duration", "Maximum Duration");
        addModifierKey("enchmod:effect_duration", "Effect Duration");
        addModifierKey("enchmod:min_effect_amplifier", "Minimum Potency");
        addModifierKey("enchmod:max_effect_amplifier", "Maximum Potency");
        addModifierKey("enchmod:effect_amplifier", "Effect Potency");
        //Damage Entity
        addModifierKey("enchmod:min_effect_damage", "Minimum Effect Damage");
        addModifierKey("enchmod:max_effect_damage", "Maximum Effect Damage");
        //Ignite
        addModifierKey("enchmod:ignite_duration", "Ignite Duration");


        //Repair Item
        addModifierKey("enchmod:mending_interval", "Mending Interval");
        addModifierKey("enchmod:mending_restoration", "Mended Durability");
        //Stacking Effect & Stacking Effect Damage
        addModifierKey("enchmod:stacking_effect_duration", "Effect Duration");
        addModifierKey("enchmod:stacking_effect_limit", "Effect Stack Limit");
        addModifierKey("enchmod:damage_per_stack", "Damage Per Stack");
        addModifierKey("enchmod:damage_per_stack_rage", "Rage Damage Bonus");
        addModifierKey("enchmod:damage_per_stack_bullseye", "Bullseye Damage Bonus");
        addModifierKey("enchmod:damage_per_stack_stylish_executioner", "Cloaked Damage Bonus");

        //Bubbles
        addModifierKey("enchmod:bubble_count", "Bubbles");
        addModifierKey("enchmod:bubble_limit", "Bubble Limit");
        addModifierKey("enchmod:bubble_speed", "Bubble Speed");
        addModifierKey("enchmod:bubble_damage", "Bubble Damage");
        addModifierKey("enchmod:bubble_lifetime", "Bubble Lifespan");
        addModifierKey("enchmod:bubble_interval", "Bubble Interval");

        //Healing
        addModifierKey("enchmod:healing_amount", "Health Recovered");
        addModifierKey("enchmod:healing_interval", "Healing Interval");
        addModifierKey("enchmod:healing_delay", "Healing Delay");


        //Gravity
        addModifierKey("enchmod:projectile_gravity", "Projectile Gravity");
        //Ricochet
        addModifierKey("enchmod:ricochet_count", "Ricochets");
        addModifierKey("enchmod:ricochet_damage_gain", "Damage Gained");

        //Bomb Arrows
        addModifierKey("enchmod:detonation_countdown", "Detonation Countdown");
        addModifierKey("enchmod:detonation_damage", "Detonation Damage");
        //Growth Arrows
        addModifierKey("enchmod:growth_damage_gain", "Damage Gain");
        addModifierKey("enchmod:growth_limit", "Gain Limit");
        addModifierKey("enchmod:growth_interval", "Gain Interval");
        //Nailing
        addModifierKey("enchmod:carry_duration", "Carry Duration");
        addModifierKey("enchmod:pin_duration", "Pin Duration");
        //Acid Rain
        addModifierKey("enchmod:droplet_limit", "Droplet Limit");
        addModifierKey("enchmod:droplet_interval", "Droplet Interval");

        //Counter Attack
        addModifierKey("enchmod:counter_timing", "Counter Timing");
        addModifierKey("enchmod:counter_damage", "Added Damage");

        //Whirlwind
        addModifierKey("enchmod:whirlwind_threshold", "Whirlwind Hit Threshold");
        addModifierKey("enchmod:whirlwind_size", "Whirlwind Radius");
        addModifierKey("enchmod:whirlwind_damage", "Whirlwind Damage");

        //Stealth
        addModifierKey("enchmod:sneak_time", "Sneaking Duration");
        addModifierKey("enchmod:cloak_duration", "Cloak Duration");

        //Safety Shell
        addModifierKey("enchmod:shell_cooldown", "Shell Cooldown");
        //Magic Barrier
        addModifierKey("enchmod:barrier_cooldown", "Barrier Cooldown");
        addModifierKey("enchmod:barrier_effectiveness", "Barrier Effectiveness");


        //Pull Hop
        addModifierKey("enchmod:pull_hop_activations", "Consecutive Hops");
        addModifierKey("enchmod:pull_hop_velocity", "Hop Velocity");
        //Pirouette
        addModifierKey("enchmod:pirouette_activations", "Available Sidesteps");
        addModifierKey("enchmod:pirouette_velocity", "Sidestep Velocity");
        addModifierKey("enchmod:pirouette_timeframe", "Sidestep Timeframe");

        //Stun
        addModifierKey("enchmod:stun_duration", "Stun Duration");
        //Suplex
        addModifierKey("enchmod:suplex_force", "Suplex Force");
        //Marathon
        addModifierKey("enchmod:warm_up_duration", "Warm Up Time");
        addModifierKey("enchmod:marathon_sprint_speed", "Marathon Sprint Speed");
        addModifierKey("enchmod:marathon_punt_damage", "Marathon Punt Damage");
        addModifierKey("enchmod:marathon_punt_force", "Marathon Punt Force");
        //Peril
        addModifierKey("enchmod:peril_damage", "Base Peril Damage");
        //Wind Up
        addModifierKey("enchmod:wind_up_duration", "Effect Duration");
        //Meteor
        addModifierKey("enchmod:meteor_radius", "Impact Radius");
        addModifierKey("enchmod:meteor_damage", "Impact Damage");
        addModifierKey("enchmod:meteor_cooldown", "Meteor Cooldown");
        //Head Stomper
        addModifierKey("enchmod:base_stomp_damage", "Stomp Damage");
        addModifierKey("enchmod:stomp_damage_per_fallen_block", "Stomp Damage Gain");
        addModifierKey("enchmod:stomp_knockback_force", "Knockback Force");
        //Shockwave
        addModifierKey("enchmod:shockwave_force", "Shockwave Force");
        addModifierKey("enchmod:shockwave_launch", "Shockwave Launch");
        //Soul Eater
        addModifierKey("enchmod:restored_health", "Health Gain");
        addModifierKey("enchmod:restored_hunger", "Hunger Gain");
        //Shield Bash
        addModifierKey("enchmod:bash_damage", "Bash Damage");
        addModifierKey("enchmod:bash_force", "Bash Force");
        addModifierKey("enchmod:bash_cooldown", "Bash Cooldown");
        //Soul Rupture
        addModifierKey("enchmod:explosion_damage", "Explosion Damage");
        addModifierKey("enchmod:explosion_radius", "Explosion Radius");
        addModifierKey("enchmod:explosion_timer", "Explosion Timer");
        //Counter Pulse
        addModifierKey("enchmod:pulse_knockback", "Pulse Knockback");
        addModifierKey("enchmod:pulse_radius", "Pulse Radius");
        //Ripper
        addModifierKey("enchmod:spike_count", "Power Spike Count");
        //Somersault
        addModifierKey("enchmod:somersault_launch", "Somersault Launch");
        addModifierKey("enchmod:somersault_recoil", "Somersault Recoil");
    }

    private void addCategoryName(String key, String name) {
        add(EnchantmentCategory.createCategoryLangKey(key), name);
    }

    public void addModifierKey(Holder<Attribute> attribute, String name) {
        add(EnchantmentTooltipHelper.createValueDisplayLangKey(attribute), name + ": %2$s");
        add(EnchantmentTooltipHelper.comparison(EnchantmentTooltipHelper.createValueDisplayLangKey(attribute)), name + ": %1$s >> %2$s");
    }

    public void addModifierKey(DataComponentType<?> component, String name) {
        add(EnchantmentTooltipHelper.createValueDisplayLangKey(component), name + ": %2$s");
        add(EnchantmentTooltipHelper.comparison(EnchantmentTooltipHelper.createValueDisplayLangKey(component)), name + ": %1$s >> %2$s");
    }

    public void addModifierKey(DataComponentType<?> component, ResourceKey<Enchantment> variant, String name) {
        addModifierKey(component, variant.location().getPath(), name);
    }

    public void addModifierKey(DataComponentType<?> component, String variant, String name) {
        add(EnchantmentTooltipHelper.createValueDisplayLangKey(component, variant), name + ": %2$s");
        add(EnchantmentTooltipHelper.comparison(EnchantmentTooltipHelper.createValueDisplayLangKey(component, variant)), name + ": %1$s >> %2$s");
    }

    public void addModifierKey(String key, String name) {
        add(EnchantmentTooltipHelper.createValueDisplayLangKey(key), name + ": %2$s");
        add(EnchantmentTooltipHelper.comparison(EnchantmentTooltipHelper.createValueDisplayLangKey(key)), name + ": %1$s >> %2$s");
    }

    public String correctSoundName(String name) {
        if ((name.endsWith("_step"))) {
            return "footsteps";
        }
        if ((name.endsWith("_place"))) {
            return "block_placed";
        }
        if ((name.endsWith("_break"))) {
            return "block_broken";
        }
        if ((name.endsWith("_hit"))) {
            return "block_breaking";
        }
        return name;
    }

    public String makeProperEnglish(String name) {
        String[] replacements = new String[]{"ns_", "rs_", "ts_"};
        String properName = name;
        for (String replacement : replacements) {
            int index = properName.indexOf(replacement);
            if (index != -1) {
                properName = properName.replaceFirst("s_", "'s_");
                break;
            }
        }
        return properName;
    }

    public String simpleTranslation(String path) {
        final StringBuilder builder = new StringBuilder();

        for (String part : path.split("_")) {
            if (!builder.isEmpty()) {
                builder.append(" ");
            }
            builder.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return builder.toString();
    }
}
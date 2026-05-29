package team.lodestar.enchmod.datagen.enchantment.database.display;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import team.lodestar.enchmod.datagen.enchantment.database.dataentry.display.AttributeDisplayJsonBody;
import team.lodestar.wayward_attributes.registry.WaywardAttributeTypes;

import static team.lodestar.enchmod.datagen.enchantment.EnchantmentDatagenSystemCommons.*;

public class EnchantmentAttributeDisplayDatagenData {

    public static void init() {
        //Vanilla Attributes
        addAttributeDisplay(Attributes.ARMOR).translation("Armor");
        addAttributeDisplay(Attributes.ARMOR_TOUGHNESS).translation("Armor Toughness");
        addAttributeDisplay(Attributes.ATTACK_DAMAGE).translation("Attack Damage");
        addAttributeDisplay(Attributes.ATTACK_SPEED).translation("Attack Speed");
        addAttributeDisplay(Attributes.BLOCK_BREAK_SPEED).translation("Mining Speed");
        addAttributeDisplay(Attributes.BLOCK_INTERACTION_RANGE).translation("Block Interaction Range");
        addAttributeDisplay(Attributes.BURNING_TIME).translation("Burn Time");
        addAttributeDisplay(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE).translation("Blast Knockback Resistance");
        addAttributeDisplay(Attributes.ENTITY_INTERACTION_RANGE).translation("Entity Interaction Range");
        addAttributeDisplay(Attributes.FALL_DAMAGE_MULTIPLIER).translation("Fall Damage Taken");
        addAttributeDisplay(Attributes.GRAVITY).translation("Gravity");
        addAttributeDisplay(Attributes.JUMP_STRENGTH).translation("Jump Strength");
        addAttributeDisplay(Attributes.KNOCKBACK_RESISTANCE).translation("Knockback Resistance");
        addAttributeDisplay(Attributes.MAX_HEALTH).translation("Max Health");
        addAttributeDisplay(Attributes.MINING_EFFICIENCY).translation("Mining Speed");
        addAttributeDisplay(Attributes.MOVEMENT_SPEED).translation("Movement Speed");
        addAttributeDisplay(Attributes.OXYGEN_BONUS).translation("Oxygen Efficiency");
        addAttributeDisplay(Attributes.SAFE_FALL_DISTANCE).translation("Safe Fall Height");
        addAttributeDisplay(Attributes.SCALE).translation("Scale");
        addAttributeDisplay(Attributes.SNEAKING_SPEED).translation("Sneak Speed");
        addAttributeDisplay(Attributes.STEP_HEIGHT).translation("Step Height");
        addAttributeDisplay(Attributes.SUBMERGED_MINING_SPEED).translation("Submerged Mining Efficiency");
        addAttributeDisplay(Attributes.WATER_MOVEMENT_EFFICIENCY).translation("Swimming Efficiency");

        addAttributeDisplay(Attributes.SWEEPING_DAMAGE_RATIO).translation("Sweep Damage")
                .baseAttribute(Attributes.ATTACK_DAMAGE);

        //Wayward Attributes
        addAttributeDisplay(WaywardAttributeTypes.JUMPING_EXHAUSTION).translation("Jumping Exhaustion");
        addAttributeDisplay(WaywardAttributeTypes.SWIMMING_EXHAUSTION).translation("Swimming Exhaustion");
        addAttributeDisplay(WaywardAttributeTypes.SPRINTING_EXHAUSTION).translation("Sprinting Exhaustion");
        addAttributeDisplay(WaywardAttributeTypes.ARROW_DAMAGE).translation("Arrow Damage")
                .baseAttribute(WaywardAttributeTypes.ARROW_VELOCITY);
        addAttributeDisplay(WaywardAttributeTypes.ARROW_VELOCITY).translation("Arrow Velocity");
        addAttributeDisplay(WaywardAttributeTypes.DRAW_SPEED).translation("Draw Speed");
        addAttributeDisplay(WaywardAttributeTypes.SWEEPING_DAMAGE_RADIUS).translation("Sweep Radius");
        addAttributeDisplay(WaywardAttributeTypes.EATING_SPEED).translation("Eating Speed");
        addAttributeDisplay(WaywardAttributeTypes.DETECTION_RADIUS).translation("Detection Radius");

        //Enchmod Attributes
    }

    public static AttributeDisplayJsonBody addAttributeDisplay(Holder<Attribute> attribute) {
        return addAttributeDisplay(attribute.getKey().location());
    }

    public static AttributeDisplayJsonBody addAttributeDisplay(ResourceLocation key) {
        return addData(key, AttributeDisplayJsonBody::new);
    }
}
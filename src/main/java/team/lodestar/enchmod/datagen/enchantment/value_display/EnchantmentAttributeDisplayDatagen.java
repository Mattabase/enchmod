package team.lodestar.enchmod.datagen.enchantment.value_display;

import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Either;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.jetbrains.annotations.NotNull;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.datagen.EnchmodLangDatagen;
import team.lodestar.enchmod.registry.ModAttributeTypes;
import team.lodestar.wayward_attributes.registry.WaywardAttributeTypes;

public class EnchantmentAttributeDisplayDatagen extends AbstractEnchantmentValueDisplayDatagen {

    public EnchantmentAttributeDisplayDatagen(PackOutput packOutput, EnchmodLangDatagen langDatagen) {
        this(packOutput, langDatagen, EnchMod.MODID);
    }

    public EnchantmentAttributeDisplayDatagen(PackOutput packOutput, EnchmodLangDatagen langDatagen, String modId) {
        super(packOutput, langDatagen, modId, "attribute");
        addEntries();
    }

    @Override
    public @NotNull String getName() {
        return "Enchantment Attribute Displays";
    }

    @Override
    public void addEntries() {
        add(attribute(Attributes.ARMOR));
        add(attribute(Attributes.ARMOR_TOUGHNESS));
        add(attribute(Attributes.ATTACK_DAMAGE));
        add(attribute(Attributes.ATTACK_SPEED));
        add(attribute(Attributes.BLOCK_BREAK_SPEED));
        add(attribute(Attributes.BLOCK_INTERACTION_RANGE));
        add(attribute(Attributes.BURNING_TIME));
        add(attribute(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE));
        add(attribute(Attributes.ENTITY_INTERACTION_RANGE));
        add(attribute(Attributes.FALL_DAMAGE_MULTIPLIER));
        add(attribute(Attributes.GRAVITY));
        add(attribute(Attributes.JUMP_STRENGTH));
        add(attribute(Attributes.KNOCKBACK_RESISTANCE));
        add(attribute(Attributes.MAX_HEALTH));
        add(attribute(Attributes.MINING_EFFICIENCY));
        add(attribute(Attributes.MOVEMENT_SPEED));
        add(attribute(Attributes.OXYGEN_BONUS));
        add(attribute(Attributes.SAFE_FALL_DISTANCE));
        add(attribute(Attributes.SCALE));
        add(attribute(Attributes.SNEAKING_SPEED));
        add(attribute(Attributes.STEP_HEIGHT));
        add(attribute(Attributes.SUBMERGED_MINING_SPEED));
        add(attribute(Attributes.WATER_MOVEMENT_EFFICIENCY));

        add(attribute(Attributes.SWEEPING_DAMAGE_RATIO)
                .baseAttribute(Attributes.ATTACK_DAMAGE));

        add(attribute(WaywardAttributeTypes.JUMPING_EXHAUSTION));
        add(attribute(WaywardAttributeTypes.SWIMMING_EXHAUSTION));
        add(attribute(WaywardAttributeTypes.SPRINTING_EXHAUSTION));
        add(attribute(WaywardAttributeTypes.ARROW_DAMAGE)
                .baseAttribute(WaywardAttributeTypes.ARROW_VELOCITY));
        add(attribute(WaywardAttributeTypes.ARROW_VELOCITY));
        add(attribute(WaywardAttributeTypes.DRAW_SPEED));
        add(attribute(WaywardAttributeTypes.SWEEPING_DAMAGE_RADIUS));
        add(attribute(WaywardAttributeTypes.EATING_SPEED));
        add(attribute(WaywardAttributeTypes.DETECTION_RADIUS));

        add(attribute(ModAttributeTypes.PETRIFICATION_SLOWDOWN));
    }

    public static AttributeDisplayBuilder attribute(Holder<Attribute> attribute) {
        return new AttributeDisplayBuilder(attribute);
    }

    @SuppressWarnings("DataFlowIssue")
    public static final class AttributeDisplayBuilder extends AbstractEnchantmentDisplayBuilder {
        private Either<Holder<Attribute>, ResourceLocation> baseAttribute;

        private AttributeDisplayBuilder(Holder<Attribute> attribute) {
            super(attribute.getKey().location());
        }

        private AttributeDisplayBuilder(ResourceLocation location) {
            super(location);
        }

        public AttributeDisplayBuilder baseAttribute(Holder<Attribute> baseAttribute) {
            this.baseAttribute = Either.left(baseAttribute);
            return this;
        }

        public AttributeDisplayBuilder baseAttribute(ResourceLocation baseAttribute) {
            this.baseAttribute = Either.right(baseAttribute);
            return this;
        }

        @Override
        public JsonObject build() {
            JsonObject json = new JsonObject();
            json.addProperty("attribute", id.toString());
            if (baseAttribute != null) {
                json.addProperty("base_attribute", baseAttribute.map(a -> a.getKey().location(), r -> r).toString());
            }
            return json;
        }
    }
}
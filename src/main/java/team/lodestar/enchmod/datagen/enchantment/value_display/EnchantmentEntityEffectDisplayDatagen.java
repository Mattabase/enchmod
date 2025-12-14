package team.lodestar.enchmod.datagen.enchantment.value_display;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.enchantment.effects.*;
import org.jetbrains.annotations.NotNull;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.enchanting.value_display.DisplayTypes;
import team.lodestar.enchmod.common.enchanting.value_display.OperationType;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentEffects;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class EnchantmentEntityEffectDisplayDatagen extends AbstractEnchantmentValueDisplayDatagen {

    public EnchantmentEntityEffectDisplayDatagen(PackOutput packOutput) {
        this(packOutput, EnchMod.MODID);
    }

    public EnchantmentEntityEffectDisplayDatagen(PackOutput packOutput, String modId) {
        super(packOutput, modId, "entity_effect");
    }

    @Override
    public @NotNull String getName() {
        return "Enchantment Entity Effect Displays";
    }

    @Override
    public void run() {
        //VANILLA

        // Apply Mob Effect
        add(entityEffect(ApplyMobEffect.CODEC)
                .valueReader(vr -> vr.name("enchmod:min_effect_duration").type(OperationType.ADD).base(0))
                .valueReader(vr -> vr.name("enchmod:max_effect_duration").type(OperationType.ADD).base(0))
                .valueReader(vr -> vr.name("enchmod:min_effect_amplifier").type(OperationType.ADD).base(0))
                .valueReader(vr -> vr.name("enchmod:max_effect_amplifier").type(OperationType.ADD).base(0))
                .condenser(c -> c.updatedName("enchmod:effect_duration").indices(0, 1).type("equal"))
                .condenser(c -> c.updatedName("enchmod:effect_amplifier").indices(2, 3).type("equal"))
        );
        // Damage Entity
        add(entityEffect(DamageEntity.CODEC)
                .valueReader(vr -> vr.name("enchmod:min_effect_damage").type(OperationType.ADD).base(0))
                .valueReader(vr -> vr.name("enchmod:max_effect_damage").type(OperationType.ADD).base(0))
                .condenser(c -> c.updatedName("enchmod:effect_damage").indices(0, 1).type("equal"))
        );
        // Ignite
        add(entityEffect(Ignite.CODEC)
                .valueReader(vr -> vr.name("enchmod:ignite_duration").type(OperationType.ADD).base(0))
        );
        // Explode
        add(entityEffect(ExplodeEffect.CODEC)
                .valueReader(vr -> vr.name("enchmod:explosion_knockback").type(OperationType.ADD).base(0))
                .valueReader(vr -> vr.name("enchmod:explosion_radius").type(OperationType.ADD).base(0))
        );


        // Generic
        add(entityEffect(ModEnchantmentEffects.REPAIR_ITEM)
                .valueReader(r -> r.name("enchmod:mending_interval"))
                .valueReader(r -> r.name("enchmod:mending_restoration"))
        );
        add(entityEffect(ModEnchantmentEffects.APPLY_STACKING_EFFECT)
                .valueReader(r -> r.name("enchmod:stacking_effect_duration"))
                .valueReader(r -> r.name("enchmod:stacking_effect_limit"))
        );
        add(entityEffect(ModEnchantmentEffects.DEAL_EFFECT_BASED_DAMAGE)
                .valueReader(r -> r.name("enchmod:damage_per_stack"))
        );

        // Bubbles
        add(entityEffect(ModEnchantmentEffects.SPAWN_BUBBLES)
                .valueReader(r -> r.name("enchmod:bubble_count"))
                .valueReader(r -> r.name("enchmod:bubble_damage"))
                .valueReader(r -> r.name("enchmod:bubble_lifetime"))
        );
        add(entityEffect(ModEnchantmentEffects.ADD_BUBBLE_TRAIL)
                .valueReader(r -> r.name("enchmod:bubble_interval"))
                .valueReader(r -> r.name("enchmod:bubble_damage"))
                .valueReader(r -> r.name("enchmod:bubble_lifetime"))
                .valueReader(r -> r.name("enchmod:bubble_limit"))
        );
        add(entityEffect(ModEnchantmentEffects.PUT_ITEM_IN_BUBBLE)
                .valueReader(r -> r.name("enchmod:bubble_duration"))
                .valueReader(r -> r.name("enchmod:bubble_speed"))
        );
        add(entityEffect(ModEnchantmentEffects.CREATE_BUBBLE_ARROW)
                .valueReader(r -> r.name("enchmod:bubble_count"))
                .valueReader(r -> r.name("enchmod:bubble_damage"))
                .valueReader(r -> r.name("enchmod:bubble_lifetime"))
        );

        // Ranged
        add(entityEffect(ModEnchantmentEffects.MODIFY_PROJECTILE_GRAVITY)
                .valueReader(r -> r.name("enchmod:projectile_gravity").type(OperationType.MULTIPLY).base(1))
        );
        add(entityEffect(ModEnchantmentEffects.MODIFY_PROJECTILE_RICOCHET)
                .valueReader(r -> r.name("enchmod:ricochet_count"))
                .valueReader(r -> r.name("enchmod:ricochet_damage_gain"))
        );
        add(entityEffect(ModEnchantmentEffects.MODIFY_PROJECTILE_GROWTH)
                .valueReader(r -> r.name("enchmod:growth_damage_gain"))
                .valueReader(r -> r.name("enchmod:growth_limit"))
                .valueReader(r -> r.name("enchmod:growth_interval"))
        );

        // Arrow Types
        add(entityEffect(ModEnchantmentEffects.CREATE_BOMB_ARROW)
                .valueReader(r -> r.name("enchmod:detonation_countdown"))
                .valueReader(r -> r.name("enchmod:detonation_damage"))
        );
        add(entityEffect(ModEnchantmentEffects.CREATE_NAILING_ARROW)
                .valueReader(r -> r.name("enchmod:carry_duration"))
                .valueReader(r -> r.name("enchmod:pin_duration"))
        );
        add(entityEffect(ModEnchantmentEffects.CREATE_BURNING_ARROW)
                .valueReader(r -> r.name("enchmod:ignite_duration"))
        );
        add(entityEffect(ModEnchantmentEffects.CREATE_ACID_RAIN_ARROW)
                .valueReader(r -> r.name("enchmod:droplet_limit"))
                .valueReader(r -> r.name("enchmod:droplet_interval"))
        );

        // Enchantment Specific
        add(entityEffect(ModEnchantmentEffects.APPLY_COUNTER)
                .valueReader(r -> r.name("enchmod:counter_timing"))
        );
        add(entityEffect(ModEnchantmentEffects.TRIGGER_COUNTER)
                .valueReader(r -> r.name("enchmod:counter_damage").type(OperationType.MULTIPLY).base(1).baseAttribute(Attributes.ATTACK_DAMAGE))
        );
        add(entityEffect(ModEnchantmentEffects.CHARGE_WHIRLWIND)
                .valueReader(r -> r.name("enchmod:whirlwind_threshold"))
        );
        add(entityEffect(ModEnchantmentEffects.TRIGGER_WHIRLWIND)
                .valueReader(r -> r.name("enchmod:whirlwind_size"))
                .valueReader(r -> r.name("enchmod:whirlwind_damage").type(OperationType.MULTIPLY).base(1).baseAttribute(Attributes.ATTACK_DAMAGE))
        );
        add(entityEffect(ModEnchantmentEffects.TICK_STEALTH)
                .valueReader(r -> r.name("enchmod:sneak_time"))
                .valueReader(r -> r.name("enchmod:cloak_duration"))
        );
        add(entityEffect(ModEnchantmentEffects.ENTER_STEALTH)
                .valueReader(r -> r.name("enchmod:cloak_duration"))
        );
        add(entityEffect(ModEnchantmentEffects.APPLY_STUN)
                .valueReader(r -> r.name("enchmod:stun_duration"))
        );
        add(entityEffect(ModEnchantmentEffects.APPLY_SUPLEX)
                .valueReader(r -> r.name("enchmod:suplex_force"))
                .valueReader(r -> r.name("enchmod:suplex_influence_duration"))
        );
        add(entityEffect(ModEnchantmentEffects.TICK_MARATHON)
                .valueReader(r -> r.name("enchmod:warm_up_duration"))
                .valueReader(r -> r.name("enchmod:marathon_sprint_speed").type(OperationType.MULTIPLY).base(10).baseAttribute(Attributes.MOVEMENT_SPEED))
                .valueReader(r -> r.name("enchmod:marathon_punt_damage"))
                .valueReader(r -> r.name("enchmod:marathon_punt_force"))
        );
        add(entityEffect(ModEnchantmentEffects.TRIGGER_WIND_UP)
                .valueReader(r -> r.name("enchmod:wind_up_duration"))
        );
        add(entityEffect(ModEnchantmentEffects.TICK_HEALING_AURA)
                .valueReader(r -> r.name("enchmod:healing_amount"))
                .valueReader(r -> r.name("enchmod:healing_interval"))
        );
        add(entityEffect(ModEnchantmentEffects.TRIGGER_SHOCKWAVE)
                .valueReader(r -> r.name("enchmod:shockwave_force"))
                .valueReader(r -> r.name("enchmod:shockwave_launch"))
        );
        add(entityEffect(ModEnchantmentEffects.TICK_HEAD_STOMPER)
                .valueReader(r -> r.name("enchmod:base_stomp_damage"))
                .valueReader(r -> r.name("enchmod:stomp_damage_per_fallen_block"))
                .valueReader(r -> r.name("enchmod:stomp_knockback_force"))
        );
        add(entityEffect(ModEnchantmentEffects.RECHARGE_PULL_HOP)
                .valueReader(r -> r.name("enchmod:pull_hop_activations"))
        );
        add(entityEffect(ModEnchantmentEffects.TRIGGER_SOUL_EATER)
                .valueReader(r -> r.name("enchmod:restored_health"))
                .valueReader(r -> r.name("enchmod:restored_hunger"))
        );
        add(entityEffect(ModEnchantmentEffects.TRIGGER_SHIELD_BASH)
                .valueReader(r -> r.name("enchmod:bash_damage"))
                .valueReader(r -> r.name("enchmod:bash_force"))
                .valueReader(r -> r.name("enchmod:bash_cooldown"))
        );
        add(entityEffect(ModEnchantmentEffects.TRIGGER_VECTOR_READING)
                .valueReader(r -> r.name("enchmod:vector_reading_damage"))
                .valueReader(r -> r.name("enchmod:vector_reading_range"))
                .valueReader(r -> r.name("enchmod:vector_reading_duration"))
                .valueReader(r -> r.name("enchmod:vector_reading_cooldown"))
        );
        add(entityEffect(ModEnchantmentEffects.TRIGGER_SOMERSAULT_FLIP)
                .valueReader(r -> r.name("enchmod:somersault_launch"))
                .valueReader(r -> r.name("enchmod:somersault_recoil"))
        );
    }

    public static EntityEffectDisplayBuilder entityEffect(Holder<MapCodec<? extends EnchantmentEntityEffect>> component) {
        return new EntityEffectDisplayBuilder(component.value());
    }

    public static EntityEffectDisplayBuilder entityEffect(MapCodec<? extends EnchantmentEntityEffect> component) {
        return new EntityEffectDisplayBuilder(component);
    }

    public static EntityEffectDisplayBuilder entityEffect(ResourceLocation component) {
        return new EntityEffectDisplayBuilder(component);
    }

    public static final class EntityEffectDisplayBuilder extends AbstractEnchantmentDisplayBuilder {
        private final List<LevelBasedValueBuilder> valueReaders = new ArrayList<>();
        private final List<ArbitraryValueCondenserBuilder> condensers = new ArrayList<>();

        public EntityEffectDisplayBuilder(MapCodec<? extends EnchantmentEntityEffect> component) {
            super(DisplayTypes.DisplayedEntityEffect.getComponentId(component));
        }

        public EntityEffectDisplayBuilder(ResourceLocation component) {
            super(component);
        }

        public EntityEffectDisplayBuilder valueReader(Consumer<LevelBasedValueBuilder> consumer) {
            LevelBasedValueBuilder builder = new LevelBasedValueBuilder();
            consumer.accept(builder);
            valueReaders.add(builder);
            return this;
        }

        public EntityEffectDisplayBuilder condenser(Consumer<ArbitraryValueCondenserBuilder> consumer) {
            ArbitraryValueCondenserBuilder builder = new ArbitraryValueCondenserBuilder();
            consumer.accept(builder);
            condensers.add(builder);
            return this;
        }

        @Override
        public JsonObject build() {
            JsonObject json = new JsonObject();
            json.addProperty("effect_type", id.toString());

            JsonObject readerJson = new JsonObject();

            JsonArray valueReaderArray = new JsonArray();
            for (LevelBasedValueBuilder reader : valueReaders) {
                valueReaderArray.add(reader.build());
            }
            readerJson.add("value_readers", valueReaderArray);

            JsonArray condenserArray = new JsonArray();
            for (ArbitraryValueCondenserBuilder condenser : condensers) {
                condenserArray.add(condenser.build());
            }
            readerJson.add("value_condensers", condenserArray);

            json.add("reader", readerJson);
            return json;
        }
    }

    public static final class LevelBasedValueBuilder {
        private String name;
        private OperationType type = OperationType.ADD;
        private float base;
        private boolean selfComparisonOnly = true;
        private Holder<Attribute> baseAttribute;

        public LevelBasedValueBuilder name(String name) {
            this.name = name;
            return this;
        }

        public LevelBasedValueBuilder type(OperationType type) {
            this.type = type;
            return this;
        }

        public LevelBasedValueBuilder base(float base) {
            this.base = base;
            return this;
        }

        public LevelBasedValueBuilder selfComparisonOnly(boolean selfComparisonOnly) {
            this.selfComparisonOnly = selfComparisonOnly;
            return this;
        }

        public LevelBasedValueBuilder baseAttribute(Holder<Attribute> baseAttribute) {
            this.baseAttribute = baseAttribute;
            return this;
        }

        public JsonObject build() {
            JsonObject json = new JsonObject();
            json.addProperty("name", name);
            json.addProperty("type", type.getSerializedName());
            json.addProperty("base", base);
            json.addProperty("self_comparison_only", selfComparisonOnly);
            if (baseAttribute != null) {
                json.addProperty("base_attribute", baseAttribute.getKey().location().toString());
            }
            return json;
        }
    }

    public static final class ArbitraryValueCondenserBuilder {
        private String updatedName;
        private List<Integer> indices = new ArrayList<>();
        private String type = "equal";

        public ArbitraryValueCondenserBuilder updatedName(String updatedName) {
            this.updatedName = updatedName;
            return this;
        }

        public ArbitraryValueCondenserBuilder indices(int first, int second) {
            this.indices = List.of(first, second);
            return this;
        }

        public ArbitraryValueCondenserBuilder type(String type) {
            this.type = type;
            return this;
        }

        public JsonObject build() {
            JsonObject json = new JsonObject();
            json.addProperty("updated_name", updatedName);
            JsonArray array = new JsonArray();
            for (int i : indices) {
                array.add(i);
            }
            json.add("indices", array);
            json.addProperty("condition", type);
            return json;
        }
    }
}
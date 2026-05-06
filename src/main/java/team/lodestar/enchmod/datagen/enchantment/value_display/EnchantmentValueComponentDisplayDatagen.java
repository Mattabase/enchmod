package team.lodestar.enchmod.datagen.enchantment.value_display;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import org.jetbrains.annotations.NotNull;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.enchanting.value_display.DisplayedValueComponent;
import team.lodestar.enchmod.common.enchanting.value_display.math.OperationType;
import team.lodestar.enchmod.common.enchanting.value_display.reader.EnchantmentValueEffectReader;
import team.lodestar.enchmod.datagen.EnchmodLangDatagen;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;
import team.lodestar.lodestone.registry.common.tag.LodestoneItemTags;
import team.lodestar.wayward_attributes.registry.WaywardAttributeTypes;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class EnchantmentValueComponentDisplayDatagen extends AbstractEnchantmentValueDisplayDatagen {

    public EnchantmentValueComponentDisplayDatagen(PackOutput packOutput, EnchmodLangDatagen langDatagen) {
        this(packOutput, langDatagen, EnchMod.MODID);
    }

    public EnchantmentValueComponentDisplayDatagen(PackOutput packOutput, EnchmodLangDatagen langDatagen, String modId) {
        super(packOutput, langDatagen, modId, "value_component");
    }

    @Override
    public @NotNull String getName() {
        return "Enchantment Value Component Displays";
    }

    @Override
    public void addEntries() {
        add(valueComponent(EnchantmentEffectComponents.DAMAGE_PROTECTION));

        add(valueComponent(EnchantmentEffectComponents.DAMAGE)
                .interpreter(interpreter -> interpreter
                        .name("ranged_damage")
                        .filter(LodestoneItemTags.RANGED_ENCHANTABLE)
                        .baseAttribute(WaywardAttributeTypes.ARROW_DAMAGE)
                        .postProcessor(WaywardAttributeTypes.ARROW_VELOCITY, OperationType.MULTIPLY)
                        .effectivelyAnAttribute(true)
                )
                .interpreter(interpreter -> interpreter
                        .baseAttribute(Attributes.ATTACK_DAMAGE)
                        .effectivelyAnAttribute(true)
                )
        );

        add(valueComponent(EnchantmentEffectComponents.SMASH_DAMAGE_PER_FALLEN_BLOCK));
        add(valueComponent(EnchantmentEffectComponents.KNOCKBACK)
                .interpreter(interpreter -> interpreter.baseValue(1))
        );
        add(valueComponent(EnchantmentEffectComponents.ITEM_DAMAGE));
        add(valueComponent(EnchantmentEffectComponents.AMMO_USE));
        add(valueComponent(EnchantmentEffectComponents.PROJECTILE_PIERCING));
        add(valueComponent(EnchantmentEffectComponents.PROJECTILE_SPREAD)
                .interpreter(interpreter -> interpreter.baseValue(1))
        );
        add(valueComponent(EnchantmentEffectComponents.PROJECTILE_COUNT)
                .interpreter(interpreter -> interpreter.baseValue(1))
        );
        add(valueComponent(EnchantmentEffectComponents.TRIDENT_RETURN_ACCELERATION));
        add(valueComponent(EnchantmentEffectComponents.FISHING_TIME_REDUCTION));
        add(valueComponent(EnchantmentEffectComponents.FISHING_LUCK_BONUS));
        add(valueComponent(EnchantmentEffectComponents.BLOCK_EXPERIENCE)
                .interpreter(interpreter -> interpreter.baseValue(1))
        );
        add(valueComponent(EnchantmentEffectComponents.MOB_EXPERIENCE)
                .interpreter(interpreter -> interpreter.baseValue(1))
        );
        add(valueComponent(EnchantmentEffectComponents.REPAIR_WITH_XP));
        add(valueComponent(EnchantmentEffectComponents.CROSSBOW_CHARGE_TIME)
                .interpreter(interpreter -> interpreter.baseValue(1))
        );

        add(valueComponent(ModEnchantmentComponents.ITEM_CONTEXT_MOB_EXPERIENCE)
                .interpreter(interpreter -> interpreter.baseValue(1))
        );
        add(valueComponent(ModEnchantmentComponents.FIRE_PROTECTION_IGNITE_DURATION));
        add(valueComponent(ModEnchantmentComponents.BLAST_PROTECTION_EXPLOSION_RADIUS));
        add(valueComponent(ModEnchantmentComponents.BLAST_PROTECTION_EXPLOSION_DAMAGE));

        add(valueComponent(ModEnchantmentComponents.DEFINE_FIRE_ASPECT)
                .valueReader(r -> r.name("enchmod:fire_effect_duration")));
        add(valueComponent(ModEnchantmentComponents.DEFINE_FROST_ASPECT)
                .valueReader(r -> r.name("enchmod:frost_effect_duration"))
                .valueReader(r -> r.name("enchmod:frost_statue_damage"))
                .valueReader(r -> r.name("enchmod:frost_statue_duration")));
        add(valueComponent(ModEnchantmentComponents.DEFINE_FLUX_ASPECT)
                .valueReader(r -> r.name("enchmod:flux_effect_duration"))
                .valueReader(r -> r.name("enchmod:flux_effect_damage"))
                .valueReader(r -> r.name("enchmod:flux_effect_chain_radius")));

        add(valueComponent(ModEnchantmentComponents.RECOIL_FORCE));
        add(valueComponent(ModEnchantmentComponents.WIND_UP_COOLDOWN));
        add(valueComponent(ModEnchantmentComponents.BOBBER_VELOCITY)
                .interpreter(interpreter -> interpreter.baseValue(1))
        );

        add(valueComponent(ModEnchantmentComponents.TWIN_CATCH_CHANCE));
        add(valueComponent(ModEnchantmentComponents.PULL_HOOK_VELOCITY));

        add(valueComponent(ModEnchantmentComponents.BOW_INACCURACY)
                .interpreter(interpreter -> interpreter.baseValue(1))
        );

        add(valueComponent(ResourceLocation.parse("farmersdelight:backstabbing"))
                .interpreter(interpreter -> interpreter.baseComponent(EnchantmentEffectComponents.DAMAGE))
        );
    }

    private <T> ValueComponentDisplayBuilder valueComponent(Supplier<DataComponentType<T>> component) {
        return valueComponent(component.get());
    }

    public static <T> ValueComponentDisplayBuilder valueComponent(DataComponentType<T> component) {
        return valueComponent(DisplayedValueComponent.getComponentId(component));
    }

    public static ValueComponentDisplayBuilder valueComponent(ResourceLocation component) {
        return new ValueComponentDisplayBuilder(component);
    }

    public static final class ValueComponentDisplayBuilder extends AbstractEnchantmentDisplayBuilder {
        private final List<InterpreterBuilder> interpreters = new ArrayList<>();
        private final List<LevelBasedValueBuilder> valueReaders = new ArrayList<>();
        private final List<ArbitraryValueCondenserBuilder> condensers = new ArrayList<>();

        private ValueComponentDisplayBuilder(ResourceLocation component) {
            super(component);
        }


        public ValueComponentDisplayBuilder interpreter(Consumer<InterpreterBuilder> consumer) {
            InterpreterBuilder builder = new InterpreterBuilder();
            consumer.accept(builder);
            interpreters.add(builder);
            return this;
        }


        public ValueComponentDisplayBuilder valueReader(Consumer<LevelBasedValueBuilder> consumer) {
            LevelBasedValueBuilder builder = new LevelBasedValueBuilder();
            consumer.accept(builder);
            valueReaders.add(builder);
            return this;
        }

        public ValueComponentDisplayBuilder condenser(Consumer<ArbitraryValueCondenserBuilder> consumer) {
            ArbitraryValueCondenserBuilder builder = new ArbitraryValueCondenserBuilder();
            consumer.accept(builder);
            condensers.add(builder);
            return this;
        }

        @Override
        public JsonObject build() {
            JsonObject json = new JsonObject();
            json.addProperty("component", id.toString());

            if (!interpreters.isEmpty() && !valueReaders.isEmpty()) {
                throw new UnsupportedOperationException("Value Component Display cannot utilize both simpleDisplay and complexDisplay at once");
            }
            if (!interpreters.isEmpty()) {
                JsonArray simple = new JsonArray();
                for (InterpreterBuilder interpreter : interpreters) {
                    simple.add(interpreter.build());
                }
                json.add("simple_display", simple);
            }
            else if (!valueReaders.isEmpty()) {
                JsonObject complex = new JsonObject();

                JsonArray valueReaderArray = new JsonArray();
                for (LevelBasedValueBuilder reader : valueReaders) {
                    valueReaderArray.add(reader.build());
                }
                complex.add("value_readers", valueReaderArray);

                JsonArray condenserArray = new JsonArray();
                for (ArbitraryValueCondenserBuilder condenser : condensers) {
                    condenserArray.add(condenser.build());
                }
                complex.add("value_condensers", condenserArray);

                json.add("complex_display", complex);
            }
            return json;
        }
    }

    public static final class InterpreterBuilder {
        private String name;
        private TagKey<Item> filter;
        private Holder<Attribute> baseAttribute;
        private DataComponentType<?> baseComponent;
        private EnchantmentValueEffectReader.ValuePostProcessor postProcessor;
        private boolean effectivelyAnAttribute;
        private float baseValue;

        public InterpreterBuilder name(String name) {
            this.name = name;
            return this;
        }

        public InterpreterBuilder filter(TagKey<Item> filter) {
            this.filter = filter;
            return this;
        }

        public InterpreterBuilder baseAttribute(Holder<Attribute> baseAttribute) {
            this.baseAttribute = baseAttribute;
            return this;
        }

        public InterpreterBuilder baseComponent(DataComponentType<?> baseComponent) {
            this.baseComponent = baseComponent;
            return this;
        }

        public InterpreterBuilder postProcessor(Holder<Attribute> attribute, OperationType type) {
            this.postProcessor = new EnchantmentValueEffectReader.ValuePostProcessor(attribute, type);
            return this;
        }

        public InterpreterBuilder effectivelyAnAttribute(boolean value) {
            this.effectivelyAnAttribute = value;
            return this;
        }

        public InterpreterBuilder baseValue(float value) {
            this.baseValue = value;
            return this;
        }

        JsonObject build() {
            JsonObject json = new JsonObject();

            if (baseValue != 0) {
                json.addProperty("base_value", baseValue);
            }
            if (effectivelyAnAttribute) {
                json.addProperty("effectively_an_attribute", true);
            }

            if (name != null) {
                json.addProperty("name", name);
            }
            if (filter != null) {
                json.addProperty("filter", filter.location().toString());
            }
            if (baseAttribute != null) {
                json.addProperty("base_attribute", baseAttribute.getKey().location().toString());
            }
            if (baseComponent != null) {
                json.addProperty("base_component", DisplayedValueComponent.getComponentId(baseComponent).toString());
            }
            if (postProcessor != null) {
                JsonObject postProcessor = new JsonObject();
                postProcessor.addProperty("attribute", this.postProcessor.attribute().getKey().location().toString());
                postProcessor.addProperty("type", this.postProcessor.type().getSerializedName());
                json.add("post_processor", postProcessor);
            }
            return json;
        }
    }
}
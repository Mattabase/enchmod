package team.lodestar.enchmod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.minecraft.world.item.enchantment.effects.RemoveBinomial;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

import static net.minecraft.world.item.enchantment.EnchantmentHelper.runIterationOnItem;

/**
 * Very Cursed!
 */
public class FakeLootContext extends LootContext {

    private static final RandomSource FAKE_ASS_RANDOM_SOURCE = RandomSource.create();

    /**
     * Oh, great heavens!
     * This method is awful, we're creating a client only loot context which is normally supposed to be ServerSide
     */
    @SuppressWarnings("DataFlowIssue")
    public static Optional<FakeLootContext> cookUpFakeAsFuckLootContext(HolderGetter.Provider lookup, ItemStack tool, int enchantmentLevel) {
        LootParams lootparams = new LootParams.Builder(null)
                .withParameter(LootContextParams.TOOL, tool)
                .withParameter(LootContextParams.ENCHANTMENT_LEVEL, enchantmentLevel)
                .create(LootContextParamSets.ENCHANTED_ITEM);

        try {
            FakeLootContext context = new FakeLootContext(lootparams, FAKE_ASS_RANDOM_SOURCE, lookup);
            return Optional.of(context);
        } catch (Exception exception) {
            return Optional.empty();
        }
    }

    /**
     * Processes an enchantment's conditional value effects.
     * If literally anything references the null level here we're fucked.
     *
     * @param item          The enchanted item.
     * @param mutable       The starting value for enchantment value component operations
     * @param componentType The value component to check.
     */
    public static float getFakeAsFuckComponentValue(ItemStack item, MutableFloat mutable, DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> componentType) {
        var getterLookup = Minecraft.getInstance().level.registryAccess().asGetterLookup();

        try {
            runIterationOnItem(item, (enchantment, enchantmentLevel) -> {
                var optional = FakeLootContext.cookUpFakeAsFuckLootContext(getterLookup, item, enchantmentLevel);
                optional.ifPresent(fakeLootContext -> {
                    Enchantment.applyEffects(
                            enchantment.value().getEffects(componentType),
                            fakeLootContext,
                            effect -> processComponent(mutable, effect, enchantmentLevel)
                    );
                });
            });
        } catch (Exception ignored) {
        }
        return mutable.getValue();
    }

    public static void processComponent(MutableFloat mutable, EnchantmentValueEffect effect, int enchantmentLevel) {
        if (effect instanceof RemoveBinomial removeBinomial) {
            //Compute the average when dealing with random components.
            float f = removeBinomial.chance().calculate(enchantmentLevel);
            if (f < 1) {
                mutable.setValue(mutable.getValue() / (1 - f));
                return;
            }
        }
        mutable.setValue(effect.process(enchantmentLevel, FAKE_ASS_RANDOM_SOURCE, mutable.getValue()));
    }

    public FakeLootContext(LootParams params, RandomSource random, HolderGetter.Provider lootDataResolver) {
        super(params, random, lootDataResolver);
    }

    @Override
    public @NotNull ServerLevel getLevel() {
        throw new UnsupportedOperationException(":(");
    }
}

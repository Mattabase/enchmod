package team.lodestar.enchmod;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

@EventBusSubscriber(modid = EnchMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class Config
{

    //TODO: we are making this use lodestone ASAP
    private static final List<Integer> DEFAULT_SLOT_UPGRADE_SLOTS = List.of(
        16, 24, 38, 60, 95, 145, 215, 310, 440
    );

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    private static final ModConfigSpec.ConfigValue<List<? extends Integer>> SLOT_UPGRADE_COSTS = BUILDER
        .comment(
            "The XP costs required to obtain every enchantment slot, starting from the first slot",
            "This list may only have 9 entries. Any extras will be ignored"
        )
        .defineList("xpCosts", DEFAULT_SLOT_UPGRADE_SLOTS, cost -> cost instanceof Integer i && i > 0);

    static final ModConfigSpec SPEC = BUILDER.build();

    public static int[] slotUpgradeCosts;

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event)
    {
        slotUpgradeCosts = SLOT_UPGRADE_COSTS.get().stream().mapToInt(Integer::intValue).toArray();
    }
}

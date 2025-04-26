package team.lodestar.enchmod.mixin_extras;

import net.neoforged.neoforge.items.IItemHandler;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;

import java.util.List;
import java.util.Optional;

public interface EnchantingTableAccessor {


    List<Optional<EnchantmentBrick>> getBricks();

    void setBricks(List<Optional<EnchantmentBrick>> bricks);

    IItemHandler getItems();
}

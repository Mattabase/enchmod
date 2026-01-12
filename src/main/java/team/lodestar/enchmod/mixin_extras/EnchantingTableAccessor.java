package team.lodestar.enchmod.mixin_extras;

import net.neoforged.neoforge.items.IItemHandler;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.enchmod.common.enchanting.EnchantmentTableInfo;

import java.util.List;
import java.util.Optional;

public interface EnchantingTableAccessor {


    IItemHandler enchmod$getItems();

    List<Optional<EnchantmentBrick>> enchmod$getBricks();

    void enchmod$setBricks(List<Optional<EnchantmentBrick>> bricks);

    EnchantmentTableInfo enchmod$getInfo();

    void enchmod$setInfo(EnchantmentTableInfo info);

    int enchmod$getScribbleSeed();

    void enchmod$setScribbleSeed(int seed);

    int enchmod$getCurrentPageIndex();

    void enchmod$setCurrentPageIndex(int index);

    int enchmod$getNextPageIndex();

    void enchmod$setNextPageIndex(int index);
}

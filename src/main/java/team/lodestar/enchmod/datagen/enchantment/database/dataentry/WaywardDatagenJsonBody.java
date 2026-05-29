package team.lodestar.enchmod.datagen.enchantment.database.dataentry;

import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import team.lodestar.enchmod.datagen.enchantment.EnchantmentEverythingDatagen;

public abstract class WaywardDatagenJsonBody<T> extends WaywardDatagenBody {

    protected WaywardDatagenJsonBody(ResourceLocation id) {
        super(id);
    }

    public JsonElement buildJson(RegistryOps<JsonElement> dynamicOps, T instance) {
        return getCodec().encodeStart(dynamicOps, instance).getOrThrow();
    }

    public abstract T build(EnchantmentEverythingDatagen datagen, HolderLookup.Provider provider);

    public abstract Codec<T> getCodec();

}

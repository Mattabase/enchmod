package team.lodestar.enchmod.datagen.tag;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.DamageTypeTagsProvider;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.registry.ModTags;
import team.lodestar.enchmod.registry.ModDamageTypeKeys;
import team.lodestar.lodestone.registry.common.tag.LodestoneDamageTypeTags;

import java.util.concurrent.CompletableFuture;

public class EnchmodDamageTypeTagDatagen extends DamageTypeTagsProvider {

    public EnchmodDamageTypeTagDatagen(PackOutput pOutput, CompletableFuture<Provider> pProvider, ExistingFileHelper existingFileHelper) {
        super(pOutput, pProvider, EnchMod.MODID, existingFileHelper);
    }

    @SuppressWarnings("unchecked")
    @Override
    protected void addTags(Provider pProvider) {
        tag(ModTags.DamageTypeTags.IS_CONTACT_DAMAGE)
                .addTag(DamageTypeTags.IS_PLAYER_ATTACK)
                .add(ModDamageTypeKeys.WHIRLWIND)
                .add(DamageTypes.THORNS, DamageTypes.MOB_ATTACK, DamageTypes.MOB_ATTACK_NO_AGGRO);

        tag(LodestoneDamageTypeTags.CAN_TRIGGER_MAGIC_DAMAGE)
                .add(ModDamageTypeKeys.WHIRLWIND);

        tag(ModTags.DamageTypeTags.TRIGGERS_ASPECTS)
                .addTags(DamageTypeTags.IS_PLAYER_ATTACK, LodestoneDamageTypeTags.CAN_TRIGGER_MAGIC_DAMAGE)
                .add(ModDamageTypeKeys.METEOR, ModDamageTypeKeys.WHIRLWIND)
                .add(DamageTypes.MOB_ATTACK, DamageTypes.MOB_ATTACK_NO_AGGRO);

        tag(ModTags.DamageTypeTags.TRIGGERS_VECTOR_READING)
                .addTag(DamageTypeTags.IS_PLAYER_ATTACK)
                .addTag(DamageTypeTags.IS_PROJECTILE)
                .add(ModDamageTypeKeys.WHIRLWIND, ModDamageTypeKeys.SHIELD_BASH, ModDamageTypeKeys.MARATHON_PUNT)
                .add(DamageTypes.MOB_ATTACK, DamageTypes.MOB_ATTACK_NO_AGGRO);

    }
}
package team.lodestar.enchmod.common.entity;

import com.mojang.math.*;
import net.minecraft.nbt.*;
import net.minecraft.network.syncher.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import team.lodestar.enchmod.registry.*;
import team.lodestar.lodestone.systems.rendering.trail.*;

import javax.annotation.*;
import java.util.*;

public class RupturingSoul extends Projectile {


    public int age;

    public RupturingSoul(EntityType<? extends RupturingSoul> entityType, Level level) {
        super(entityType, level);
    }

    public RupturingSoul(Level level, double x, double y, double z) {
        this(ModEntityTypes.RUPTURING_SOUL.get(), level);
        setPos(x, y, z);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        if (age != 0) {
            compound.putInt("age", age);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        age = compound.getInt("age");
    }

    @Override
    public void tick() {
        super.tick();
        age++;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {

    }
}
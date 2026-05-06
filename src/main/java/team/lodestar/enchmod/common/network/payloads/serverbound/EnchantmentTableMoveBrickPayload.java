package team.lodestar.enchmod.common.network.payloads.serverbound;

import io.netty.buffer.*;
import net.minecraft.core.*;
import net.minecraft.network.*;
import net.minecraft.network.codec.*;
import net.minecraft.server.level.*;
import net.minecraft.util.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.neoforged.neoforge.network.*;
import net.neoforged.neoforge.network.handling.*;
import team.lodestar.enchmod.common.data.component.*;
import team.lodestar.enchmod.common.enchanting.*;
import team.lodestar.enchmod.common.enchanting.conversion.EnchantmentConversion;
import team.lodestar.enchmod.common.menu.*;
import team.lodestar.enchmod.common.network.payloads.EnchantmentTableConfirmMoveBrickPayload;
import team.lodestar.enchmod.core.handlers.enchantment.EnchantmentComponentHandler;
import team.lodestar.enchmod.core.listeners.EnchantmentBrickDataReloadListener;
import team.lodestar.enchmod.mixin_extras.*;
import team.lodestar.enchmod.registry.*;
import team.lodestar.lodestone.systems.network.*;

import java.util.*;

public class EnchantmentTableMoveBrickPayload extends OneSidedPayloadData {

    public enum BrickLocation implements StringRepresentable {
        BOOK("book"),
        ENCHANTMENTS("enchanted_belt"),
        CURSED_ENCHANTMENTS("cursed_belt");

        public static final StringRepresentable.EnumCodec<BrickLocation> CODEC = StringRepresentable.fromEnum(BrickLocation::values);

        public static final StreamCodec<ByteBuf, BrickLocation> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

        public final String name;

        BrickLocation(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    private final BlockPos pos;
    private final EnchantmentBrick brick;
    private final int oldSlot;
    private final BrickLocation oldLocation;
    private final int newSlot;
    private final BrickLocation newLocation;

    public EnchantmentTableMoveBrickPayload(BlockPos pos, EnchantmentBrick brick, int oldSlot, BrickLocation oldLocation, int newSlot, BrickLocation newLocation) {
        this.pos = pos;
        this.brick = brick;
        this.oldSlot = oldSlot;
        this.oldLocation = oldLocation;
        this.newSlot = newSlot;
        this.newLocation = newLocation;
    }

    public EnchantmentTableMoveBrickPayload(FriendlyByteBuf buf) {
        this.pos = BlockPos.STREAM_CODEC.decode(buf);
        this.brick = EnchantmentBrick.STREAM_LOOKUP_CODEC.decode(buf).orElseThrow();
        this.oldSlot = buf.readInt();
        this.oldLocation = BrickLocation.STREAM_CODEC.decode(buf);
        this.newSlot = buf.readInt();
        this.newLocation = BrickLocation.STREAM_CODEC.decode(buf);
    }

    @Override
    public void handle(IPayloadContext iPayloadContext) {
        Player player = iPayloadContext.player();
        Level level = player.level();

        if (level.getBlockEntity(pos) instanceof EnchantingTableAccessor accessor) {
            if (player.containerMenu instanceof NewEnchantingTableMenu menu) {
                var oldBrick = getBrickAtLocation(player, level, oldLocation, oldSlot);
                if (!brick.equals(oldBrick)) {
                    //If the brick we are trying to move does not match with the actual brick in the corresponding slot
                    //Check if it *does* match if we convert it into an appropriate enchantment, matching the behavior in the UI
                    var heldItem = menu.getEnchantItemSlot().getItem();
                    var modified = EnchantmentConversion.tryFindAppropriateEnchantment(heldItem, oldBrick.enchantment());
                    if (modified.isEmpty() || !modified.get().equals(brick.enchantment()))
                        throw new IllegalStateException("Client tried to move a brick that is not in the expected slot! This is a Desync. Expected: " + oldBrick + ", Actual: " + brick);
                    oldBrick = EnchantmentBrickDataReloadListener.getEnchantmentBrickSafe(modified.get());
                }


                setBrickAtLocation(accessor, menu, null, oldLocation, oldSlot); //Remove the brick from the old location
                setBrickAtLocation(accessor, menu, oldBrick, newLocation, newSlot); //Insert the brick into the new location
                if (player.level() instanceof ServerLevel serverLevel) {
                    PacketDistributor.sendToPlayersTrackingChunk(serverLevel, serverLevel.getChunk(pos).getPos(), new EnchantmentTableConfirmMoveBrickPayload(pos));
                }

            }
        }

    }

    @Override
    public void serialize(RegistryFriendlyByteBuf buf) {
        BlockPos.STREAM_CODEC.encode(buf, pos);
        EnchantmentBrick.STREAM_LOOKUP_CODEC.encode(buf, Optional.of(brick));
        buf.writeInt(oldSlot);
        BrickLocation.STREAM_CODEC.encode(buf, oldLocation);
        buf.writeInt(newSlot);
        BrickLocation.STREAM_CODEC.encode(buf, newLocation);
    }

    public EnchantmentBrick getBrickAtLocation(Player player, Level level, BrickLocation location, int slot) {
        if (level.getBlockEntity(pos) instanceof EnchantingTableAccessor accessor) {
            if (player.containerMenu instanceof NewEnchantingTableMenu menu) {
                ItemStack stack = menu.getEnchantItemSlot().getItem();
                var component = stack.getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, WaywardItemEnchantmentsDataComponent.EMPTY);
                //TODO
                return switch (location) {
                    case BOOK -> accessor.enchmod$getBricks().get(slot).orElseThrow();
                    case ENCHANTMENTS -> getBrickFromBelt(component.enchantments(), slot, false);
                    case CURSED_ENCHANTMENTS -> getBrickFromBelt(component.cursedEnchantments(), slot, false);
                };
            }
        }
        return null;
    }

    @SuppressWarnings("OptionalGetWithoutIsPresent")
    public EnchantmentBrick getBrickFromBelt(StoredEnchantmentBelt belt, int index, boolean curse) {
        var optional = belt.getStoredEnchantments().get(index);
        if (optional.isEmpty()) {
            throw new IllegalStateException("No enchantment brick found at index " + index + " in the belt: " + belt);
        }
        var storedBrick = optional.get();
        if (storedBrick.isInvalid()) {
            throw new IllegalStateException("Enchantment brick carries an empty enchantment holder at index " + index + " in the belt: " + belt);
        }
        return storedBrick.getEnchantmentBrick().get();
    }

    public void setBrickAtLocation(EnchantingTableAccessor accessor, NewEnchantingTableMenu menu, EnchantmentBrick brick, BrickLocation location, int slot) {
        ItemStack stack = menu.getEnchantItemSlot().getItem();
        var component = stack.getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, WaywardItemEnchantmentsDataComponent.EMPTY);

        switch (location) {
            case BOOK -> {
                // Update the bricks in the enchanting table
                List<Optional<EnchantmentBrick>> bricks = new ArrayList<>(accessor.enchmod$getBricks());
                bricks.set(slot, Optional.ofNullable(brick));
                menu.setBricks(bricks, true);
            }
            case ENCHANTMENTS, CURSED_ENCHANTMENTS -> {
                boolean cursed = location == BrickLocation.CURSED_ENCHANTMENTS;
                if (brick != null) {
                    if (!brick.isCurse()) {
                        component = component.wedgeBrick(brick, cursed, slot);
                    }
                    else if (cursed) {
                        component = component.addCurse(brick);
                        EnchantmentComponentHandler.modifyRarityForCapacity(stack, component);
                    }
                }
                else {
                    component = component.removeBrick(cursed, slot);
                }
            }
        }
        stack.set(ModDataComponents.ENCHANTMENT_BRICKS, component);
        if (component.hasEnchantments() && stack.is(Items.BOOK)) {
            ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
            book.applyComponents(stack.getComponents());
            stack = book;
        }

        menu.getEnchantItemSlot().set(stack);
    }
}
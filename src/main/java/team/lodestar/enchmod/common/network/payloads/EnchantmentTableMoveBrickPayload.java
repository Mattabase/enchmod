package team.lodestar.enchmod.common.network.payloads;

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
import team.lodestar.enchmod.common.menu.*;
import team.lodestar.enchmod.mixin_extras.*;
import team.lodestar.enchmod.registry.*;
import team.lodestar.lodestone.systems.network.*;

import java.util.*;

public class EnchantmentTableMoveBrickPayload extends OneSidedPayloadData {

    public static final StringRepresentable.EnumCodec<BrickLocation> CODEC = StringRepresentable.fromEnum(BrickLocation::values);

    public static final StreamCodec<ByteBuf, BrickLocation> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    public enum BrickLocation implements StringRepresentable {
        BOOK("book"),
        BELT("belt"),
        CURSED_BELT_CURSE("cursed_belt_curse"),
        CURSED_BELT_ENCHANTMENT("cursed_belt_enchantment");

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
        this.brick = EnchantmentBrick.STREAM_CODEC.decode(buf).orElseThrow();
        this.oldSlot = buf.readInt();
        this.oldLocation = STREAM_CODEC.decode(buf);
        this.newSlot = buf.readInt();
        this.newLocation = STREAM_CODEC.decode(buf);
    }

    public EnchantmentBrick getBrickAtLocation(Player player, Level level, BrickLocation location, int slot) {
        if (level.getBlockEntity(pos) instanceof EnchantingTableAccessor accessor) {
            if (player.containerMenu instanceof NewEnchantingTableMenu menu) {
                ItemStack stack = menu.getEnchantItemSlot().getItem();
                var component = stack.getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, EnchantmentBrickDataComponent.EMPTY);
                //TODO
                return switch (location) {
                    case BOOK -> accessor.enchmod$getBricks().get(slot).orElseThrow();
                    case BELT -> getBrickFromBelt(component.getEnchantmentBelt(), slot, false);
                    case CURSED_BELT_CURSE -> getBrickFromBelt(component.getCursedBelt(), slot, true);
                    case CURSED_BELT_ENCHANTMENT -> getBrickFromBelt(component.getCursedBelt(), slot, false);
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

    public void setBrickAtLocation(Player player, Level level, EnchantmentBrick brick, BrickLocation location, int slot) {
        if (level.getBlockEntity(pos) instanceof EnchantingTableAccessor accessor) {
            if (player.containerMenu instanceof NewEnchantingTableMenu menu) {
                ItemStack stack = menu.getEnchantItemSlot().getItem();
                var component = stack.getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, EnchantmentBrickDataComponent.EMPTY);

                switch (location) {
                    case BOOK -> {
                        // Update the bricks in the enchanting table
                        List<Optional<EnchantmentBrick>> bricks = new ArrayList<>(accessor.enchmod$getBricks());
                        bricks.set(slot, Optional.ofNullable(brick));
                        menu.setBricks(bricks, true);
                    }
                    case BELT -> {
                        if (brick != null) {
                            component = component.wedgeBrick(brick, slot);
                        }
                        else {
                            component = component.removeBrick(false, slot);
                        }
                    }
                    //TODO I am so sleepy both the cursed belt ones need to be actually properly written.
                    case CURSED_BELT_CURSE -> {
                        if (brick != null) {
                            component = component.wedgeBrick(brick, slot);
                        }
                        else {
                            component = component.removeBrick(true, slot);
                        }
                    }
                    case CURSED_BELT_ENCHANTMENT -> {
                        if (brick != null) {
                            component = component.wedgeBrick(brick, slot);
                        }
                        else {
                            component = component.removeBrick(true, slot);
                        }
                    }
                }
                stack.set(ModDataComponents.ENCHANTMENT_BRICKS, component);
                //TODO: make some cleaner system for this
                if (!component.hasEnchantments() && stack.is(Items.ENCHANTED_BOOK)) {
                    ItemStack book = new ItemStack(Items.BOOK);
                    book.applyComponents(stack.getComponents());
                    stack = book;
                }
                if (component.hasEnchantments() && stack.is(Items.BOOK)) {
                    ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
                    book.applyComponents(stack.getComponents());
                    stack = book;
                }

                menu.getEnchantItemSlot().set(stack);
            }
        }
    }
    @Override
    public void handle(IPayloadContext iPayloadContext) {
        Player player = iPayloadContext.player();
        Level level = player.level();
        EnchantmentBrick clientBrick = brick; //The Brick the client tried to insert
        EnchantmentBrick oldBrick = getBrickAtLocation(player, level, oldLocation, oldSlot);
        if (!clientBrick.equals(oldBrick)) {
            throw new IllegalStateException("Client tried to move a brick that is not in the expected slot! This is a Desync. Expected: " + oldBrick + ", Actual: " + clientBrick);
        }
        setBrickAtLocation(player, level, null, oldLocation, oldSlot); //Remove the brick from the old location
        setBrickAtLocation(player, level, oldBrick, newLocation, newSlot); //Insert the brick into the new location

        if (player.level() instanceof ServerLevel serverLevel) {
            PacketDistributor.sendToPlayersTrackingChunk(serverLevel, serverLevel.getChunk(pos).getPos(), new EnchantmentTableConfirmMoveBrickPayload());
        }
    }

    @Override
    public void serialize(FriendlyByteBuf buf) {
        BlockPos.STREAM_CODEC.encode(buf, pos);
        EnchantmentBrick.STREAM_CODEC.encode(buf, Optional.of(brick));
        buf.writeInt(oldSlot);
        STREAM_CODEC.encode(buf, oldLocation);
        buf.writeInt(newSlot);
        STREAM_CODEC.encode(buf, newLocation);
    }
}
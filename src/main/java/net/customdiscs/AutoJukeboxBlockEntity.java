package net.customdiscs;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.StopSoundS2CPacket;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class AutoJukeboxBlockEntity extends BlockEntity implements Inventory, NamedScreenHandlerFactory {

    public static final int SLOT_COUNT = 18;
    private static final int MIN_VOLUME = 1;
    private static final int MAX_VOLUME = 10;

    private DefaultedList<ItemStack> items = DefaultedList.ofSize(SLOT_COUNT, ItemStack.EMPTY);
    private int currentIndex = 0;
    private int ticksRemaining = 0;
    private int volume = 4;

    /** 0 = stopped, 1 = playing, 2 = paused */
    private int playState = 0;

    private Identifier lastSoundId = null;

    private final PropertyDelegate propertyDelegate = new PropertyDelegate() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> playState;
                case 1 -> volume;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) playState = value;
            else if (index == 1) volume = value;
        }

        @Override
        public int size() {
            return 2;
        }
    };

    public AutoJukeboxBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.AUTO_JUKEBOX_ENTITY, pos, state);
    }

    // ---- playback controls ----

    public void play() {
        if (playState == 1) return; // already playing, never trigger a second sound
        int index = currentIndex;
        if (playState == 0) {
            int next = findNextFilled(0);
            if (next == -1) return;
            index = next;
        }
        currentIndex = index;
        startTrack(index);
        playState = 1;
        markDirty();
    }

    public void pause() {
        if (playState != 1) return;
        stopCurrentSound();
        playState = 2;
        markDirty();
    }

    public void stop() {
        stopCurrentSound();
        playState = 0;
        currentIndex = 0;
        ticksRemaining = 0;
        markDirty();
    }

    public void increaseVolume() {
        if (volume < MAX_VOLUME) {
            volume++;
            markDirty();
        }
    }

    public void decreaseVolume() {
        if (volume > MIN_VOLUME) {
            volume--;
            markDirty();
        }
    }

    // ---- server tick ----

    public void serverTick(World world, BlockPos pos) {
        if (playState != 1) return;
        if (ticksRemaining > 0) {
            ticksRemaining--;
            return;
        }
        // Current track ended naturally (no stacking risk here — it already finished).
        int next = findNextFilled(currentIndex + 1);
        if (next == -1) {
            playState = 0;
            markDirty();
            return;
        }
        currentIndex = next;
        startTrack(currentIndex);
        markDirty();
    }

    private int findNextFilled(int from) {
        for (int step = 0; step < SLOT_COUNT; step++) {
            int i = (from + step) % SLOT_COUNT;
            ItemStack stack = items.get(i);
            if (!stack.isEmpty() && AutoJukeboxBlock.songIndexForItem(stack) >= 0) {
                return i;
            }
        }
        return -1;
    }

    private void startTrack(int slotIndex) {
        if (world == null || world.isClient) return;
        ItemStack stack = items.get(slotIndex);
        int songIndex = AutoJukeboxBlock.songIndexForItem(stack);
        if (songIndex < 0) {
            playState = 0;
            return;
        }
        SoundEvent sound = AutoJukeboxBlock.soundFor(songIndex);
        lastSoundId = sound.getId();
        // Positional sound — already gets quieter with distance from this block automatically.
        world.playSound(null, pos, sound, SoundCategory.RECORDS, (float) volume, 1.0f);
        ticksRemaining = (int) Math.round(AutoJukeboxBlock.PLAYLIST_LENGTHS_SECONDS[songIndex] * 20.0);
    }

    /** Actually silences whatever is currently audible, instead of just changing internal state. */
    private void stopCurrentSound() {
        if (lastSoundId == null || !(world instanceof ServerWorld serverWorld)) return;
        StopSoundS2CPacket packet = new StopSoundS2CPacket(lastSoundId, SoundCategory.RECORDS);
        for (ServerPlayerEntity player : serverWorld.getPlayers()) {
            player.networkHandler.sendPacket(packet);
        }
    }

    @Override
    public void markRemoved() {
        stopCurrentSound();
        super.markRemoved();
    }

    // ---- Inventory ----

    @Override
    public int size() {
        return SLOT_COUNT;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getStack(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeStack(int slot, int amount) {
        ItemStack result = Inventories.splitStack(items, slot, amount);
        if (!result.isEmpty()) markDirty();
        return result;
    }

    @Override
    public ItemStack removeStack(int slot) {
        return Inventories.removeStack(items, slot);
    }

    @Override
    public void setStack(int slot, ItemStack stack) {
        items.set(slot, stack);
        if (stack.getCount() > getMaxCountPerStack()) {
            stack.setCount(getMaxCountPerStack());
        }
        markDirty();
    }

    @Override
    public boolean canPlayerUse(PlayerEntity player) {
        if (world == null || world.getBlockEntity(pos) != this) return false;
        return player.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }

    @Override
    public void clear() {
        items.clear();
    }

    // ---- screen factory ----

    @Override
    public Text getDisplayName() {
        return Text.translatable("block.customdiscs.auto_jukebox");
    }

    @Override
    public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
        return new AutoJukeboxScreenHandler(syncId, playerInventory, this, propertyDelegate);
    }

    // ---- persistence ----

    @Override
    protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        super.writeNbt(nbt, registries);
        Inventories.writeNbt(nbt, items, registries);
        nbt.putInt("CurrentIndex", currentIndex);
        nbt.putInt("TicksRemaining", ticksRemaining);
        nbt.putInt("PlayState", playState);
        nbt.putInt("Volume", volume);
    }

    @Override
    protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        super.readNbt(nbt, registries);
        items = DefaultedList.ofSize(SLOT_COUNT, ItemStack.EMPTY);
        Inventories.readNbt(nbt, items, registries);
        currentIndex = nbt.getInt("CurrentIndex");
        ticksRemaining = nbt.getInt("TicksRemaining");
        playState = nbt.getInt("PlayState");
        volume = nbt.contains("Volume") ? nbt.getInt("Volume") : 4;
    }
}

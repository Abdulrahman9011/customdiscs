package net.customdiscs;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.BlockRenderType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class AutoJukeboxBlock extends BlockWithEntity {

    public AutoJukeboxBlock(Settings settings) {
        super(settings);
    }

    public static final com.mojang.serialization.MapCodec<AutoJukeboxBlock> CODEC = createCodec(AutoJukeboxBlock::new);

    @Override
    public com.mojang.serialization.MapCodec<AutoJukeboxBlock> getCodec() {
        return CODEC;
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new AutoJukeboxBlockEntity(pos, state);
    }

    @Override
    protected BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos,
                                  PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient) {
            BlockEntity be = world.getBlockEntity(pos);
            if (be instanceof AutoJukeboxBlockEntity jukebox) {
                player.openHandledScreen(jukebox);
            }
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return world.isClient ? null : (w, pos, st, be) -> {
            if (be instanceof AutoJukeboxBlockEntity jukebox) {
                jukebox.serverTick(w, pos);
            }
        };
    }

    /**
     * The full playlist, in order. When one track finishes, the next one in this
     * list starts automatically, looping back to the start at the end.
     * id -> length in seconds (must match the matching jukebox_song JSON file).
     */
    public static final String[] PLAYLIST_IDS = {
            "al_muddaththir", "as_sajdah", "at_tahrim", "al_fatihah", "al_maidah",
            "an_naml", "al_araf", "al_baqarah", "sad", "ar_rahman", "at_tawbah_82",
            "al_imran_169", "yasin", "al_araf_2", "at_tawbah", "al_imran", "an_nisa"
    };

    public static final double[] PLAYLIST_LENGTHS_SECONDS = {
            257.4, 167.9, 149.9, 43.8, 152.3, 176.8, 56.7, 106.4, 54.8, 62.1, 65.9,
            49.8, 162.3, 84.0, 62.0, 175.0, 64.9
    };

    public static SoundEvent soundFor(int index) {
        return SoundEvent.of(Identifier.of("customdiscs", PLAYLIST_IDS[index]));
    }

    /** Maps a disc ItemStack (e.g. customdiscs:music_disc_al_fatihah) to its index in PLAYLIST_IDS, or -1. */
    public static int songIndexForItem(ItemStack stack) {
        if (stack.isEmpty()) return -1;
        Identifier id = Registries.ITEM.getId(stack.getItem());
        if (!id.getNamespace().equals("customdiscs")) return -1;
        String prefix = "music_disc_";
        String path = id.getPath();
        if (!path.startsWith(prefix)) return -1;
        String songId = path.substring(prefix.length());
        for (int i = 0; i < PLAYLIST_IDS.length; i++) {
            if (PLAYLIST_IDS[i].equals(songId)) return i;
        }
        return -1;
    }
}

package net.customdiscs;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.block.jukebox.JukeboxSong;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

import java.util.ArrayList;
import java.util.List;

/**
 * Registers every custom music disc item.
 *
 * Each entry below corresponds to:
 *   - a JSON file in resources/data/customdiscs/jukebox_song/<id>.json
 *   - an .ogg file in resources/assets/customdiscs/sounds/<id>.ogg
 *   - a sounds.json entry
 *   - a models/item/music_disc_<id>.json item model
 *   - lang entries in lang/en_us.json
 */
public class ModItems {

    private static final List<Item> ALL_DISCS = new ArrayList<>();

    public static final Item MUSIC_DISC_AL_MUDDATHTHIR = registerDisc("al_muddaththir");
    public static final Item MUSIC_DISC_AS_SAJDAH       = registerDisc("as_sajdah");
    public static final Item MUSIC_DISC_AT_TAHRIM        = registerDisc("at_tahrim");
    public static final Item MUSIC_DISC_AL_FATIHAH       = registerDisc("al_fatihah");
    public static final Item MUSIC_DISC_AL_MAIDAH        = registerDisc("al_maidah");
    public static final Item MUSIC_DISC_AN_NAML          = registerDisc("an_naml");
    public static final Item MUSIC_DISC_AL_ARAF          = registerDisc("al_araf");
    public static final Item MUSIC_DISC_AL_BAQARAH       = registerDisc("al_baqarah");
    public static final Item MUSIC_DISC_SAD              = registerDisc("sad");
    public static final Item MUSIC_DISC_AR_RAHMAN        = registerDisc("ar_rahman");
    public static final Item MUSIC_DISC_AT_TAWBAH_82     = registerDisc("at_tawbah_82");
    public static final Item MUSIC_DISC_AL_IMRAN_169     = registerDisc("al_imran_169");
    public static final Item MUSIC_DISC_YASIN            = registerDisc("yasin");
    public static final Item MUSIC_DISC_AL_ARAF_2        = registerDisc("al_araf_2");
    public static final Item MUSIC_DISC_AT_TAWBAH        = registerDisc("at_tawbah");
    public static final Item MUSIC_DISC_AL_IMRAN         = registerDisc("al_imran");
    public static final Item MUSIC_DISC_AN_NISA          = registerDisc("an_nisa");

    private static Item registerDisc(String id) {
        // Registry key for the matching jukebox_song data file (data/customdiscs/jukebox_song/<id>.json)
        RegistryKey<JukeboxSong> songKey = RegistryKey.of(RegistryKeys.JUKEBOX_SONG, Identifier.of("customdiscs", id));

        // Pre-1.21.2 item registration style (target is 1.21.1) — no .registryKey(...) needed here.
        Item item = new Item(new Item.Settings()
                .maxCount(1)
                .jukeboxPlayable(songKey)
                .rarity(Rarity.RARE));

        Item registered = Registry.register(Registries.ITEM, Identifier.of("customdiscs", "music_disc_" + id), item);
        ALL_DISCS.add(registered);
        return registered;
    }

    public static void initialize() {
        // Add every custom disc to the Tools & Utilities creative tab.
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> {
            ALL_DISCS.forEach(entries::add);
        });
    }
}

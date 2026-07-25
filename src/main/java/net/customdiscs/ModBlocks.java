package net.customdiscs;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.entity.BlockEntityType;

public class ModBlocks {

    public static final Block AUTO_JUKEBOX = registerBlock("auto_jukebox",
            new AutoJukeboxBlock(AbstractBlock.Settings.create()
                    .mapColor(MapColor.BROWN)
                    .strength(2.0f)
                    .sounds(BlockSoundGroup.WOOD)));

    public static BlockEntityType<AutoJukeboxBlockEntity> AUTO_JUKEBOX_ENTITY;

    private static Block registerBlock(String name, Block block) {
        Identifier id = Identifier.of("customdiscs", name);
        Block registered = Registry.register(Registries.BLOCK, id, block);
        Registry.register(Registries.ITEM, id, new BlockItem(registered, new Item.Settings()));
        return registered;
    }

    public static void initialize() {
        AUTO_JUKEBOX_ENTITY = Registry.register(
                Registries.BLOCK_ENTITY_TYPE,
                Identifier.of("customdiscs", "auto_jukebox"),
                FabricBlockEntityTypeBuilder.create(AutoJukeboxBlockEntity::new, AUTO_JUKEBOX).build()
        );

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(entries -> {
            entries.add(AUTO_JUKEBOX.asItem());
        });
    }
}

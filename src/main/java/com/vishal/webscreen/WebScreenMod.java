package com.vishal.webscreen;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WebScreenMod implements ModInitializer {
    public static final String MOD_ID = "webscreen";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final Block WEB_SCREEN_BLOCK = new WebScreenBlock(
            AbstractBlock.Settings.create().strength(1.5f).sounds(BlockSoundGroup.METAL).nonOpaque()
    );

    public static final Block WEB_SPEAKER_BLOCK = new WebSpeakerBlock(
            AbstractBlock.Settings.create().strength(1.5f).sounds(BlockSoundGroup.WOOD)
    );

    public static final Item WEB_REMOTE_ITEM = new Item(new Item.Settings().maxCount(1));

    public static BlockEntityType<WebScreenBlockEntity> WEB_SCREEN_ENTITY;

    @Override
    public void onInitialize() {
        Identifier blockId = Identifier.of(MOD_ID, "web_screen");
        Identifier speakerId = Identifier.of(MOD_ID, "web_speaker");
        Identifier remoteId = Identifier.of(MOD_ID, "web_remote");

        Registry.register(Registries.BLOCK, blockId, WEB_SCREEN_BLOCK);
        Registry.register(Registries.ITEM, blockId, new BlockItem(WEB_SCREEN_BLOCK, new Item.Settings()));

        Registry.register(Registries.BLOCK, speakerId, WEB_SPEAKER_BLOCK);
        Registry.register(Registries.ITEM, speakerId, new BlockItem(WEB_SPEAKER_BLOCK, new Item.Settings()));

        Registry.register(Registries.ITEM, remoteId, WEB_REMOTE_ITEM);

        WEB_SCREEN_ENTITY = Registry.register(
                Registries.BLOCK_ENTITY_TYPE,
                Identifier.of(MOD_ID, "web_screen_entity"),
                BlockEntityType.Builder.create(WebScreenBlockEntity::new, WEB_SCREEN_BLOCK).build()
        );

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(entries -> {
            entries.add(WEB_SCREEN_BLOCK);
            entries.add(WEB_SPEAKER_BLOCK);
            entries.add(WEB_REMOTE_ITEM);
        });
    }
}

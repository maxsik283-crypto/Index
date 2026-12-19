package com.screammod;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public class ModItems {
	// Этап 1: 9 земли -> спрессованная земля
	public static final Item COMPRESSED_DIRT = register("compressed_dirt",
			new Item(new Item.Settings()));

	// Этап 2: деревянная кирка в центре + 8 спрессованной земли вокруг
	public static final Item SCREAMING_PICKAXE = register("screaming_pickaxe",
			new ScreamingPickaxeItem(ToolMaterials.NETHERITE, new Item.Settings()
					.rarity(Rarity.EPIC)
					.fireproof()
					.attributeModifiers(PickaxeItem.createAttributeModifiers(ToolMaterials.NETHERITE, 3.0f, -2.6f))));

	private static Item register(String id, Item item) {
		return Registry.register(Registries.ITEM, Identifier.of(ScreamMod.MOD_ID, id), item);
	}

	public static void init() {
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entries -> entries.add(COMPRESSED_DIRT));
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> entries.add(SCREAMING_PICKAXE));
	}
}

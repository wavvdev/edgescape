package com.rs.game.content.world.areas.edgeville;

import com.rs.plugin.annotations.PluginEventHandler;
import com.rs.plugin.handlers.NPCClickHandler;
import com.rs.utils.shop.ShopsHandler;

@PluginEventHandler
public class EdgePKShops {

	public static NPCClickHandler handlePKMeleeShop = new NPCClickHandler(new Object[] { 3223 }, e -> {
		if (e.getOption().equalsIgnoreCase("talk-to"))
			ShopsHandler.openShop(e.getPlayer(), "pk_melee_shop");
	});

	public static NPCClickHandler handlePKRangeShop = new NPCClickHandler(new Object[] { 1860 }, e -> {
		if (e.getOption().equalsIgnoreCase("talk-to"))
			ShopsHandler.openShop(e.getPlayer(), "pk_range_shop");
	});

	public static NPCClickHandler handlePKMagicShop = new NPCClickHandler(new Object[] { 553 }, e -> {
		if (e.getOption().equalsIgnoreCase("talk-to"))
			ShopsHandler.openShop(e.getPlayer(), "pk_magic_shop");
	});

	public static NPCClickHandler handlePKArmorShop = new NPCClickHandler(new Object[] { 548 }, e -> {
		if (e.getOption().equalsIgnoreCase("talk-to"))
			ShopsHandler.openShop(e.getPlayer(), "pk_armor_shop");
	});

	public static NPCClickHandler handlePKFoodShop = new NPCClickHandler(new Object[] { 3225 }, e -> {
		if (e.getOption().equalsIgnoreCase("talk-to"))
			ShopsHandler.openShop(e.getPlayer(), "pk_food_pots_shop");
	});

	public static NPCClickHandler handlePKAccessoriesShop = new NPCClickHandler(new Object[] { 549 }, e -> {
		if (e.getOption().equalsIgnoreCase("talk-to"))
			ShopsHandler.openShop(e.getPlayer(), "pk_accessories_shop");
	});
}

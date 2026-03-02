package com.rs.game.content.commands.normal;

import com.rs.engine.command.Commands;
import com.rs.game.model.entity.player.Skills;
import com.rs.lib.Constants;
import com.rs.lib.game.Rights;
import com.rs.lib.game.Tile;
import com.rs.plugin.annotations.PluginEventHandler;
import com.rs.plugin.annotations.ServerStartupEvent;

@PluginEventHandler
public class PKCommands {

	private static void setStats(com.rs.game.model.entity.player.Player p, int att, int str, int def, int range, int prayer, int magic, int hp) {
		int[][] stats = {
			{Constants.ATTACK, att}, {Constants.STRENGTH, str}, {Constants.DEFENSE, def},
			{Constants.RANGE, range}, {Constants.PRAYER, prayer}, {Constants.MAGIC, magic},
			{Constants.HITPOINTS, hp}
		};
		for (int[] s : stats) {
			p.getSkills().set(s[0], s[1]);
			p.getSkills().setXp(s[0], Skills.getXPForLevel(s[1]));
		}
		// Set all non-combat to 1 except summoning/dung
		int[] skilling = {Constants.COOKING, Constants.WOODCUTTING, Constants.FLETCHING, Constants.FISHING,
			Constants.FIREMAKING, Constants.CRAFTING, Constants.SMITHING, Constants.MINING,
			Constants.HERBLORE, Constants.AGILITY, Constants.THIEVING, Constants.RUNECRAFTING,
			Constants.SLAYER, Constants.FARMING, Constants.HUNTER, Constants.CONSTRUCTION};
		for (int sk : skilling) {
			p.getSkills().set(sk, 1);
			p.getSkills().setXp(sk, 0);
		}
		p.getSkills().set(Constants.SUMMONING, 1);
		p.getSkills().setXp(Constants.SUMMONING, 0);
		p.getSkills().set(Constants.DUNGEONEERING, 1);
		p.getSkills().setXp(Constants.DUNGEONEERING, 0);
		p.getAppearance().generateAppearanceData();
		p.heal(p.getMaxHitpoints());
		p.getPrayer().restorePrayer(990);
		p.sendMessage("Stats set! Combat level: " + p.getSkills().getCombatLevelWithSummoning());
	}

	@ServerStartupEvent
	public static void loadCommands() {

		// === BUILD PRESETS ===

		Commands.add(Rights.PLAYER, "pure", "Sets your account to a 1 defence pure build.", (p, args) -> {
			setStats(p, 99, 99, 1, 99, 52, 99, 99);
		});

		Commands.add(Rights.PLAYER, "zerker,zerk", "Sets your account to a zerker (45 def) build.", (p, args) -> {
			setStats(p, 99, 99, 45, 99, 52, 99, 99);
		});

		Commands.add(Rights.PLAYER, "voider,void", "Sets your account to a void (42 def) build.", (p, args) -> {
			setStats(p, 99, 99, 42, 99, 52, 99, 99);
		});

		Commands.add(Rights.PLAYER, "barrowspure,bpure", "Sets your account to a barrows pure (70 def) build.", (p, args) -> {
			setStats(p, 99, 99, 70, 99, 70, 99, 99);
		});

		Commands.add(Rights.PLAYER, "tank", "Sets your account to a tank build.", (p, args) -> {
			setStats(p, 75, 99, 99, 99, 70, 99, 99);
		});

		Commands.add(Rights.PLAYER, "maxmelee,melee", "Sets your account to a maxed melee build.", (p, args) -> {
			setStats(p, 99, 99, 99, 99, 52, 99, 99);
		});

		Commands.add(Rights.PLAYER, "maxmain,main,max", "Maxes out all your combat stats.", (p, args) -> {
			setStats(p, 99, 99, 99, 99, 99, 99, 99);
			p.getSkills().set(Constants.SUMMONING, 99);
			p.getSkills().setXp(Constants.SUMMONING, Skills.getXPForLevel(99));
			p.getSkills().set(Constants.DUNGEONEERING, 99);
			p.getSkills().setXp(Constants.DUNGEONEERING, Skills.getXPForLevel(99));
			p.getAppearance().generateAppearanceData();
		});

		Commands.add(Rights.PLAYER, "resetstats,reset", "Resets all your stats to level 1.", (p, args) -> {
			for (int i = 0; i <= Constants.DUNGEONEERING; i++) {
				p.getSkills().set(i, i == Constants.HITPOINTS ? 10 : 1);
				p.getSkills().setXp(i, i == Constants.HITPOINTS ? Skills.getXPForLevel(10) : 0);
			}
			p.getAppearance().generateAppearanceData();
			p.sendMessage("All stats reset.");
		});

		Commands.add(Rights.PLAYER, "maxcash, maxgold, maxgp", "Gives yourself the maximum amount of coins possible.", (p, args) -> {
			final int COINS_ID = 995;
			final int MAX_CASH_STACK = Integer.MAX_VALUE;
			p.getInventory().addItemDrop(COINS_ID, MAX_CASH_STACK);
			p.sendMessage("You have been given the maximum cash stack!");
		});


		Commands.add(Rights.PLAYER, "setlevel,setlvl [skill] [level]", "Sets a specific skill to a level. Skill can be name or ID.", (p, args) -> {
			int skill = -1;
			try {
				skill = Integer.parseInt(args[0]);
			} catch (NumberFormatException e) {
				String name = args[0].toLowerCase();
				switch (name) {
					case "attack", "att" -> skill = Constants.ATTACK;
					case "strength", "str" -> skill = Constants.STRENGTH;
					case "defense", "defence", "def" -> skill = Constants.DEFENSE;
					case "range", "ranged" -> skill = Constants.RANGE;
					case "prayer", "pray" -> skill = Constants.PRAYER;
					case "magic", "mage" -> skill = Constants.MAGIC;
					case "hitpoints", "hp", "constitution" -> skill = Constants.HITPOINTS;
					case "summoning", "summ" -> skill = Constants.SUMMONING;
					case "dungeoneering", "dung" -> skill = Constants.DUNGEONEERING;
					default -> { p.sendMessage("Unknown skill: " + name); return; }
				}
			}
			int level = Integer.parseInt(args[1]);
			if (level < 1 || level > 99) {
				p.sendMessage("Level must be between 1 and 99.");
				return;
			}
			if (skill < 0 || skill > Constants.DUNGEONEERING) {
				p.sendMessage("Invalid skill ID.");
				return;
			}
			p.getSkills().set(skill, level);
			p.getSkills().setXp(skill, Skills.getXPForLevel(level));
			p.getAppearance().generateAppearanceData();
			p.sendMessage("Set skill " + skill + " to level " + level + ".");
		});

		// === UTILITY COMMANDS ===

		Commands.add(Rights.PLAYER, "spec", "Restores your special attack to 100%.", (p, args) -> {
			p.getCombatDefinitions().resetSpecialAttack();
			p.sendMessage("Special attack restored.");
		});

		Commands.add(Rights.PLAYER, "heal,restore", "Fully heals you, restores prayer, run energy, and cures poison.", (p, args) -> {
			p.heal(p.getMaxHitpoints());
			p.getPrayer().restorePrayer(990);
			p.setRunEnergy(100);
			p.getPoison().reset();
			p.getCombatDefinitions().resetSpecialAttack();
			p.sendMessage("Fully restored.");
		});

		Commands.add(Rights.PLAYER, "food", "Fills your inventory with sharks, brews, and restores.", (p, args) -> {
			p.getInventory().reset();
			// 10 sharks, 6 brews, 4 restores, 1 super attack, 1 super str, 1 ranging pot, 5 more sharks
			p.getInventory().addItem(385, 10);
			p.getInventory().addItem(6685, 6);
			p.getInventory().addItem(3024, 4);
			p.getInventory().addItem(2436, 1);
			p.getInventory().addItem(2440, 1);
			p.getInventory().addItem(2444, 1);
			p.getInventory().addItem(385, 5);
			p.sendMessage("Inventory filled with PK supplies.");
		});

		Commands.add(Rights.PLAYER, "bank", "Opens the bank interface.", (p, args) -> {
			p.getBank().open();
		});

		// === TELEPORT COMMANDS ===

		Commands.add(Rights.PLAYER, "edge,home,edgeville", "Teleports you to Edgeville bank.", (p, args) -> {
			p.setNextTile(Tile.of(3094, 3493, 0));
			p.sendMessage("Teleported to Edgeville.");
		});

		Commands.add(Rights.PLAYER, "duel,da", "Teleports you to the Duel Arena.", (p, args) -> {
			p.setNextTile(Tile.of(3365, 3275, 0));
			p.sendMessage("Teleported to Duel Arena.");
		});

		Commands.add(Rights.PLAYER, "cw,clanwars", "Teleports you to Clan Wars.", (p, args) -> {
			p.setNextTile(Tile.of(2993, 9679, 0));
			p.sendMessage("Teleported to Clan Wars.");
		});

		Commands.add(Rights.PLAYER, "mage,magebank", "Teleports you to the Mage Bank (deep wilderness).", (p, args) -> {
			p.setNextTile(Tile.of(2539, 4716, 0));
			p.sendMessage("Teleported to Mage Bank.");
		});

		Commands.add(Rights.PLAYER, "graves,graveyard", "Teleports you to the Graveyard (lvl 18 wildy).", (p, args) -> {
			p.setNextTile(Tile.of(3164, 3672, 0));
			p.sendMessage("Teleported to Graveyard.");
		});

		Commands.add(Rights.PLAYER, "gdz,greendragons", "Teleports you to Green Dragons (lvl 13 wildy).", (p, args) -> {
			p.setNextTile(Tile.of(3343, 3662, 0));
			p.sendMessage("Teleported to Green Dragons.");
		});

		// === SKULL ===

		Commands.add(Rights.PLAYER, "skull", "Skulls yourself.", (p, args) -> {
			p.setWildernessSkull();
			p.sendMessage("You are now skulled.");
		});

		Commands.add(Rights.PLAYER, "unskull", "Removes your skull.", (p, args) -> {
			p.removeSkull();
			p.sendMessage("Skull removed.");
		});

		// === INFO ===

		Commands.add(Rights.PLAYER, "kdr", "Shows your kill/death ratio.", (p, args) -> {
			int kills = p.getKillCount();
			int deaths = p.getDeathCount();
			double ratio = deaths == 0 ? kills : (double) kills / deaths;
			p.sendMessage("Kills: " + kills + " | Deaths: " + deaths + " | KDR: " + String.format("%.2f", ratio));
		});
	}
}

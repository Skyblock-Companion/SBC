# SkyBlock Companion - changelog

## [Beta 0.4](https://github.com/Skyblock-Companion/SBC/releases/tag/beta-0.4)

### New Features

#### Items

+ Added every enchanted book, pet, rune and potion to the Item List, each level and rarity on its own. - [62e05d5](https://github.com/Skyblock-Companion/SBC/commit/62e05d5)
    + Each has its icon, tooltip, price and own page. Search finds them by name or by kind, like "legendary pet" or "sharpness v", and F stars them.
    + R and U over a book, pet, rune or potion in an inventory open its own page.

#### Slayer

+ Added the Tier 5 Wolf Slayer boss, the Packmaster Soul: the boss bar, the Damage Indicator, the slayer card, its minibosses, and the new Restless Cave in the Moonglade Marsh. - [2df6b31](https://github.com/Skyblock-Companion/SBC/commit/2df6b31)

#### General

+ Added support for Minecraft 26.4.1. The file for 26.4 runs on both.

### Improvements

#### Items

+ The number on the Item List counts everything in it: items, books, pets, runes, potions, and the NPCs, mobs and places of the World tab. All shows those too, after the items. - [62e05d5](https://github.com/Skyblock-Companion/SBC/commit/62e05d5)
+ Recipes, shops and mob drops of pets, books, runes and potions are on their pages, and the Craft filter has the pets you can craft. - [62e05d5](https://github.com/Skyblock-Companion/SBC/commit/62e05d5)
+ Trackers and cards write books, runes and potions by their real name, like "Ice Rune I". - [62e05d5](https://github.com/Skyblock-Companion/SBC/commit/62e05d5)
+ A pet's page says what George pays on a line of its own. - [48dde3e](https://github.com/Skyblock-Companion/SBC/commit/48dde3e)
+ Updated the Bits Helper prices, and added the Butcher enchant short name. - [7a5a4b2](https://github.com/Skyblock-Companion/SBC/commit/7a5a4b2)

#### HUD

+ A card you move stays where you put it when you change the window size or GUI scale. A card near the right edge stays on the right, one at the bottom stays at the bottom, one in the middle stays in the middle. - [d38d2bb](https://github.com/Skyblock-Companion/SBC/commit/d38d2bb)

#### Mining

+ Added the Golemheart Lantern to Deployables. - [a606e9d](https://github.com/Skyblock-Companion/SBC/commit/a606e9d)

#### Minions

+ Added profit for the new Copper, Cod, Salmon, Pufferfish, Tropical Fish, Squid and Sponge minions. - [7a5a4b2](https://github.com/Skyblock-Companion/SBC/commit/7a5a4b2)

#### General

+ The game data inside the mod is from after the SkyBlock 0.28 update, so the Golemforge and the new Deep Caverns have their fairy souls, eggs and collections even offline or on the first start. - [ad92865](https://github.com/Skyblock-Companion/SBC/commit/ad92865)

### Fixes

#### Slayer

+ Fixed the mod no longer finding your own slayer boss after SkyBlock 0.28 changed its name tag. The boss bar, the kill timer, the line to your boss, Vampire Slayer and the Carry Tracker work again. - [4de5856](https://github.com/Skyblock-Companion/SBC/commit/4de5856)

#### Mining

+ The Golemforge is known by its new name: fairy souls, Hoppity's rabbits, the warp menu and the dungeon quiz question. - [a606e9d](https://github.com/Skyblock-Companion/SBC/commit/a606e9d)
+ The Fossil Solver no longer counts the Claw and Helix fossils, which left the game. - [a606e9d](https://github.com/Skyblock-Companion/SBC/commit/a606e9d)
+ Pickobulus counts the new Golemforge ores. - [a606e9d](https://github.com/Skyblock-Companion/SBC/commit/a606e9d)

#### Garden

+ Brass, the new name of Copper, is read again on the scoreboard, in the tab list and in SkyMart prices. - [c17cb3c](https://github.com/Skyblock-Companion/SBC/commit/c17cb3c)
+ The visitor warning knows the Farming Exp Boost by its new name, Epic Farming Growth Boost. - [c17cb3c](https://github.com/Skyblock-Companion/SBC/commit/c17cb3c)

#### Events

+ Bingo steps follow the new way into the mines: Golemforge Chapter III, then Deep Caverns Chapter IV. - [a606e9d](https://github.com/Skyblock-Companion/SBC/commit/a606e9d)
+ Fixed Shiny Pig orbs that give more than one reward staying on screen. - [84aa3da](https://github.com/Skyblock-Companion/SBC/commit/84aa3da)
+ Fixed the "6 Hoppity Eggs!" warning still showing after you turn off the Hoppity's Hunt card. (#11) - [8b52c91](https://github.com/Skyblock-Companion/SBC/commit/8b52c91)

#### Rift

+ Fixed punches not counting on the Punchcard Artifact when the chat line changes colour. - [84aa3da](https://github.com/Skyblock-Companion/SBC/commit/84aa3da)

#### Dungeons

+ Fixed the game freezing when entering the Creeper Beams room. (#9) - [9e072d7](https://github.com/Skyblock-Companion/SBC/commit/9e072d7)
+ Fixed the dungeon map showing the last run when you go from one dungeon straight into the next. (#10) - [4ee7b01](https://github.com/Skyblock-Companion/SBC/commit/4ee7b01)
+ Fixed the quiz answer for how many minions there are. - [7a5a4b2](https://github.com/Skyblock-Companion/SBC/commit/7a5a4b2)

#### Items

+ Fixed books the Bazaar doesn't take, like Sharpness V, showing a Bazaar price of 0. They show their lowest BIN. - [88b54c0](https://github.com/Skyblock-Companion/SBC/commit/88b54c0)
+ Pet Luck is now Pet Growth in stats and on the hotbar. - [c17cb3c](https://github.com/Skyblock-Companion/SBC/commit/c17cb3c)

#### Menus

+ Fixed searching a pet in the Auction House searching an item with a similar name, like Bee Hive for "bee". Pets are in the search with their price per rarity, and the Max pet button works on them. (#8) - [5337086](https://github.com/Skyblock-Companion/SBC/commit/5337086)
+ Fixed an Ender Chest page not being remembered when you open it right after joining. - [7b5c0ce](https://github.com/Skyblock-Companion/SBC/commit/7b5c0ce)

#### HUD

+ Fixed "This island" in the HUD editor showing cards of other islands too. It shows the general cards, the ones of the area you are in, and what is on your screen now. - [824223a](https://github.com/Skyblock-Companion/SBC/commit/824223a)

#### Commands

+ Fixed the game closing on Minecraft 26.4 when you use a command the mod suggests words for, like /warp, /gfs or /bz, and the server doesn't list it. - [b008f82](https://github.com/Skyblock-Companion/SBC/commit/b008f82)

### Removed Features

#### Mining

+ Removed the Deep Caverns guide: the island was rebuilt and its old route leads nowhere. - [a606e9d](https://github.com/Skyblock-Companion/SBC/commit/a606e9d)

## [Beta 0.3.1](https://github.com/Skyblock-Companion/SBC/releases/tag/beta-0.3.1)

### Fixes

#### General

+ Fixed a crash on Minecraft 26.2 and 26.3 as soon as you joined a world or a server. (#6) - [b7aae8b](https://github.com/Skyblock-Companion/SBC/commit/b7aae8b)

## [Beta 0.3](https://github.com/Skyblock-Companion/SBC/releases/tag/beta-0.3)

On Minecraft 26.2 and 26.3 this version crashes when you join a world. Use Beta 0.3.1 there.

### New Features

#### Skills

+ Added Collection goals: pick a collection tier to work towards with `/sbc collections goal`. A card counts your collection up to it, and a line says when you will get there. (#3) - [f67dd6b](https://github.com/Skyblock-Companion/SBC/commit/f67dd6b)
    + `/sbc collections goal hard_stone 7` sets one. Without a tier, the goal goes away.

#### Items

+ Added Missing enchants: hold Shift on an item to see the enchants it can still take, above its rarity line. - [b11b829](https://github.com/Skyblock-Companion/SBC/commit/b11b829)
    + An enchant that can't go next to one the item already has, like Blast Protection next to Protection, is left out.

#### Fishing

+ Added the Fishing view: while a fishing rod is in your hand, the Fishing card also shows the sea creature cap, the Golden Fish and your fishing profit. - [3241971](https://github.com/Skyblock-Companion/SBC/commit/3241971)
    + Trophy fish shows only your last catch and what is missing, until you hold its key.
    + Cards that have nothing to do with fishing (reputation, daily quests, minibosses, the next contest) step aside until you put the rod away.

#### HUD

+ Added an Air card: while the vanilla bubbles are hidden, a card above the hotbar says how many seconds of air you have left. - [c650bfd](https://github.com/Skyblock-Companion/SBC/commit/c650bfd)

#### General

+ Added support for Minecraft 26.4. - [6dbf642](https://github.com/Skyblock-Companion/SBC/commit/6dbf642), [60f2bfa](https://github.com/Skyblock-Companion/SBC/commit/60f2bfa), [0c8888c](https://github.com/Skyblock-Companion/SBC/commit/0c8888c)

### Improvements

#### HUD

+ A card gets wider right away and narrower only after 4 seconds, so a catch or a longer number no longer makes it and the cards beside it jump. - [c6fb1ac](https://github.com/Skyblock-Companion/SBC/commit/c6fb1ac)
+ The Reel timer stays above the hotbar the whole time you hold a rod, so casting and reeling no longer move the other cards. - [d01c189](https://github.com/Skyblock-Companion/SBC/commit/d01c189)
+ The scoreboard keeps an event's own lines under it, like the contest bracket under Miria's Contest. - [8458b65](https://github.com/Skyblock-Companion/SBC/commit/8458b65)

#### Foraging

+ Your Forest and Desert Whispers stay known after the tab list stops showing them: the scoreboard has a Whispers line under the powders on Galatea and in Torrhus Canyon, and a perk's tooltip says how many you have of the kind it costs. - [148528b](https://github.com/Skyblock-Companion/SBC/commit/148528b)

#### Slayer

+ The Inferno Demonlord card says what to do with your daggers. - [9ead599](https://github.com/Skyblock-Companion/SBC/commit/9ead599)
    + Near the boss or its demons: the shield to break and how many hits it takes, what to do now (hit, right-click to switch the attunement, or take the other dagger), and the boss's phase and health.
    + With a dagger in hand and no shield near, what each dagger is on.

#### Menus

+ Maxed collections are gold in Hypixel's Collections menus. It's an option of Slot overlays. - [4c9ae7b](https://github.com/Skyblock-Companion/SBC/commit/4c9ae7b)
+ A maxed collection gets the gold card of a maxed skill on the profile page. - [77eed0a](https://github.com/Skyblock-Companion/SBC/commit/77eed0a)
+ The Garden plots panel shows the plot you stand in, with a bright edge and "(you are here)" in its tooltip. - [6d9a5e3](https://github.com/Skyblock-Companion/SBC/commit/6d9a5e3)
+ Market search works without a Booster Cookie: the Search button opens Hypixel's own sign again and the search fills it in. Searching from anywhere else says you need a cookie. - [858bcff](https://github.com/Skyblock-Companion/SBC/commit/858bcff)

#### Minions

+ A Lava Bucket counts as minion fuel. - [133b2c2](https://github.com/Skyblock-Companion/SBC/commit/133b2c2)

#### General

+ The Item List, the warp menu and the other screens open without a wait the first time: island maps and warp pictures are read once the game has loaded. - [2e6bdf3](https://github.com/Skyblock-Companion/SBC/commit/2e6bdf3)
+ Fewer profile lookups: a player you looked up is remembered for 10 minutes, and lookups the mod makes in the background are marked as such. - [5548ce6](https://github.com/Skyblock-Companion/SBC/commit/5548ce6)
+ The rest of the marks on mobs stay behind walls too, like the Trevor animal, slayer and Crimson Isle bosses, dungeon mobs and Garden visitors. - [b345014](https://github.com/Skyblock-Companion/SBC/commit/b345014), [e9f5330](https://github.com/Skyblock-Companion/SBC/commit/e9f5330)

### Fixes

#### Mining

+ Fixed the Pickonimbus 2000 counting as 2000 pickaxes in the Nucleus profit. (#4) - [5b6773c](https://github.com/Skyblock-Companion/SBC/commit/5b6773c)

#### Tracking

+ Fixed compacted items counting twice when the [Sacks] line came after the pickup: the items a compactor used come off every tracker. The farming card keeps counting what your sacks took in for 35 seconds after you stop, so Cactus and Enchanted Cactus Green no longer both count. - [73a05c1](https://github.com/Skyblock-Companion/SBC/commit/73a05c1)

#### Minions

+ Fixed a minion's menu updating another minion of the same type and tier, often the next one in a row: it updates the one you clicked, and only on your island. - [e0634e8](https://github.com/Skyblock-Companion/SBC/commit/e0634e8)
    + A minion you never opened says so on the minions page instead of "no fuel / upgrades".

#### Menus

+ Fixed the Accessory Bag pages, Magical Power and accessories not being read under the bag's new title. - [50bf386](https://github.com/Skyblock-Companion/SBC/commit/50bf386)

#### Items

+ Fixed Hunting shards in your inventory having no Bazaar price. - [143237e](https://github.com/Skyblock-Companion/SBC/commit/143237e)
+ Fixed the enchant abbreviation of Looting after Luck, Chance and Divine Gift became one enchant. - [927f97b](https://github.com/Skyblock-Companion/SBC/commit/927f97b)

#### HUD

+ Fixed Hide in F3 hiding every card while any debug option was on, like hitboxes. It checks the F3 screen itself now. - [c3403f1](https://github.com/Skyblock-Companion/SBC/commit/c3403f1)

#### General

+ Fixed your profile's museum data never loading. - [5548ce6](https://github.com/Skyblock-Companion/SBC/commit/5548ce6)

## [Beta 0.2](https://github.com/Skyblock-Companion/SBC/releases/tag/beta-0.2)

### New Features

#### Items

+ Added places to the Item List: NPCs, bosses, mobs, places and warps, in a new World tab and in the search of All. - [473f158](https://github.com/Skyblock-Companion/SBC/commit/473f158)
    + Each one opens its own page, like an item: where it is and how far, the wiki's first lines about it, Navigate, its warp and the wiki.
    + Right-click in the list guides you straight there with the path line.
+ Added every Hunting shard to the Item List, with prices, search and their own item page. - [473f158](https://github.com/Skyblock-Companion/SBC/commit/473f158)
+ Added what an item really sold for to item tooltips: the median price of the last 3 days and how many sell a day, under the lowest BIN. - [0265b9d](https://github.com/Skyblock-Companion/SBC/commit/0265b9d)
    + Items with fewer than 3 sales show nothing, and the lines wait until there is a full day of sales.

#### Garden

+ Added Analyzed mutations: a greenhouse mutation's tooltip says whether you have analyzed it. - [e6a6b3e](https://github.com/Skyblock-Companion/SBC/commit/e6a6b3e), [a931149](https://github.com/Skyblock-Companion/SBC/commit/a931149), [0a3cc2f](https://github.com/Skyblock-Companion/SBC/commit/0a3cc2f)

#### Menus

+ Added the Sack Helper beside the Sack of Sacks. - [43a8da3](https://github.com/Skyblock-Companion/SBC/commit/43a8da3)
    + Every kind of sack is one family of sizes.
    + Missing lists what is left, cheapest first. Owned shows what you have and what it costs to finish.
    + Your sacks come from your profile and from every sack you open in the menu.

#### General

+ Added a What's new page after an update: everything since the version you played before, newest first. - [fa86fd3](https://github.com/Skyblock-Companion/SBC/commit/fa86fd3)
    + It shows the whole changelog of every version you skipped. - [cfd7f6c](https://github.com/Skyblock-Companion/SBC/commit/cfd7f6c)
    + New helpers stay off until you switch them on there. Nothing is turned on for you.
    + `/sbc whatsnew` opens it again.
+ Added a fast and a detailed setup. The fast one asks a few questions; the detailed one then shows every helper of what you play. - [db863c2](https://github.com/Skyblock-Companion/SBC/commit/db863c2)
    + Nothing is answered for you: every question starts open.
    + Each helper's options and an example of its card are on the detailed pages. - [fa86fd3](https://github.com/Skyblock-Companion/SBC/commit/fa86fd3)
+ Added support for Minecraft 26.3. - [6aabe43](https://github.com/Skyblock-Companion/SBC/commit/6aabe43), [8b18d46](https://github.com/Skyblock-Companion/SBC/commit/8b18d46)
+ Added CurseForge to the update screen and Mod Menu, next to Modrinth and GitHub. - [5147423](https://github.com/Skyblock-Companion/SBC/commit/5147423)

### Improvements

#### Dungeons

+ The dungeon map is now Hypixel's own map from your last hotbar slot, pixel for pixel, in the card's frame. Your teammates show as Hypixel draws them. - [16fb99f](https://github.com/Skyblock-Companion/SBC/commit/16fb99f)
    + You are an arrow at where you really stand, turning with your view, so it moves smoothly instead of waiting for the next map update.
    + Every player Hypixel draws on the map shows on the card. - [db71045](https://github.com/Skyblock-Companion/SBC/commit/db71045)
+ The pet card follows summons, Autopet and despawns from chat, so it also knows your pet in dungeons, where the tab list has none. - [ed1f057](https://github.com/Skyblock-Companion/SBC/commit/ed1f057)
+ The Three Weirdos solver finds the right chest by the speaker's name, without waiting for the room to be matched. - [7cd5a54](https://github.com/Skyblock-Companion/SBC/commit/7cd5a54)
+ Secret routes say what to do at each spot: Pull lever, Mine (Dungeon Breaker), Superboom, Etherwarp or Pearl. - [b4869c9](https://github.com/Skyblock-Companion/SBC/commit/b4869c9), [fdf10a0](https://github.com/Skyblock-Companion/SBC/commit/fdf10a0), [cda7c28](https://github.com/Skyblock-Companion/SBC/commit/cda7c28)
    + A lever comes before its locked chest, an etherwarp is drawn as a jump, and a step moves on only when its secret is taken.
    + A chest that opens with a lever: the route goes to that lever first, from the room's data, and a locked chest keeps the step until it is pulled.
    + The normal route is the default.

#### HUD

+ The player card takes your SkyBlock level from the tab list first, so a level up shows right away. - [7933f67](https://github.com/Skyblock-Companion/SBC/commit/7933f67)
+ The player card keeps the top left corner at its own size. The other cards fit around it instead of moving it. - [dee8c3a](https://github.com/Skyblock-Companion/SBC/commit/dee8c3a)
+ Networth keeps up on the player card and the profile page: your profile loads again every 5 minutes, and the card uses your purse and bank as they are now. - [cd7116c](https://github.com/Skyblock-Companion/SBC/commit/cd7116c)
+ Your profile page shows each skill as the game shows it when Hypixel's API is still behind. - [c8df3e4](https://github.com/Skyblock-Companion/SBC/commit/c8df3e4)
+ A maxed skill gets a gold card on the profile page. Levels past the cap are off unless you switch them on. - [bfac13a](https://github.com/Skyblock-Companion/SBC/commit/bfac13a)
+ A maxed skill is gold in Your Skills too. - [13f4d56](https://github.com/Skyblock-Companion/SBC/commit/13f4d56)
+ The vanilla XP bar and your level stay on screen. Hiding them is an option of the skill card. - [d0d3ee4](https://github.com/Skyblock-Companion/SBC/commit/d0d3ee4)

#### Menus

+ The Buy Helper starts folded, like the Item List, and opens by itself when its list gets something to buy. - [9e8bcfa](https://github.com/Skyblock-Companion/SBC/commit/9e8bcfa)
+ Party Finder, the pets screen and the browser open at the K menu's size instead of covering the whole screen. - [63a617f](https://github.com/Skyblock-Companion/SBC/commit/63a617f)
+ Switching loadout shows its equipment in the inventory at once. - [4a38056](https://github.com/Skyblock-Companion/SBC/commit/4a38056)

#### Items

+ Protected items move freely in your own inventory and storage again: shift-click and number keys work. - [5d5de76](https://github.com/Skyblock-Companion/SBC/commit/5d5de76)
    + They still can never be dropped, salvaged, traded, auctioned, sold to an NPC or swapped in a dungeon chest.
    + Locked slots stay fully locked.

#### Combat

+ Armor stacks on the Combat session card are an option, off unless you switch it on. - [1671484](https://github.com/Skyblock-Companion/SBC/commit/1671484)

#### Events

+ The Year of the Witch helper opens beside the Witch's Sack on any island. Hover an ingredient to see which mob drops it. - [219abef](https://github.com/Skyblock-Companion/SBC/commit/219abef)
+ The Witch ingredients card counts this session only: the + counts start over each time you log in. - [1e1739f](https://github.com/Skyblock-Companion/SBC/commit/1e1739f)

#### General

+ A `/sbc perf record` report starts with where it was made: the island, the area, the players in the tab list and where you stood. - [b5d2532](https://github.com/Skyblock-Companion/SBC/commit/b5d2532)
+ Fabric API is no longer packed inside the mod: install it next to it, like with most Fabric mods. The download is about 2 MB smaller, and Fabric API updates on its own. - [ec36ead](https://github.com/Skyblock-Companion/SBC/commit/ec36ead)
+ Nothing of a mob shows through walls: every glow is only on mobs and players you can see, and boxes and lines on mobs stay behind blocks. - [3ae16b6](https://github.com/Skyblock-Companion/SBC/commit/3ae16b6)
    + Places keep their marks: Voidgloom beacons, dungeon doors, the Phantomleaf, wormholes, the minion you opened.
+ The same words everywhere: the Warp menu, and the HUD editor in the setup and the key tutorial. - [6176b9d](https://github.com/Skyblock-Companion/SBC/commit/6176b9d)

### Fixes

+ Fixed item icons for items newer than the mod's data: they use the textures Hypixel itself gives each item, in the Buy Helper, the Bazaar Helper and everywhere else. - [4244b93](https://github.com/Skyblock-Companion/SBC/commit/4244b93)
+ Fixed the Kuudra tier and the KUUDRA DOWN! counter with Hypixel's new location icon. The Rift time line too. - [4f3f00b](https://github.com/Skyblock-Companion/SBC/commit/4f3f00b)
+ Fixed right-clicking the Search button in the Bazaar and the Auction House: it clears your search again, like Hypixel intends. - [5b5de9e](https://github.com/Skyblock-Companion/SBC/commit/5b5de9e)
+ Fixed `/sbc perf record` showing a number from before the recording: it says when HUD as a picture is off. - [86419f0](https://github.com/Skyblock-Companion/SBC/commit/86419f0)
+ Fixed dungeon levers, chests and skulls that could not be used while "Fix double clicks" was on and you held a fishing rod or a blaze dagger. - [fdb881f](https://github.com/Skyblock-Companion/SBC/commit/fdb881f)
+ Fixed trackers counting both the items you picked up and the enchanted item a compactor made from them, which nearly doubled the profit, also when they went through your sacks. - [2777d4c](https://github.com/Skyblock-Companion/SBC/commit/2777d4c), [ec107e2](https://github.com/Skyblock-Companion/SBC/commit/ec107e2)
+ Fixed Garden visitors falling off the list when the tab list showed only some of them, which made the Buy Helper flicker and lose items. - [46ba2fd](https://github.com/Skyblock-Companion/SBC/commit/46ba2fd)
+ Fixed the Buy Helper keeping items you already bought, and dropping a visitor after you sold your sacks. - [4740535](https://github.com/Skyblock-Companion/SBC/commit/4740535)
+ Fixed the slayer profit tracker counting coins and drops while you did something else, like mining. - [3684370](https://github.com/Skyblock-Companion/SBC/commit/3684370), [17aaa0c](https://github.com/Skyblock-Companion/SBC/commit/17aaa0c)
+ Fixed the contest line on the scoreboard showing a medal you already hold as the next one. - [ac232a7](https://github.com/Skyblock-Companion/SBC/commit/ac232a7)
+ Fixed the Museum helper listing donated items with another id, or the lower tiers of what you donated, as not donated. - [f5d7195](https://github.com/Skyblock-Companion/SBC/commit/f5d7195)
+ Fixed scrolling a long tooltip stopping before its end. - [60bac76](https://github.com/Skyblock-Companion/SBC/commit/60bac76)
+ Fixed the HUD losing its card order and sizes until the window size changed. - [230d816](https://github.com/Skyblock-Companion/SBC/commit/230d816)
+ Fixed the Minions page missing minions: ones you opened, newer types and minions with a skin are listed, per profile. - [4ac2a5e](https://github.com/Skyblock-Companion/SBC/commit/4ac2a5e)
+ Fixed the end of the player card's values in the K menu being cut off. - [cae1ffb](https://github.com/Skyblock-Companion/SBC/commit/cae1ffb)
+ Fixed tooltips with no price for items a menu shows only by name, like the Experimentation Table's rewards. - [290684d](https://github.com/Skyblock-Companion/SBC/commit/290684d)
+ Fixed the Item List showing a plain text tooltip: an item there has its own tooltip with the mod's lines, like in an inventory. - [5d56caa](https://github.com/Skyblock-Companion/SBC/commit/5d56caa)
+ Fixed event times that could show another day's events right after the calendar looked at a different day. - [e3b9388](https://github.com/Skyblock-Companion/SBC/commit/e3b9388)

### Removed Features

+ Removed the through-walls options for mobs and the route line, and the setup question about the route line. - [3ae16b6](https://github.com/Skyblock-Companion/SBC/commit/3ae16b6)

## [Beta 0.1](https://github.com/Skyblock-Companion/SBC/releases/tag/beta-0.1)

The first public beta: tooltips and prices, a warp menu, a minimap, 30+ profit trackers, Garden, Mining, Crimson, Rift, Dungeon and Slayer helpers, a profile viewer and more, in one look and one settings menu.

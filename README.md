# Chambers FOMO

A RuneLite plugin for people who reroll Chambers of Xeric layouts.

Every layout you scout and then walk away from still rolls loot, as if you had run it deathless.
If it would have given a purple, you get a glowing popup, an in-game bling, and the bad news:

> Ouuuuu sorry, this actually isn't for you..

## How a reroll is counted

- Entering a fresh raid instance starts a roll. If the core **Chambers of Xeric** plugin is on, its scouted layout is saved with the roll.
- "The raid has begun!" means you kept the layout. That raid is counted as run and does not roll phantom loot.
- Leaving the raid without starting it rolls the phantom loot.
- Logging out inside an unstarted raid is not counted.

## Challenge Mode resets

Speedrunners reset Challenge Modes all the time: a bad Tekton, a slow split, someone leaves the chat. Those runs roll phantom loot too.

- If you leave a raid after "The raid has begun!" and before "Congratulations - your raid is complete!", it counts as a reset and rolls what finishing it deathless would have given you.
- The **Resets** setting picks which raids count: Challenge Mode only (default), every raid, or off. The game's own Challenge Mode flag decides whether a raid was a CM.
- The popup and chat say how far into the run you reset, for example "CM reset at 2:14".
- A reset gives 1.4 times the Regret XP of a reroll, since you sat through part of a run first.
- The panel counts resets separately from rerolls.

### Boss taunts

After a Challenge Mode reset, a tiny version of the boss whose room you were in turns up next to the chest. It laughs, then says something like "I won't tell anyone that just happened."

- Tektiny for Tekton, Vespina for Vespula, Vanguard for the Vanguards, Vasa Minirio for Vasa and Puppadile for the Muttadiles. Olmlet covers every other room.
- If you died before resetting, Tektiny comes enraged, Vespina comes flying, and they have meaner lines.
- The room is the nearest boss you were close to, and it also shows in the popup footer and the panel ("CM reset at 2:14 in Tekton").
- Only real Challenge Modes get taunts. Turn them off with "Boss taunts" in the Resets settings.

## The odds

The plugin uses the published rates from the OSRS wiki's Ancient chest page, including the 12 August 2026 reweight:

- 1% unique chance per 8,676 team points, capped at 570,000 points (65.7%) per roll. Points past the cap roll again, up to six uniques.
- A unique goes to you in proportion to your share of the points.
- The normal-mode unique table, out of 60: Dexterous prayer scroll 14, Arcane prayer scroll 14, Twisted buckler 4, Dragon hunter crossbow 4, Ancestral hat 4, Ancestral robe top 4, Ancestral robe bottom 4, Dinh's bulwark 3, Dragon claws 3, Elder maul 2, Kodai insignia 2, Twisted bow 2.
- The Challenge Mode table is out of 56, with prayer scrolls at 12 each.
- Olmlet: 1/53 for each unique you receive.
- Without a unique, you get two different items from the 33-item common table (runes, arrows, herbs, ores, gems, planks and more). The quantity scales with your points up to 131,071. You also have a 1/12 chance of an elite clue.
- Challenge Mode: a Twisted ancestral colour kit at 1/75 and Metamorphic dust at 1/400, as if every run beat the target time.

**Challenge Mode odds** are on by default, so rerolls use the CM table and CM points. Turn them off if you reroll normal raids. Raids the game reports as Challenge Mode always use CM odds.

Challenge Mode and normal raids have their own points settings. The defaults are solo: 60,000 points for a CM (about 1 purple in 14) and 30,000 for a normal raid (about 1 in 29). For a team, set your own points and the team's total.

**Points variation** (off by default) makes each roll land anywhere up to that many points above or below your setting, like real runs. For example, 30,000 with a variation of 2,000 gives 28,000 to 32,000. The team total moves by the same share. Purple chance rises in a straight line with points, so the average odds don't change; each roll just gets its own number, shown in the popup footer and the panel.

"GP left behind" counts purples and common loot at current GE prices. Untradeables (pet, dark relic, torn prayer scroll, clue) count as 0.

## The Regret skill

Every reroll trains **Regret**, a fake skill that uses the real XP table (99 at 13,034,431 XP, up to 200M). Its rates work like Agility courses: slow at the start, faster as you level.

| Level | Max XP/hr |
|---|---|
| 1 | 6k |
| 20 | 13k |
| 40 | 24k |
| 60 | 38k |
| 80 | 49k |
| 90+ | 55k |

- At the top, a reroll gives 250 XP plus 1 XP per 2,500 gp the layout would have given you. The common-loot bonus caps at 160, so a normal reroll is at most 410 XP.
- A purple's bonus caps at 1,000, and an Olmlet adds 1,000 more. These are rare spikes, like a lucky lap.
- Below level 90, all of that is scaled down to that level's rate.
- Rerolling faster than once every 27 seconds gives proportionally less XP, so spamming can't beat the rate for your level.
- At max rates: level 50 in about 4.5 hours, 70 in about 21, 92 in about 133, and 99 in about 252.
- Fake XP drops float up by the XP orb, and level-ups get a game-style chat message.
- The panel shows your level, progress to the next level, and this session's XP/hr and rolls/hr (rerolls and resets).

## The popup

The popup is drawn as the Chambers of Xeric reward chest window, using the game's own interface sprites and real item icons.

- **Purple:** the chest shows the item big on a glowing slot. Around the window are a purple and gold glow, spinning light rays, sparkles, a light chasing round the border, a wavy header, and the joke typed out underneath, with the bling sound.
- **Click to close** (on by default): any click on the game closes the popup at once. The click still goes through to the game.
- **Common loot:** the chest shows the two items with their quantities for 2 seconds (configurable), quietly. The next roll replaces it, a purple cuts it short, and it never blocks clicks. Turn off "Common loot chest" to hide it.

## Rare item popups

The **Rare item popups** settings section has a "Celebrate" toggle for each rare drop: Twisted bow, Kodai insignia, Elder maul, Dragon claws, Ancestral pieces, Dinh's bulwark, Dragon hunter crossbow, Twisted buckler, each prayer scroll, Olmlet, and the Challenge Mode dust and kit.

A turned-off item still drops at its real rate and still counts in your stats and GP left behind, so the odds stay honest. It just gets no fanfare: it shows in the quiet chest like common loot, with no glow, sound or chat message.

## Panel

The sidebar panel shows:

- your Regret level, XP and XP/hr
- how many layouts you have rerolled, and how much GP you left behind
- a phantom collection log
- a phantom common loot pile, most valuable first
- your last 5 rerolls, with their layouts and loot

## Development

```
./gradlew test
./gradlew run
```

`./gradlew run` starts a developer RuneLite client with the plugin loaded.

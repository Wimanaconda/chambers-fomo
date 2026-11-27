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

## The odds

The plugin uses the published rates:

- 1% unique chance per 8,675 team points, capped at 570,000 points (65.7%) per roll. Points past the cap roll again, up to six uniques.
- A unique goes to you in proportion to your share of the points.
- The unique table, out of 69: Dexterous prayer scroll 20, Arcane prayer scroll 20, Twisted buckler 4, Dragon hunter crossbow 4, Dinh's bulwark 3, Ancestral hat 3, Ancestral robe top 3, Ancestral robe bottom 3, Dragon claws 3, Elder maul 2, Kodai insignia 2, Twisted bow 2.
- Olmlet: 1/53 for each unique you receive.
- Challenge Mode (optional): a Twisted ancestral colour kit at 1/75 and Metamorphic dust at 1/400, as if every run were timed.

Set your usual points (and team points, for team raids) in the plugin settings. The default is 30,000 points solo, which is about 1 purple in 29 raids.

## Panel

The sidebar panel shows:

- how many layouts you have rerolled, and how much GP you left behind
- a phantom collection log
- your recent rerolls, with their layouts
- test buttons that show each kind of popup, plus a real-odds reroll and a sound test

## Development

```
./gradlew test
./gradlew run
```

`./gradlew run` starts a developer RuneLite client with the plugin loaded.

# CS-3560 Final Project: Wilderness Survival System (WSS)

A player tries to cross a map from the west edge to the east edge, paying terrain costs,
collecting bonuses and trading with traders. Needs Java 8 or newer.

## Compile

```
javac -d out src/*.java
```

## Run

```
java -cp out WSS                  text mode (default)
java -cp out WSS --seed 426       repeatable run with a fixed seed
java -cp out WSS --gui            Swing window with Step and Play/Pause buttons
java -cp out WSS --all            bonus: every Vision/Brain combination on the same map
```

At startup WSS asks for the map width, height and difficulty, then the Vision and Brain
(press Enter for a random choice). Flags can be combined, e.g. `--seed 426 --gui`.
In text mode each turn prints the map (`P` = player) and what the Brain decided.

Map symbols: `.` plains, `f` forest, `d` desert, `s` swamp, `M` mountain,
`W` water, `F` food, `G` gold, `T` trader.

## Terrain costs (strength / water / food to enter)

| Terrain  | Move | Water | Food |
|----------|------|-------|------|
| Plains   | 1    | 1     | 1    |
| Forest   | 2    | 1     | 1    |
| Desert   | 2    | 3     | 1    |
| Swamp    | 3    | 1     | 2    |
| Mountain | 4    | 2     | 2    |

Staying put regains 2 strength and uses half the square's water and food cost.

## Difficulty rules

- **Easy (open country):** each square is picked at random: 60% plains, 30% forest,
  10% desert. Items on 18% of squares; 35% of food and water bonuses are repeating.
- **Medium (patches):** the map starts as a 50/50 mix of plains and forest. Then
  (width x height / 12) patches of desert, swamp or mountain are dropped on it, each a
  plus shape of 5 squares. Items on 14% of squares, 25% repeating.
- **Hard (ridges):** rough random terrain (plains, forest, swamp, desert), plus a desert band
  through the middle third of the map (30% extra desert). Every 6th column is a mountain
  ridge with two random plains passes. Items on 14% of squares, 20% repeating.

Items are 35% water, 35% food, 15% gold and 15% traders (half FairTrader, half MoodyTrader).

# Amethyst icon pack

242 pixel-art icons (12x12 pixels), drawn for a Minecraft-style touch-controls theme.
Categories: Tools, Machines & energy, Items, Movement & actions, Mods/maps/NEI, Interface, System & editing,
Audio/view/time, Modded & world, Letters & numbers, Mouse & keys, Zombie & survival, Magic, Tech & space,
Farming & animals, Adventure.

## Files
* `icons.json`  - every icon as data: `id`, `label`, `category`, and `art` (12 strings of 12 characters).
  `.` = transparent; any other letter is a colour in the `palette` object at the top of the file.
* `raw/<category>/<id>.png` - the icon alone on a transparent background, 96x96 (each pixel = 8x8 px).
* `on_stone_button/<category>/<id>.png` - the icon on a Minecraft-style stone button, 96x96.
* `sheet_all_icons.png` - contact sheet of everything.

## Using the data
```python
import json
d = json.load(open("icons.json"))
pal = d["palette"]
icon = next(i for i in d["icons"] if i["id"] == "pick")
for row in icon["art"]:
    print("".join("#" if c != "." else " " for c in row))
# colour of a cell: pal[c]  ->  "#RRGGBB"
```
Scale with nearest-neighbour (no smoothing) to keep the pixels crisp.

## Notes
* The art was made for a project built on Amethyst-Android (LGPL-3.0). If you ship it with code derived from that project, keep that licence in mind.
* No keys or private data are in this pack.

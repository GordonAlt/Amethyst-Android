# AmythestPro test build

Side-by-side test build of Amethyst (package org.angelauramc.amethyst.pro, label AmythestPro).

- Update 5: control buttons keep their saved positions, per button icon picker with 151 icons, looping video background.
- Polish pass 2: slower staggered entrances, fading dropdowns, themed editor rows with icon preview, cards and ripples on settings rows.
- Build 41: a chosen button icon now replaces the whole button (no label, no card), scaled to fill the button.
- Build 46: the looping background video now draws above the hero picture, so your video is visible again.
- Build 48: a chosen icon keeps its own shape and is centered; resizing an icon button in the editor keeps its shape.
- Build 50: the background video fills the whole hero area in portrait and landscape; landscape launcher relaid out; profile editor gets a Back button; profile selector rows tidied.
- Build 55: controls now sit where the layout file says. The editor's swipe-in animation was pulling every button back to the top edge; buttons now fade in and keep their place. The leftover home button is gone from every screen. The account chip shows the full name, with a small ripple on tap and an arrow that turns when the list opens.
- Build 59: new ADD MODS button next to CHECK FOR UPDATES. It opens a search screen that finds mods on Modrinth for your profile's Minecraft version and loader, and downloads the mod file into your mods folder.
- Build 62: Add mods now works with CurseForge too, with your key built in. New filters choose the platform (Modrinth or CurseForge), the loader (All, Fabric, Forge, NeoForge, Quilt) and the Minecraft version, and the list updates as you change them.

- Build 70: the dependency window is in. When a mod needs other mods, a window lists them first, each with its own Download button, then the main mod's Download unlocks.
- Build 76: new search bar at the top of the installed mod list, the loader and version filters in Add mods are now bars that match the Modrinth and CurseForge buttons, and the sustained performance switch in the video settings now toggles.
- Build 79: the button icon picker now has 242 more pixel-art icons, sorted by category and searchable by name, for 393 icons in total.
- Build 81: the 242 new icons now show the full stone button image, not just the drawing on top.
- Latest: performance pass. Controls reuse their button images instead of making new ones every frame, mod icons are cached and scaled down, the forced memory cleanup on launch is gone, and the touch debug prints are removed. Nothing changes in how the app works.

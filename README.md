> [!IMPORTANT]
> **This is an unofficial Minecraft 26.3 (Fabric / Create Fly) port, made with AI.**
> The porting work was done by **Claude**, an AI model by
> Anthropic, directed by the owner of this repository. Treat the code as AI-written: it has not
> had a line-by-line human review.
>
> It is not made or endorsed by the original author. Please report problems with this port here, not to them.
>
> - **Started from:** [iglee42/CreateCasing](https://github.com/iglee42/CreateCasing) 1.10.1 (NeoForge 1.21.1)
> - **Changes:** ported to Fabric 26.3 and Create Fly; see the list below for what is not ported
> - **Testing:** test server and client; the owner has tried it in game, not exhaustively
> - **Art:** the original mod's. About 390 of its textures that came from Create's art are built when the game starts from Create
> Fly's own textures plus a colour map and a few of our own pixels, so those files from Create are not in the jar. About 30 still
> contain Create art from before its 21 September 2025 license change: the belt casings and the big fluid tank sheets, whose
> originals Create Fly no longer has.
> - **License:** MIT, as before (see `LICENSE`)
> - **Modified:** December 2026

# Create Encased, unofficial 26.3 Fabric port

Ported from [iglee42's Create Encased](https://github.com/iglee42/CreateCasing) 1.10.1 (NeoForge 1.21.1, MIT) to
Minecraft 26.3 Fabric and Create Fly. **The porting was done by Claude (AI).** Not the author's release.

Ported:
- Zinc and creative casings; shafts and cogwheels in new materials; encased versions of them; the creative cogwheel.
- In each casing: gearboxes, clutches, gearshifts, chain drives, adjustable chain gearshifts, encased fluid pipes.
- In each casing: depots, presses, mixers, fans, deployers, saws, drills, harvesters, ploughs, rollers and portable
  storage interfaces.
- In each casing: chain conveyors (andesite is Create's own), configurable gearboxes (right-click a face with a shaft
  to add one, wrench it to take it out) and automatic clutches with their settings screen and comparator output.
- Andesite, brass and zinc fluid blocks: pipes (also glass and in every casing), pumps, smart pipes, valves and valve
  handles, tanks and boilers, hose pulleys, item drains, portable fluid interfaces, steam engines, whistles and spouts.
- Belt casings: copper, railway, shadow steel, refined radiance, creative, industrial iron, weathered iron and zinc
  casing go on belts like Create's andesite and brass casing.
- The recaser: right-click a block to move it to another casing or material, paid with that material's sheet. The first sheet
  that changes the block is used, off hand before inventory; without one it says so. Sneak on a tank to change the whole tank, at one sheet per block; with too few it
  changes nothing (the original stops part way).
- Ponder scenes for all of the above that have them in the original.

Not ported or different from the original:
- The recaser has no pop-up menu for picking the material, does not spin its gears, and does not swap the material of
  shafts and cogwheels that are not in a casing. It does not move a deployer's casing separately from its head.
- The configurable gearbox's config options are not there (their defaults apply), and the automatic clutch is not a
  Display Link source.
- Belt casing textures are reassembled from the original ones to fit Create Fly's belt models, so they are not pixel
  for pixel the originals. The Schematicannon builds such a belt andesite cased.
- The original hides the shadow steel and refined radiance sets from the creative tab and JEI when those ingots do not
  exist. They are shown here.
- No other-mod support (KubeJS, Slice and Dice, REI). Vertical chain conveyor add-ons only know Create's own conveyor.

Notes:
- Some textures are built at load time (`RecolourSpriteSource`, `assets/createcasing/recolour/blocks.json`). If you re-run
  `tools/make_resources.py`, it puts the original PNGs back; run the log's `recolour_textures.py` again afterwards.
- Recipes that need shadow steel or refined radiance ingots are left out: Create Fly has no such items.
- Create's own models and textures are not copied into the jar. `tools/rebake.py` re-cuts the original mod's textures
  to fit Create Fly's models. `tools/make_resources.py` builds `src/main/resources` from `reference/`.

---


![CreateHosting](https://api.iglee.fr/image/encased)
<h1 align="center"> Create Encased <br>
<a  href="https://www.curseforge.com/minecraft/mc-mods/create-encased/files"><img src="https://cf.way2muchnoise.eu/versions/829380.svg" alt="Supported Versions"></a>
<a  href="https://www.curseforge.com/minecraft/mc-mods/create-encased"><img src="http://cf.way2muchnoise.eu/829380.svg" alt="CF"></a>
<a  href="https://modrinth.com/mod/create-encased"><img src="https://img.shields.io/modrinth/dt/create-encased?logo=modrinth&label=&suffix=%20&style=flat&color=242629&labelColor=5ca424&logoColor=1c1c1c" alt="Modrinth"></a> 
<a  href="https://discord.gg/nFBAXfb"><img src="https://img.shields.io/discord/475580779565416451?color=5865f2&label=Discord&style=flat" alt="Discord"></a>
</h1>

<p align="center">Create Encased is an addon to the mod <a href="https://github.com/Creators-of-Create/Create/">Create</a></p>
<p align="center">The addon allow to useall of the casing in shaft; cogwheels and pipes</p>
<p align="center">Original idea from <a href="https://www.youtube.com/MrMLDEG">MLDEG</a></p>

<h3>For developer:</h3>

```groovy
repositories {
    maven {
        // Iglee's repo
        url = "http://maven.iglee.fr/"
        content {
            includeGroup "fr.iglee42"
        }
    }
}
```

```groovy
implementation fg.deobf("fr.iglee42:CreateCasing:${mc_version}-${create_encased_version}
```
<h1 align="center">
<a href="http://maven.iglee.fr/#/releases/fr/iglee42/CreateCasing">
        <img src="https://flat.badgen.net/maven/v/metadata-url/https/maven.iglee.fr/releases/fr/iglee42/CreateCasing/maven-metadata.xml?color=cf9555&label=CreateEncased" alt="Create Encased Latest Version">
    </a>
</h1>

<h6 align="center">Readme by <a href="https://github.com/niouf07">Niouf</a></h6>
<h6 align="center">Banner by <a href="https://www.youtube.com/@daxznort">Daxz Nort</a></h6>

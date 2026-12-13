# Create Encased, unofficial 26.3 Fabric port

Ported from [iglee42's Create Encased](https://github.com/iglee42/CreateCasing) 1.10.1 (NeoForge 1.21.1, MIT) to
Minecraft 26.3 Fabric and Create Fly. **The porting was done by Claude (AI).** Not the author's release.

Ported:
- Zinc and creative casings; shafts and cogwheels in new materials; encased versions of them; the creative cogwheel.
- In each casing: gearboxes, clutches, gearshifts, chain drives, adjustable chain gearshifts, encased fluid pipes.
- In each casing: depots, presses, mixers, fans, deployers, saws, drills, harvesters, ploughs, rollers and portable
  storage interfaces.

Not ported: the andesite, brass and zinc fluid blocks (pipes, pumps, tanks, spouts and so on), belt casings, chain
conveyors, configurable gearboxes, the automatic clutch, the recaser, Ponder scenes, JEI extras and other-mod support
(KubeJS, Slice and Dice, REI).

Notes:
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

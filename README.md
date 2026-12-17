# Yuushya Modelling (Fabric port)

> **Unofficial Fabric port** of [Yuushya Modelling](https://github.com/XiLaiTL/Yuushya-Modelling)
> 2.4.2 for **Minecraft 26.3**. This is not an official release by the original
> authors. If an official Fabric build appears, use that one instead.

Yuushya Modelling adds tools to move, rotate and resize blocks and items in
the world, like doing 3D modelling inside Minecraft: build a shape out of
transformed blocks, items and text, then keep editing it in place.

## Requirements

- Minecraft **26.3**
- Fabric Loader **0.20.1** or newer
- Fabric API
- Java **25**

## Status: beta

This port was made and tested in a large modpack, but it is still a beta.
Known limitations of the current build:

- The optimized cached renderer for the Item Block is **on by default**.
  If it ever misbehaves on your setup, disable it with the JVM argument
  `-Dyuushya.cachedRender=false`; everything then renders through the
  regular path.
- With a shaderpack in use (Iris), the cached renderer turns itself off and
  the regular path takes over. Nothing disappears or renders twice.
- Some English strings were missing in the original and were translated for
  this port; other languages keep the original text.

Please back up your world before using beta builds, as with any mod.

## Credits and license

Original mod by **Coco, Xiao2 / XiLaiTL, SQwatermark, XieZai, Hikari,
LD_Anvil, Little Panda and Crystal1921**.
Original project: https://github.com/XiLaiTL/Yuushya-Modelling

This port is distributed under the **MIT License**, the same license as the
original. The full license text, with the original copyright notice, is in
[`LICENSE`](LICENSE) and inside the mod jar.

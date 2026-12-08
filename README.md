# Better Cubic Chunks - Sable Compatibility

Target setup (from the supplied log):
- Minecraft 1.21.1
- NeoForge 21.1.265
- Better Cubic Chunks 0.1.9
- Sable 2.0.6
- Create Aeronautics 1.3.2

## Current implementation status

This is an **experimental first-pass bridge**, not a verified fix yet.

It listens for server-side `ItemEntity` creation. If both Better Cubic Chunks and Sable are loaded, it asks Sable Companion to project the item's plot-space position into world-space. This is intended to address drops created at Sable's internal sub-level coordinates instead of at the visible physical structure.

The bridge uses reflection because the exact Sable Companion API package/version in the supplied instance has not yet been confirmed. If the API class is not found, the mod logs one explicit error and leaves item entities untouched. It does not fabricate drops or force loot tables, avoiding item duplication.

## Build with GitHub Actions

1. Create an empty GitHub repository.
2. Upload/push the contents of this folder.
3. Open **Actions** and run or wait for `Build mod`.
4. Download the `bcc-sable-compat` artifact from the completed workflow.
5. Put the jar in `mods` on both client and server.

## Local build

Requires Java 21 and Gradle 8.10.2+.

```bash
gradle build
```

Output: `build/libs/bettercubicchunks-sable-compat-0.1.0.jar`

## Important testing notes

- Test in a copied world first.
- Test by breaking a block on a moving Sable physical contraption, then check whether the item appears at the visible break position.
- If the log reports that the Sable Companion API class was not found, provide the exact `sable-companion` jar from the instance; the bridge needs its actual package/API signature.
- This first pass only addresses item entities that are already spawned. If Sable suppresses loot generation before an item entity is created, a second patch must target Sable's block-destruction path instead.

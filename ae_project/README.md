# Achievement Economy 1.0 — Fabric 1.21.11

This is a feature-complete first-pass source implementation, not a verified release binary. It includes a custom coin item, advancement-completion mixin rewards, a coin HUD, `/coins`, a custom flat marketplace dimension, six named villager merchants with vanilla trades, `/market`, and `/market return` using a return-token item that stores dimension/coordinates/rotation.

## Requirements
- Minecraft Java 1.21.11
- Fabric Loader 0.18.1+
- Fabric API 0.141.7+1.21.11
- Java 21
- Gradle 8.14+ recommended

## Build
Run `gradle build` from this folder. The jar should appear in `build/libs/`. This environment did not have Gradle installed or network access, so the project could not be compiled or launch-tested here. Treat the first local build as a compatibility test and send any Gradle or crash-log errors for correction.

## How to use in game
1. Create a new world with Fabric 1.21.11 and this mod installed.
2. Complete advancements to earn coin items. Rewards are one-time, when an advancement becomes complete.
3. `/coins` checks the coins in your inventory. The HUD shows the same inventory balance.
4. `/market` takes you to the marketplace. Trade with the named villagers using normal Minecraft merchant screens.
5. `/market return` uses the Market Return Token to restore your previous dimension, coordinates and rotation. Keep the token in your inventory or offhand while shopping.

## Current limitations to test
- The first build has not been compiled against the 1.21.11 mappings in this environment. If a method signature changed, the compiler will identify it.
- The merchant catalogues are curated starter lists of vanilla items, not yet every registered vanilla item.
- The return token is an inventory item: keep it safe while visiting the marketplace.
- Marketplace stalls are generated on entry and the custom dimension uses a flat plains preset.
- Coin rewards use a tier heuristic based on advancement IDs; individual reward values can be tuned.

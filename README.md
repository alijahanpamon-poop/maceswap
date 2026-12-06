# Mace Swap (Fabric, Minecraft 26.3)

Client-side mod. Hit another player while a mace is in your hotbar and it swaps
to the mace for that hit, then back to your previous slot. Press M to toggle.

## Build
Requires JDK 25.

    ./gradlew build        (Windows: gradlew.bat build)

The mod jar is `build/libs/maceswap-1.0.0.jar`. Put it in `.minecraft/mods`
together with Fabric Loader and Fabric API for 26.3.

## Settings
Edit the two constants at the top of
`src/client/java/com/maceswap/client/MaceSwapClient.java` and rebuild:
- ONLY_WHEN_FALLING (default true): swap only when a smash attack is possible
- SWAP_BACK (default true): return to the previous slot after the hit

Note: many servers ban combat automation. Check the rules first.

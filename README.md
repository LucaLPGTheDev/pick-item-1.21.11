# Pick Item

A client-side Fabric mod for Minecraft 26.3.

Press **R** (configurable in Controls as **Debug Console**) within 30 seconds after a hotbar slot becomes empty to refill that selected slot from a matching stack in your main inventory.

## Behavior

- Tracks each of the nine hotbar slots independently.
- Remembers when a previously occupied hotbar slot becomes empty.
- Refills the selected empty slot only when it was emptied within the previous 30 seconds.
- Searches the 27 main inventory slots for an item with matching components.
- Does not refill TNT minecarts.
- Uses normal inventory click synchronization so the server validates transfers.

Change the key in **Options → Controls → Key Binds → Pick Item**.

## Build

Requires Java 25 and Gradle 9.6.0 or newer.

```sh
gradle build
```

The mod JAR is written to `build/libs/`.

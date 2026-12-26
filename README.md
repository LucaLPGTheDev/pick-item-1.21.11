# Pick Item

A client-side Fabric mod for Minecraft 1.21.11.

Press the configurable **Refill matching hotbar stacks** key (middle mouse button by default) to pull matching items from your main inventory into existing hotbar stacks.

## Behavior

- Works with stackable items in all nine hotbar slots.
- Searches the 27 main inventory slots.
- Adds items only to an existing matching hotbar stack.
- Never fills an empty hotbar slot or swaps unrelated items.
- Matches item components as well as item type.
- Runs without opening the inventory.
- Uses normal inventory click synchronization so the server validates transfers.

Change the key in **Options → Controls → Key Binds → Pick Item**.

## Build

Requires Java 21.

```sh
gradle build
```

The mod JAR is written to `build/libs/`.

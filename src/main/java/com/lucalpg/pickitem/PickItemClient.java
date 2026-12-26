package com.lucalpg.pickitem;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public final class PickItemClient implements ClientModInitializer {
    private static final long RECENT_ITEM_WINDOW_MS = 30_000L;
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("pick_item", "main")
    );
    private static final KeyMapping REFILL_KEY = KeyBindingHelper.registerKeyBinding(
            new KeyMapping(
                    "key.pick_item.debug_console",
                    InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_R,
                    CATEGORY
            )
    );

    private static final ItemStack[] LAST_ITEMS = new ItemStack[9];
    private static final long[] LAST_EMPTY_AT = new long[9];
    private static final boolean[] WAS_EMPTY = new boolean[9];

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            trackHotbar(client);
            while (REFILL_KEY.consumeClick()) {
                refillRecentlyEmptiedSelectedSlot(client);
            }
        });
    }

    private static void trackHotbar(Minecraft client) {
        if (client.player == null) return;
        Inventory inventory = client.player.getInventory();
        long now = System.currentTimeMillis();

        for (int slot = 0; slot < 9; slot++) {
            ItemStack current = inventory.getItem(slot);
            if (!current.isEmpty()) {
                LAST_ITEMS[slot] = current.copy();
                WAS_EMPTY[slot] = false;
            } else if (!WAS_EMPTY[slot] && LAST_ITEMS[slot] != null
                    && !LAST_ITEMS[slot].isEmpty()) {
                LAST_EMPTY_AT[slot] = now;
                WAS_EMPTY[slot] = true;
            }
        }
    }

    private static void refillRecentlyEmptiedSelectedSlot(Minecraft client) {
        if (client.player == null || client.gameMode == null || client.screen != null) return;

        var player = client.player;
        var menu = player.inventoryMenu;
        if (player.containerMenu != menu || !menu.getCarried().isEmpty()) return;

        int hotbarSlot = player.getInventory().getSelectedSlot();
        long now = System.currentTimeMillis();
        ItemStack previous = LAST_ITEMS[hotbarSlot];

        if (previous == null || previous.isEmpty()
                || now - LAST_EMPTY_AT[hotbarSlot] > RECENT_ITEM_WINDOW_MS
                || !player.getInventory().getItem(hotbarSlot).isEmpty()) {
            return;
        }

        // Exclude explosive minecarts from automated replenishment.
        if (previous.is(net.minecraft.world.item.Items.TNT_MINECART)) return;

        Inventory inventory = player.getInventory();
        for (int sourceIndex = 9; sourceIndex < 36; sourceIndex++) {
            ItemStack source = inventory.getItem(sourceIndex);
            if (source.isEmpty()
                    || !ItemStack.isSameItemSameComponents(previous, source)) {
                continue;
            }

            // Move one matching item into the now-empty selected hotbar slot.
            int sourceMenuSlot = sourceIndex;
            int targetMenuSlot = 36 + hotbarSlot;
            click(client, sourceMenuSlot);
            click(client, targetMenuSlot);
            click(client, sourceMenuSlot);
            LAST_ITEMS[hotbarSlot] = ItemStack.EMPTY;
            LAST_EMPTY_AT[hotbarSlot] = 0L;
            WAS_EMPTY[hotbarSlot] = false;
            return;
        }
    }

    private static void click(Minecraft client, int slot) {
        client.gameMode.handleInventoryMouseClick(
                client.player.inventoryMenu.containerId,
                slot,
                0,
                ClickType.PICKUP,
                client.player
        );
    }
}

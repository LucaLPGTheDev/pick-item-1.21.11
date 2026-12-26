package com.lucalpg.pickitem;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Inventory;
import org.lwjgl.glfw.GLFW;

public final class PickItemClient implements ClientModInitializer {
    private static final String CATEGORY = "key.categories.pick_item";
    private static final KeyMapping REFILL_KEY = KeyBindingHelper.registerKeyBinding(
            new KeyMapping(
                    "key.pick_item.refill",
                    GLFW.GLFW_MOUSE_BUTTON_MIDDLE,
                    CATEGORY
            )
    );

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (REFILL_KEY.consumeClick()) {
                refillHotbar(client);
            }
        });
    }

    private static void refillHotbar(Minecraft client) {
        if (client.player == null || client.gameMode == null || client.screen != null) {
            return;
        }

        var player = client.player;
        var menu = player.inventoryMenu;

        // Keep this a silent action: only operate while the normal player inventory
        // is the active menu and the cursor is empty.
        if (player.containerMenu != menu || !menu.getCarried().isEmpty()) {
            return;
        }

        Inventory inventory = player.getInventory();

        // For each non-empty, non-full hotbar stack, find matching stacks in the
        // 27 main-inventory slots and merge them into it. No empty-slot filling
        // and no swapping are performed.
        for (int hotbarIndex = 0; hotbarIndex < 9; hotbarIndex++) {
            ItemStack hotbarStack = inventory.getItem(hotbarIndex);
            if (hotbarStack.isEmpty() || !hotbarStack.isStackable()
                    || hotbarStack.getCount() >= hotbarStack.getMaxStackSize()) {
                continue;
            }

            int hotbarMenuSlot = 36 + hotbarIndex;

            for (int inventoryIndex = 9; inventoryIndex < 36; inventoryIndex++) {
                hotbarStack = inventory.getItem(hotbarIndex);
                if (hotbarStack.isEmpty()
                        || hotbarStack.getCount() >= hotbarStack.getMaxStackSize()) {
                    break;
                }

                ItemStack sourceStack = inventory.getItem(inventoryIndex);
                if (sourceStack.isEmpty()
                        || !ItemStack.isSameItemSameComponents(hotbarStack, sourceStack)) {
                    continue;
                }

                // Normal inventory clicks are sent through the game's interaction
                // manager, so the server validates and synchronizes the transfer.
                click(client, inventoryIndex, ClickType.PICKUP);
                click(client, hotbarMenuSlot, ClickType.PICKUP);
                click(client, inventoryIndex, ClickType.PICKUP);
            }
        }
    }

    private static void click(Minecraft client, int slot, ClickType type) {
        client.gameMode.handleInventoryMouseClick(
                client.player.inventoryMenu.containerId,
                slot,
                0,
                type,
                client.player
        );
    }
}

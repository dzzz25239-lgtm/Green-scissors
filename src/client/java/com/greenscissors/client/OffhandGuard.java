package com.greenscissors.client;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Torch-only rule for the emerald hand: while it is enabled, torches cannot be put into the
 * off-hand, while other items (sticks, plants, blocks, etc.) remain allowed there.
 */
public final class OffhandGuard {
	private OffhandGuard() {
	}

	public static boolean isTorch(ItemStack stack) {
		if (stack.isEmpty()) {
			return false;
		}
		Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
		String path = id.getPath();
		return path.equals("torch") || path.endsWith("_torch");
	}

	public static boolean isOffhandSlot(Slot slot, Player player) {
		return slot != null
			&& slot.container == player.getInventory()
			&& slot.getContainerSlot() == Inventory.SLOT_OFFHAND;
	}

	/**
	 * @return true if this click would move a torch into the player's off-hand slot
	 */
	public static boolean wouldPutTorchInOffhand(Slot slot, int mouseButton, ClickType clickType, Player player) {
		if (clickType == ClickType.SWAP) {
			if (mouseButton == Inventory.SLOT_OFFHAND) {
				// F while hovering a slot swaps the hovered slot with the off-hand slot.
				return slot != null && !isOffhandSlot(slot, player) && isTorch(slot.getItem());
			}
			if (mouseButton >= 0 && mouseButton < 9 && isOffhandSlot(slot, player)) {
				// Number keys swap a hotbar slot with the hovered slot, including the off-hand slot.
				return isTorch(player.getInventory().getItem(mouseButton));
			}
			return false;
		}

		if (!isOffhandSlot(slot, player)) {
			return false;
		}
		// Normal clicks/drags place the cursor item into the off-hand slot (or swap it there).
		return (clickType == ClickType.PICKUP || clickType == ClickType.QUICK_CRAFT)
			&& isTorch(player.containerMenu.getCarried());
	}
}

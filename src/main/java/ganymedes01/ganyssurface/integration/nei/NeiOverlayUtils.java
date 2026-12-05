package ganymedes01.ganyssurface.integration.nei;

import java.util.ArrayList;
import java.util.List;

import codechicken.nei.FastTransferManager;
import codechicken.nei.NEIClientUtils;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/**
 * Small click helpers shared by the Gany's Surface NEI overlay handlers.
 *
 * @author Omgise
 */
final class NeiOverlayUtils {

	private NeiOverlayUtils() {
	}

	static boolean hasHeldStack() {
		return NEIClientUtils.mc().thePlayer != null && NEIClientUtils.mc().thePlayer.inventory.getItemStack() != null;
	}

	static Slot findSlot(GuiContainer gui, int x, int y) {
		if (gui == null)
			return null;
		for (Object obj : gui.inventorySlots.inventorySlots) {
			Slot slot = (Slot) obj;
			if (slot.xDisplayPosition == x && slot.yDisplayPosition == y)
				return slot;
		}
		return null;
	}

	static List<ItemStack> playerStacks(GuiContainer gui) {
		List<ItemStack> list = new ArrayList<ItemStack>();
		for (Object obj : gui.inventorySlots.inventorySlots) {
			Slot slot = (Slot) obj;
			if (slot.inventory instanceof InventoryPlayer && slot.getStack() != null)
				list.add(slot.getStack().copy());
		}
		return list;
	}

	static int count(List<ItemStack> stacks, ItemStack item) {
		int count = 0;
		for (ItemStack stack : stacks)
			if (sameItem(stack, item))
				count += stack.stackSize;
		return count;
	}

	static boolean sameItem(ItemStack first, ItemStack second) {
		return first != null && second != null && NEIClientUtils.areStacksSameTypeCraftingWithNBT(first, second);
	}

	/**
	 * Moves {@code item.stackSize} matching items from the player inventory into
	 * {@code dest}. The destination must be empty.
	 */
	static boolean moveInto(GuiContainer gui, Slot dest, ItemStack item) {
		int remaining = item.stackSize;
		for (Object obj : gui.inventorySlots.inventorySlots) {
			Slot source = (Slot) obj;
			if (!(source.inventory instanceof InventoryPlayer) || source.getStack() == null)
				continue;

			ItemStack stack = source.getStack();
			if (!sameItem(stack, item))
				continue;

			int take = Math.min(remaining, stack.stackSize);
			FastTransferManager.clickSlot(gui, source.slotNumber);
			for (int i = 0; i < take; i++)
				FastTransferManager.clickSlot(gui, dest.slotNumber, 1);
			FastTransferManager.clickSlot(gui, source.slotNumber);

			remaining -= take;
			if (remaining <= 0)
				return true;
		}
		return remaining <= 0;
	}
}

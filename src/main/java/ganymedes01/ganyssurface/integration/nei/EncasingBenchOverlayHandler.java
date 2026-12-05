package ganymedes01.ganyssurface.integration.nei;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import codechicken.nei.PositionedStack;
import codechicken.nei.api.IOverlayHandler;
import codechicken.nei.recipe.GuiOverlayButton.ItemOverlayState;
import codechicken.nei.recipe.IRecipeHandler;
import ganymedes01.ganyssurface.core.utils.InventoryUtils;
import ganymedes01.ganyssurface.inventory.ContainerEncasingBench;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/**
 * Gany's Surface
 *
 * NEI overlay for the encasing bench. The bench is not a normal crafting grid:
 * it packs nine identical items plus one plank into a storage case. There is no
 * recipe registry entry for that, so the + button fills the grid with nine
 * copies of the item whose recipe is currently shown (the item to encase) and
 * puts one plank in the plank slot.
 *
 * @author Omgise
 */
public class EncasingBenchOverlayHandler implements IOverlayHandler {

	private static final int GRID_X = 30;
	private static final int GRID_Y = 23;
	private static final int PLANKS_X = 90;
	private static final int PLANKS_Y = 15;

	@Override
	public void overlayRecipe(GuiContainer gui, IRecipeHandler handler, int recipeIndex, boolean maxTransfer) {
		transferRecipe(gui, handler, recipeIndex, maxTransfer ? 0 : 1);
	}

	@Override
	public int transferRecipe(GuiContainer gui, IRecipeHandler handler, int recipeIndex, int multiplier) {
		if (gui == null || !(gui.inventorySlots instanceof ContainerEncasingBench) || NeiOverlayUtils.hasHeldStack())
			return 0;

		PositionedStack resultStack = handler.getResultStack(recipeIndex);
		ItemStack item = resultStack != null ? resultStack.item : null;
		if (item == null || item.getItem() == null)
			return 0;
		item = item.copy();
		item.stackSize = 1;

		List<Slot> grid = new ArrayList<Slot>();
		for (int i = 0; i < 3; i++)
			for (int j = 0; j < 3; j++) {
				Slot slot = NeiOverlayUtils.findSlot(gui, GRID_X + j * 18, GRID_Y + i * 18);
				if (slot == null || slot.getHasStack())
					return 0;
				grid.add(slot);
			}

		Slot planks = NeiOverlayUtils.findSlot(gui, PLANKS_X, PLANKS_Y);
		if (planks == null || planks.getHasStack())
			return 0;

		List<ItemStack> available = NeiOverlayUtils.playerStacks(gui);
		if (NeiOverlayUtils.count(available, item) < 9)
			return 0;

		ItemStack plank = null;
		for (ItemStack stack : available)
			if (InventoryUtils.isItemOre(stack, "plankWood")) {
				plank = stack.copy();
				plank.stackSize = 1;
				break;
			}
		if (plank == null)
			return 0;

		for (Slot slot : grid)
			if (!NeiOverlayUtils.moveInto(gui, slot, item))
				return 0;
		if (!NeiOverlayUtils.moveInto(gui, planks, plank))
			return 0;

		return 1;
	}

	@Override
	public List<ItemOverlayState> presenceOverlay(GuiContainer gui, IRecipeHandler handler, int recipeIndex) {
		// The bench consumes nine copies of the result item, not the recipe
		// ingredients, so the default ingredient presence overlay is wrong here.
		return Collections.emptyList();
	}
}

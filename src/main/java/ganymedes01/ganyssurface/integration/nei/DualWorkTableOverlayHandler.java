package ganymedes01.ganyssurface.integration.nei;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import codechicken.nei.PositionedStack;
import codechicken.nei.api.IOverlayHandler;
import codechicken.nei.recipe.GuiOverlayButton.ItemOverlayState;
import codechicken.nei.recipe.IRecipeHandler;
import ganymedes01.ganyssurface.inventory.ContainerDualWorkTable;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/**
 * Gany's Surface
 *
 * NEI overlay for the dual work table. The table has two independent 3x3 grids
 * and one + button, so fill the first empty grid and move the recipe ghost to
 * the other grid for the next lookup. Filling never clears a grid: when both
 * grids are occupied the click is a no-op.
 *
 * @author Omgise
 */
public class DualWorkTableOverlayHandler implements IOverlayHandler {

	public static final int GRID_Y = 17;
	public static final int LEFT_X = 12;
	public static final int RIGHT_X = 105;
	public static final int LEFT_OFFSET = LEFT_X - 25;
	public static final int RIGHT_OFFSET = RIGHT_X - 25;
	public static final int OFFSET_Y = GRID_Y - 6;

	@Override
	public void overlayRecipe(GuiContainer gui, IRecipeHandler handler, int recipeIndex, boolean maxTransfer) {
		transferRecipe(gui, handler, recipeIndex, maxTransfer ? 0 : 1);
	}

	@Override
	public int transferRecipe(GuiContainer gui, IRecipeHandler handler, int recipeIndex, int multiplier) {
		if (gui == null || !(gui.inventorySlots instanceof ContainerDualWorkTable) || NeiOverlayUtils.hasHeldStack())
			return 0;

		int offset;
		if (isGridEmpty(gui, RIGHT_X))
			offset = RIGHT_OFFSET;
		else if (isGridEmpty(gui, LEFT_X))
			offset = LEFT_OFFSET;
		else
			return 0;

		List<PositionedStack> ingredients = handler.getIngredientStacks(recipeIndex);
		if (ingredients == null || ingredients.isEmpty())
			return 0;

		List<ItemStack> available = NeiOverlayUtils.playerStacks(gui);
		List<Slot> targets = new ArrayList<Slot>();
		List<ItemStack> items = new ArrayList<ItemStack>();

		for (PositionedStack ingredient : ingredients) {
			Slot target = NeiOverlayUtils.findSlot(gui, ingredient.relx + offset, ingredient.rely + OFFSET_Y);
			if (target == null || target.getHasStack())
				return 0;

			int amount = ingredient.item != null ? Math.max(1, ingredient.item.stackSize) : 1;
			ItemStack picked = take(available, ingredient, amount);
			if (picked == null)
				return 0;

			targets.add(target);
			items.add(picked);
		}

		for (int i = 0; i < targets.size(); i++)
			if (!NeiOverlayUtils.moveInto(gui, targets.get(i), items.get(i)))
				return 0;

		return 1;
	}

	@Override
	public List<ItemOverlayState> presenceOverlay(GuiContainer gui, IRecipeHandler handler, int recipeIndex) {
		// The handler fills whichever grid is empty, so a single-grid presence
		// overlay would point at the wrong slots.
		return Collections.emptyList();
	}

	public static boolean isGridEmpty(GuiContainer gui, int x) {
		for (int i = 0; i < 3; i++)
			for (int j = 0; j < 3; j++) {
				Slot slot = NeiOverlayUtils.findSlot(gui, x + j * 18, GRID_Y + i * 18);
				if (slot == null || slot.getHasStack())
					return false;
			}
		return true;
	}

	private static ItemStack take(List<ItemStack> available, PositionedStack ingredient, int amount) {
		for (ItemStack option : ingredient.items) {
			if (option == null || option.getItem() == null)
				continue;
			if (NeiOverlayUtils.count(available, option) < amount)
				continue;

			int remaining = amount;
			for (ItemStack stack : available) {
				if (remaining <= 0)
					break;
				if (!NeiOverlayUtils.sameItem(stack, option))
					continue;
				int used = Math.min(remaining, stack.stackSize);
				stack.stackSize -= used;
				remaining -= used;
			}

			ItemStack result = option.copy();
			result.stackSize = amount;
			return result;
		}
		return null;
	}
}

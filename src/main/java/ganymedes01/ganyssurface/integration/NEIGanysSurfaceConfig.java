package ganymedes01.ganyssurface.integration;

import codechicken.nei.api.API;
import codechicken.nei.api.IConfigureNEI;
import codechicken.nei.recipe.DefaultOverlayHandler;
import ganymedes01.ganyssurface.GanysSurface;
import ganymedes01.ganyssurface.ModBlocks;
import ganymedes01.ganyssurface.ModItems;
import ganymedes01.ganyssurface.client.gui.inventory.GuiCraftingTable;
import ganymedes01.ganyssurface.client.gui.inventory.GuiDualWorkTable;
import ganymedes01.ganyssurface.client.gui.inventory.GuiEncasingBench;
import ganymedes01.ganyssurface.client.gui.inventory.GuiPortableDualWorkTable;
import ganymedes01.ganyssurface.client.gui.inventory.GuiWorkTable;
import ganymedes01.ganyssurface.integration.nei.DualWorkTableOverlayHandler;
import ganymedes01.ganyssurface.integration.nei.EncasingBenchOverlayHandler;
import ganymedes01.ganyssurface.integration.nei.MarketSalesHandler;
import ganymedes01.ganyssurface.integration.nei.OMCYieldHandler;
import ganymedes01.ganyssurface.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

/**
 * Gany's Surface
 *
 * @author ganymedes01
 *
 */

public class NEIGanysSurfaceConfig implements IConfigureNEI {

	@Override
	public void loadConfig() {
		if (GanysSurface.enableWorkTables) {
			API.registerGuiOverlay(GuiWorkTable.class, "crafting");
			API.registerGuiOverlayHandler(GuiWorkTable.class, new DefaultOverlayHandler(), "crafting");

			// The dual table has two independent grids and one + button. The custom
			// handler fills the first empty grid (right first), so two different
			// recipes can be placed one after the other. The ghost overlay stays over
			// the right grid and is only drawn on empty slots.
			DualWorkTableOverlayHandler dual = new DualWorkTableOverlayHandler();
			API.registerGuiOverlay(GuiDualWorkTable.class, "crafting", 5 + 75, 11);
			API.registerGuiOverlayHandler(GuiDualWorkTable.class, dual, "crafting");
			API.registerGuiOverlay(GuiPortableDualWorkTable.class, "crafting", 5 + 75, 11);
			API.registerGuiOverlayHandler(GuiPortableDualWorkTable.class, dual, "crafting");
		}

		if (GanysSurface.enableEncasers)
			API.registerGuiOverlayHandler(GuiEncasingBench.class, new EncasingBenchOverlayHandler(), "crafting");

		// GuiCraftingTable is opened whenever the vanilla crafting table is hijacked
		// (enableNoRecipeConflictForCrafTable), which is independent of the result
		// selection master switch (enableNoRecipeConflict). Registering it only under
		// the master switch left NEI without an overlay handler for the hijacked GUI,
		// so its "+" button reported "Mismatch Crafting Grid" (issue #85).
		API.registerGuiOverlay(GuiCraftingTable.class, "crafting");
		API.registerGuiOverlayHandler(GuiCraftingTable.class, new DefaultOverlayHandler(), "crafting");

		if (GanysSurface.enableOMC) {
			API.registerRecipeHandler(new OMCYieldHandler());
			API.registerUsageHandler(new OMCYieldHandler());
		}

		if (GanysSurface.enableMarket) {
			API.registerRecipeHandler(new MarketSalesHandler());
			API.registerUsageHandler(new MarketSalesHandler());
		}

		if (GanysSurface.enableTea) {
			API.hideItem(new ItemStack(ModBlocks.camelliaCrop));
			API.hideItem(new ItemStack(ModItems.mankyCupOfTea));
		}

		if (GanysSurface.enableColouredRedstone)
			for (Block wire : ModBlocks.colouredRedstone)
				if (wire != null)
					API.hideItem(new ItemStack(wire));

		if (GanysSurface.enableDyedArmour) {
			API.hideItem(new ItemStack(ModItems.dyedIronHelmet));
			API.hideItem(new ItemStack(ModItems.dyedIronChestplate));
			API.hideItem(new ItemStack(ModItems.dyedIronLeggings));
			API.hideItem(new ItemStack(ModItems.dyedIronBoots));
			API.hideItem(new ItemStack(ModItems.dyedChainHelmet));
			API.hideItem(new ItemStack(ModItems.dyedChainChestplate));
			API.hideItem(new ItemStack(ModItems.dyedChainLeggings));
			API.hideItem(new ItemStack(ModItems.dyedChainBoots));
		}

		if (GanysSurface.enablePoop)
			API.hideItem(new ItemStack(ModBlocks.poop));

		if (GanysSurface.enableEncasers)
			API.hideItem(new ItemStack(ModItems.storageCase));

		if (GanysSurface.enableEatenCake)
			API.hideItem(new ItemStack(ModItems.eatenCake));

		if (GanysSurface.enableInvertedRedsontLamp)
			API.hideItem(new ItemStack(ModBlocks.invertedRedstoneLampOff));
	}

	@Override
	public String getName() {
		return Reference.MOD_NAME;
	}

	@Override
	public String getVersion() {
		return Reference.VERSION_NUMBER;
	}
}
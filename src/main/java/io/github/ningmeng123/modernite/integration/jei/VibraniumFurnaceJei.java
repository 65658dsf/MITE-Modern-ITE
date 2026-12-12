package io.github.ningmeng123.modernite.integration.jei;

import io.github.ningmeng123.mite.furnace.FurnaceThermalMenuAccess;
import io.github.ningmeng123.mite.integration.jei.FurnaceJeiRecipe;
import io.github.ningmeng123.modernite.content.ExtremeContent;
import io.github.ningmeng123.modernite.content.VibraniumFurnaceBlock;
import io.github.ningmeng123.modernite.mixin.FurnaceMenuDataAccess;
import java.util.stream.Stream;
import mezz.jei.api.gui.handlers.IGuiClickableArea;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.FurnaceScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

/** Uses the base furnace category, batches and catalysts rather than registering a duplicate. @author NingMeng123 */
public final class VibraniumFurnaceJei {
    public static final String FURNACE_ID = "modern_ite:vibranium_furnace";
    public static final RecipeType<FurnaceJeiRecipe> TYPE = RecipeType.create("mite",
            "furnace_modern_ite_vibranium_furnace", FurnaceJeiRecipe.class);
    public static final RecipeType<FurnaceJeiRecipe> BLAST_TYPE = RecipeType.create("mite",
            "furnace_modern_ite_vibranium_blast_furnace", FurnaceJeiRecipe.class);
    private VibraniumFurnaceJei() {}

    /** Both vibranium furnaces use the native furnace screen and share the same heat limit. */
    public static boolean isVibraniumFurnaceScreen(AbstractContainerScreen<?> screen) {
        if (!(screen instanceof FurnaceScreen) || !(screen.getMenu() instanceof FurnaceThermalMenuAccess access))
            return false;
        return access.mite$getMaxHeat() == VibraniumFurnaceBlock.STANDARD.maxHeat();
    }

    /** JEI's vanilla handler is registered first, so its hidden smelting category must not win this arrow click. */
    public static Stream<IGuiClickableArea> prioritizeClickArea(Stream<IGuiClickableArea> original,
            AbstractContainerScreen<?> screen, double mouseX, double mouseY) {
        if (!isVibraniumFurnaceScreen(screen) || mouseX < 78 || mouseX >= 106 || mouseY < 32 || mouseY >= 55)
            return original;
        var data = ((FurnaceMenuDataAccess) screen.getMenu()).modernite$furnaceData();
        int ticks = data.get(AbstractFurnaceBlockEntity.DATA_COOKING_TOTAL_TIME);
        var type = ticks == VibraniumFurnaceBlock.BLAST.cycleTicks() ? BLAST_TYPE : TYPE;
        return Stream.concat(Stream.of(IGuiClickableArea.createBasic(78, 32, 28, 23, type)), original);
    }

    public static void registerInformation(IRecipeRegistration registration) {
        registration.addItemStackInfo(new ItemStack(ExtremeContent.VIBRANIUM_FURNACE.get()),
                Component.translatable("jei.modern_ite.vibranium_furnace_bonus"));
        registration.addItemStackInfo(new ItemStack(ExtremeContent.VIBRANIUM_BLAST_FURNACE.get()),
                Component.translatable("jei.modern_ite.vibranium_blast_furnace_bonus"));
    }
}

package sguest.jeimultiblocks.jei;

import blusunrize.immersiveengineering.api.multiblocks.ClientMultiblocks;
import blusunrize.immersiveengineering.api.multiblocks.ClientMultiblocks.MultiblockManualData;
import blusunrize.immersiveengineering.api.multiblocks.MultiblockHandler.IMultiblock;

import java.util.IdentityHashMap;
import java.util.Map;
import javax.annotation.Nonnull;

import com.mojang.blaze3d.platform.InputConstants;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import sguest.jeimultiblocks.ContentHelper;
import sguest.jeimultiblocks.JeiMultiblocks;
import sguest.jeimultiblocks.MultiblockPreview;

public class MultiblockRecipeCategory implements IRecipeCategory<IMultiblock>
{
    public static final RecipeType<IMultiblock> recipeType = new RecipeType<IMultiblock>(new ResourceLocation(JeiMultiblocks.MODID, "multiblock"), IMultiblock.class);
    private final IDrawable icon;
    private final IDrawable background;
    private final Map<IMultiblock, MultiblockPreview> previews = new IdentityHashMap<>();

    public MultiblockRecipeCategory(IGuiHelper helper)
    {
        background = helper.createBlankDrawable(176, 108);
        icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, ContentHelper.getHammer());
    }

    @Override
    public void draw(@Nonnull IMultiblock multiblock, @Nonnull IRecipeSlotsView recipeSlotsView, @Nonnull GuiGraphics guiGraphics, double mouseX, double mouseY)
    {
        var preview = previews.computeIfAbsent(multiblock, recipe ->
                new MultiblockPreview(recipe, recipeSlotsView.getSlotViews(RecipeIngredientRole.INPUT).size()));
        preview.drawWidget(guiGraphics, mouseX, mouseY);
    }

    @Override
    public boolean handleInput(@Nonnull IMultiblock multiblock, double mouseX, double mouseY, @Nonnull InputConstants.Key input)
    {
        var preview = previews.get(multiblock);
        return input.getType() == InputConstants.Type.MOUSE && preview != null
                && preview.mouseClicked(mouseX, mouseY, input.getValue());
    }

    @Override
    public RecipeType<IMultiblock> getRecipeType() {
        return recipeType;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jeimultiblocks.formMultiblock");
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(@Nonnull IRecipeLayoutBuilder builder, @Nonnull IMultiblock multiblock, @Nonnull IFocusGroup focuses)
    {
        // JEI 17 rebuilds each visible layout here. Create its manual only on first draw.
        previews.remove(multiblock);
        builder.addSlot(RecipeIngredientRole.OUTPUT, 2, 2)
        .addItemStack(new ItemStack(multiblock.getBlock()));

        MultiblockManualData manualData = ClientMultiblocks.get(multiblock);
        int y = 2;
        int x = 154;

        for(ItemStack input : manualData.getTotalMaterials())
        {
            builder.addSlot(RecipeIngredientRole.INPUT, x, y)
            .addItemStack(input);
            y += 20;
            if(y > 100) {
                y = 2;
                x -= 20;
            }
        }
    }
}

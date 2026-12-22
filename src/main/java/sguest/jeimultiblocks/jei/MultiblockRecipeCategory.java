 package sguest.jeimultiblocks.jei;

 import blusunrize.immersiveengineering.api.multiblocks.ClientMultiblocks;
 import blusunrize.immersiveengineering.api.multiblocks.ClientMultiblocks.MultiblockManualData;
 import blusunrize.immersiveengineering.api.multiblocks.MultiblockHandler.IMultiblock;

 import mezz.jei.api.constants.VanillaTypes;
 import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
 import mezz.jei.api.gui.drawable.IDrawable;
 import mezz.jei.api.gui.inputs.IJeiGuiEventListener;
 import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
 import mezz.jei.api.gui.widgets.IRecipeWidget;
 import mezz.jei.api.helpers.IGuiHelper;
 import mezz.jei.api.recipe.IFocusGroup;
 import mezz.jei.api.recipe.RecipeIngredientRole;
 import mezz.jei.api.recipe.RecipeType;
 import mezz.jei.api.recipe.category.IRecipeCategory;
 import net.minecraft.client.gui.navigation.ScreenPosition;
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
    
     public MultiblockRecipeCategory(IGuiHelper helper)
     {
         background = helper.createBlankDrawable(176, 108);
         icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, ContentHelper.getHammer());
     }
    
     @Override
     public void createRecipeExtras(IRecipeExtrasBuilder builder, IMultiblock multiblock, IFocusGroup focuses)
     {
         var preview = new PreviewWidget(multiblock, builder.getRecipeSlots().getSlots(RecipeIngredientRole.INPUT).size());
         builder.addWidget(preview);
         builder.addGuiEventListener(preview);
     }

     private static class PreviewWidget extends MultiblockPreview implements IRecipeWidget, IJeiGuiEventListener {
         PreviewWidget(IMultiblock multiblock, int materialCount) {
             super(multiblock, materialCount);
         }

         @Override
         public ScreenPosition getPosition() {
             return getArea().position();
         }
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
     public void setRecipe(IRecipeLayoutBuilder builder, IMultiblock multiblock, IFocusGroup focuses)
     {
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

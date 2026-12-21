package crazypants.enderio.nei;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidStack;

import org.lwjgl.opengl.GL11;

import com.enderio.core.common.util.FluidUtil;

import codechicken.lib.gui.GuiDraw;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import crazypants.enderio.gui.GuiContainerBaseEIO;
import crazypants.enderio.machine.recipe.IRecipe;
import crazypants.enderio.machine.recipe.RecipeInput;
import crazypants.enderio.machine.vat.GuiVat;
import crazypants.enderio.machine.vat.VatRecipeManager;
import crazypants.enderio.power.PowerDisplayUtil;
import crazypants.util.ColorUtils;

public class VatRecipeHandler extends TemplateRecipeHandler {

    public VatRecipeHandler() {}

    @Override
    public String getRecipeName() {
        return StatCollector.translateToLocal("enderio.nei.vat");
    }

    @Override
    public String getGuiTexture() {
        return GuiContainerBaseEIO.getGuiTexture("vat").toString();
    }

    public PositionedStack getResult() {
        return null;
    }

    @Override
    public Object getRecipeGroupId(int recipe) {
        return ((InnerVatRecipe) arecipes.get(recipe)).groupId;
    }

    @Override
    public Class<? extends GuiContainer> getGuiClass() {
        return GuiVat.class;
    }

    @Override
    public String getOverlayIdentifier() {
        return "EnderIOVat";
    }

    @Override
    public void loadTransferRects() {
        transferRects.add(
                new TemplateRecipeHandler.RecipeTransferRect(
                        new Rectangle(70, 8, 28, 43),
                        "EnderIOVat",
                        new Object[0]));
    }

    @Override
    public void loadCraftingRecipes(String outputId, Object... results) {
        if (outputId.equals("liquid")) {
            loadCraftingRecipes((FluidStack) results[0]);
        } else if (outputId.equals("EnderIOVat") && getClass() == VatRecipeHandler.class) {
            List<IRecipe> recipes = VatRecipeManager.getInstance().getRecipes();
            for (IRecipe recipe : recipes) {
                arecipes.addAll(createRecipes(recipe));
            }
        } else {
            super.loadCraftingRecipes(outputId, results);
        }
    }

    @Override
    public void loadCraftingRecipes(ItemStack result) {
        FluidStack fluid = FluidUtil.getFluidFromItem(result);
        if (fluid != null) {
            loadCraftingRecipes(fluid);
        }
    }

    public void loadCraftingRecipes(FluidStack result) {
        List<IRecipe> recipes = VatRecipeManager.getInstance().getRecipes();
        for (IRecipe recipe : recipes) {
            FluidStack output = recipe.getOutputs()[0].getFluidOutput();
            if (output.isFluidEqual(result)) {
                arecipes.addAll(createRecipes(recipe));
            }
        }
    }

    @Override
    public void loadUsageRecipes(String inputId, Object... ingredients) {
        if (inputId.equals("liquid")) {
            loadUsageRecipes((FluidStack) ingredients[0]);
        } else {
            super.loadUsageRecipes(inputId, ingredients);
        }
    }

    @Override
    public void loadUsageRecipes(ItemStack ingredient) {
        FluidStack fluid = FluidUtil.getFluidFromItem(ingredient);
        if (fluid != null) {
            loadUsageRecipes(fluid);
        }

        List<IRecipe> recipes = VatRecipeManager.getInstance().getRecipes();
        for (IRecipe recipe : recipes) {
            if (recipe.isValidInput(0, ingredient) || recipe.isValidInput(1, ingredient)) {
                for (InnerVatRecipe res : createRecipes(recipe)) {
                    if (res.contains(res.inputs, ingredient)) {
                        res.setIngredientPermutation(res.inputs, ingredient);
                        arecipes.add(res);
                    }
                }
            }
        }
    }

    public void loadUsageRecipes(FluidStack ingredient) {
        List<IRecipe> recipes = VatRecipeManager.getInstance().getRecipes();
        for (IRecipe recipe : recipes) {
            if (recipe.isValidInput(ingredient)) {
                arecipes.addAll(createRecipes(recipe));
            }
        }
    }

    @Override
    public void drawBackground(int recipeIndex) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GuiDraw.changeTexture(getGuiTexture());
        GuiDraw.drawTexturedModalRect(22, 0, 27, 11, 123, 52);
    }

    @Override
    public void drawExtras(int recipeIndex) {
        InnerVatRecipe rec = (InnerVatRecipe) arecipes.get(recipeIndex);

        String energyString = PowerDisplayUtil.formatPower(rec.energy) + " " + PowerDisplayUtil.abrevation();
        GuiDraw.drawStringC(energyString, 86, 54, ColorUtils.neiEnergyString.getColor(), false);

        drawMultiplier(rec.firstStack, rec.firstMultiplier);
        drawMultiplier(rec.secondStack, rec.secondMultiplier);
    }

    private static void drawMultiplier(PositionedStack stack, float multiplier) {
        if (stack != null) {
            GuiDraw.drawStringC(
                    "x" + multiplier,
                    stack.relx + 8,
                    stack.rely + 19,
                    ColorUtils.neiMultiplierString.getColor(),
                    false);
        }
    }

    public List<ItemStack> getInputs(RecipeInput input) {
        List<ItemStack> result = new ArrayList<>();
        result.add(input.getInput());
        ItemStack[] eq = input.getEquivelentInputs();
        if (eq != null) {
            for (ItemStack st : eq) {
                result.add(st);
            }
        }
        return result;
    }

    private List<InnerVatRecipe> createRecipes(IRecipe recipe) {
        final Map<Float, List<ItemStack>> firstGroups = new LinkedHashMap<>();
        final Map<Float, List<ItemStack>> secondGroups = new LinkedHashMap<>();
        FluidStack inFluid = null;
        float fluidMultiplier = 1f;

        for (RecipeInput input : recipe.getInputs()) {
            if (input.getInput() != null) {
                if (input.getSlotNumber() == 0) {
                    firstGroups.computeIfAbsent(input.getMulitplier(), k -> new ArrayList<>()).addAll(getInputs(input));
                } else if (input.getSlotNumber() == 1) {
                    secondGroups.computeIfAbsent(input.getMulitplier(), k -> new ArrayList<>())
                            .addAll(getInputs(input));
                }
            } else if (input.getFluidInput() != null) {
                inFluid = input.getFluidInput();
                fluidMultiplier = input.getMulitplier();
            }
        }

        if (firstGroups.isEmpty()) {
            firstGroups.put(1f, Collections.emptyList());
        }

        if (secondGroups.isEmpty()) {
            secondGroups.put(1f, Collections.emptyList());
        }

        final FluidStack result = recipe.getOutputs()[0].getFluidOutput();
        final List<InnerVatRecipe> recipes = new ArrayList<>();

        for (Map.Entry<Float, List<ItemStack>> first : firstGroups.entrySet()) {
            for (Map.Entry<Float, List<ItemStack>> second : secondGroups.entrySet()) {
                recipes.add(
                        new InnerVatRecipe(
                                recipe,
                                recipe.getEnergyRequired(),
                                first.getValue(),
                                first.getKey(),
                                second.getValue(),
                                second.getKey(),
                                inFluid,
                                fluidMultiplier,
                                result));
            }
        }

        return recipes;
    }

    public class InnerVatRecipe extends TemplateRecipeHandler.CachedRecipe {

        private final List<PositionedStack> inputs = new ArrayList<>();
        private final PositionedStack result;
        private final Object groupId;
        private final int energy;
        private final float firstMultiplier;
        private final float secondMultiplier;
        private PositionedStack firstStack;
        private PositionedStack secondStack;

        public int getEnergy() {
            return energy;
        }

        @Override
        public List<PositionedStack> getIngredients() {
            return this.inputs;
        }

        @Override
        public PositionedStack getResult() {
            return this.result;
        }

        public InnerVatRecipe(Object groupId, int energy, List<ItemStack> firstInputs, float firstMultiplier,
                List<ItemStack> secondInputs, float secondMultiplier, FluidStack inFluid, float fluidMultiplier,
                FluidStack resultFluid) {
            this.groupId = groupId;
            this.energy = energy;
            this.firstMultiplier = firstMultiplier;
            this.secondMultiplier = secondMultiplier;

            if (!firstInputs.isEmpty()) {
                this.firstStack = new PositionedStack(firstInputs, 51, 1);
                this.inputs.add(this.firstStack);
            }

            if (!secondInputs.isEmpty()) {
                this.secondStack = new PositionedStack(secondInputs, 100, 1);
                this.inputs.add(this.secondStack);
            }

            final float itemMultiplier = firstMultiplier * secondMultiplier;

            if (inFluid != null) {
                this.inputs.add(createTank(inFluid, itemMultiplier, 25));
            }

            this.result = createTank(resultFluid, itemMultiplier * fluidMultiplier, 127);
        }

        private static PositionedStack.Tank createTank(FluidStack fluid, float multiplier, int x) {
            return new PositionedStack.Tank(
                    new FluidStack(fluid, Math.round(FluidContainerRegistry.BUCKET_VOLUME * multiplier)),
                    x,
                    1,
                    15,
                    47,
                    FluidContainerRegistry.BUCKET_VOLUME * 8);
        }
    }
}

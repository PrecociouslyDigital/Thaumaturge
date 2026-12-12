package com.leclowndu93150.thaumaturge.platform.crafting;

import java.util.List;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.item.ItemStack;

/** CraftingInput from 1.21: a grid of stacks, trimmed to the smallest box that holds every non-empty stack. */
public class CraftingInput implements RecipeInput {
    public static final CraftingInput EMPTY = new CraftingInput(0, 0, List.of());

    private final int width;
    private final int height;
    private final List<ItemStack> items;
    private final StackedContents stackedContents = new StackedContents();
    private final int ingredientCount;

    private CraftingInput(int width, int height, List<ItemStack> items) {
        this.width = width;
        this.height = height;
        this.items = items;
        int count = 0;
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                count++;
                stackedContents.accountStack(stack, 1);
            }
        }
        this.ingredientCount = count;
    }

    public static CraftingInput of(int width, int height, List<ItemStack> items) {
        if (width == 0 || height == 0) {
            return EMPTY;
        }
        int left = width - 1;
        int right = 0;
        int top = height - 1;
        int bottom = 0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (!items.get(x + y * width).isEmpty()) {
                    left = Math.min(left, x);
                    right = Math.max(right, x);
                    top = Math.min(top, y);
                    bottom = Math.max(bottom, y);
                }
            }
        }
        if (right < left) {
            return EMPTY;
        }
        int trimmedWidth = right - left + 1;
        int trimmedHeight = bottom - top + 1;
        ItemStack[] trimmed = new ItemStack[trimmedWidth * trimmedHeight];
        for (int y = 0; y < trimmedHeight; y++) {
            for (int x = 0; x < trimmedWidth; x++) {
                trimmed[x + y * trimmedWidth] = items.get(left + x + (top + y) * width);
            }
        }
        return new CraftingInput(trimmedWidth, trimmedHeight, List.of(trimmed));
    }

    @Override
    public ItemStack getItem(int index) {
        return items.get(index);
    }

    public ItemStack getItem(int x, int y) {
        return items.get(x + y * width);
    }

    @Override
    public int size() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        return ingredientCount == 0;
    }

    public StackedContents stackedContents() {
        return stackedContents;
    }

    public List<ItemStack> items() {
        return items;
    }

    public int ingredientCount() {
        return ingredientCount;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }
}

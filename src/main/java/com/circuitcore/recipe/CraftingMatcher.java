package com.circuitcore.recipe;

import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Pure matching logic for {@link WorkbenchRecipe}.
 *
 * <p>Shaped recipes may be placed anywhere in the 3x3 grid. Empty rows and columns are
 * trimmed on both the recipe and the grid before they are compared. Shapeless recipes use a
 * small backtracking search so duplicate ingredients are handled correctly.</p>
 */
public final class CraftingMatcher {

    private CraftingMatcher() {
    }

    /**
     * Finds the first recipe that matches the grid.
     */
    public static @NotNull Optional<WorkbenchMatch> find(@NotNull List<WorkbenchRecipe> recipes,
                                                         @NotNull ItemStack[] grid) {
        for (WorkbenchRecipe recipe : recipes) {
            Optional<WorkbenchMatch> match = match(recipe, grid);
            if (match.isPresent()) {
                return match;
            }
        }
        return Optional.empty();
    }

    /**
     * Tests one recipe against the grid.
     */
    public static @NotNull Optional<WorkbenchMatch> match(@NotNull WorkbenchRecipe recipe,
                                                          @NotNull ItemStack[] grid) {
        if (grid.length != 9) {
            throw new IllegalArgumentException("A workbench grid must have exactly 9 slots");
        }
        return recipe.shapeless() ? matchShapeless(recipe, grid) : matchShaped(recipe, grid);
    }

    /**
     * @return how many times the match can be crafted from the current stack sizes
     */
    public static int maxCrafts(@NotNull WorkbenchMatch match, @NotNull ItemStack[] grid) {
        int crafts = Integer.MAX_VALUE;
        for (int slot : match.slots()) {
            ItemStack stack = grid[slot];
            if (stack == null || stack.getType().isAir()) {
                return 0;
            }
            crafts = Math.min(crafts, stack.getAmount());
        }
        return crafts == Integer.MAX_VALUE ? 0 : crafts;
    }

    /**
     * Removes {@code crafts} items from every matched slot.
     */
    public static void consume(@NotNull WorkbenchMatch match, @NotNull ItemStack[] grid,
                               int crafts) {
        for (int slot : match.slots()) {
            ItemStack stack = grid[slot];
            if (stack == null) {
                continue;
            }
            int left = stack.getAmount() - crafts;
            if (left <= 0) {
                grid[slot] = null;
            } else {
                stack.setAmount(left);
            }
        }
    }

    private static Optional<WorkbenchMatch> matchShaped(WorkbenchRecipe recipe, ItemStack[] grid) {
        List<Cell> pattern = patternCells(recipe);
        Bounds shapeBounds = bounds(pattern);

        List<Cell> filled = new ArrayList<>();
        Bounds gridBounds = null;
        for (int slot = 0; slot < grid.length; slot++) {
            ItemStack stack = grid[slot];
            if (stack == null || stack.getType().isAir()) {
                continue;
            }
            Cell cell = new Cell(slot / 3, slot % 3, stack);
            filled.add(cell);
            gridBounds = gridBounds == null ? new Bounds(cell.row(), cell.row(), cell.column(), cell.column())
                    : gridBounds.include(cell.row(), cell.column());
        }
        if (gridBounds == null || !shapeBounds.sameSize(gridBounds)) {
            return Optional.empty();
        }

        int[] slots = new int[filled.size()];
        int assigned = 0;
        for (Cell cell : filled) {
            int shapeRow = cell.row() - gridBounds.minRow() + shapeBounds.minRow();
            int shapeColumn = cell.column() - gridBounds.minCol() + shapeBounds.minCol();
            ItemStack ingredient = ingredientAt(pattern, shapeRow, shapeColumn);
            if (ingredient == null || !ingredient.isSimilar(cell.stack())) {
                return Optional.empty();
            }
            slots[assigned++] = cell.row() * 3 + cell.column();
        }
        return Optional.of(new WorkbenchMatch(recipe, slots));
    }

    private static Optional<WorkbenchMatch> matchShapeless(WorkbenchRecipe recipe, ItemStack[] grid) {
        List<Integer> filledSlots = new ArrayList<>();
        for (int slot = 0; slot < grid.length; slot++) {
            ItemStack stack = grid[slot];
            if (stack != null && !stack.getType().isAir()) {
                filledSlots.add(slot);
            }
        }

        List<ItemStack> ingredients = recipe.shapelessIngredients();
        if (filledSlots.size() != ingredients.size()) {
            return Optional.empty();
        }

        int[] assignment = new int[ingredients.size()];
        boolean[] used = new boolean[grid.length];
        if (!assign(ingredients, 0, grid, filledSlots, assignment, used)) {
            return Optional.empty();
        }
        return Optional.of(new WorkbenchMatch(recipe, assignment));
    }

    private static boolean assign(List<ItemStack> ingredients, int index, ItemStack[] grid,
                                  List<Integer> filledSlots, int[] assignment, boolean[] used) {
        if (index == ingredients.size()) {
            return true;
        }
        ItemStack ingredient = ingredients.get(index);
        for (int slot : filledSlots) {
            if (used[slot]) {
                continue;
            }
            ItemStack stack = grid[slot];
            if (stack == null || !ingredient.isSimilar(stack)) {
                continue;
            }
            used[slot] = true;
            assignment[index] = slot;
            if (assign(ingredients, index + 1, grid, filledSlots, assignment, used)) {
                return true;
            }
            used[slot] = false;
        }
        return false;
    }

    private static List<Cell> patternCells(WorkbenchRecipe recipe) {
        List<Cell> cells = new ArrayList<>();
        for (int row = 0; row < recipe.shape().size(); row++) {
            String line = recipe.shape().get(row);
            for (int column = 0; column < line.length(); column++) {
                char symbol = line.charAt(column);
                if (symbol == ' ' || symbol == '.') {
                    continue;
                }
                ItemStack ingredient = recipe.ingredients().get(symbol);
                if (ingredient == null) {
                    throw new IllegalStateException("Recipe " + recipe.id()
                            + " uses undefined symbol '" + symbol + "'");
                }
                cells.add(new Cell(row, column, ingredient));
            }
        }
        if (cells.isEmpty()) {
            throw new IllegalStateException("Recipe " + recipe.id() + " has an empty shape");
        }
        return cells;
    }

    private static Bounds bounds(List<Cell> cells) {
        Bounds bounds = new Bounds(cells.get(0).row(), cells.get(0).row(),
                cells.get(0).column(), cells.get(0).column());
        for (Cell cell : cells) {
            bounds = bounds.include(cell.row(), cell.column());
        }
        return bounds;
    }

    private static ItemStack ingredientAt(List<Cell> cells, int row, int column) {
        for (Cell cell : cells) {
            if (cell.row() == row && cell.column() == column) {
                return cell.stack();
            }
        }
        return null;
    }

    private record Cell(int row, int column, ItemStack stack) {
    }

    private record Bounds(int minRow, int maxRow, int minCol, int maxCol) {

        Bounds include(int row, int column) {
            return new Bounds(Math.min(minRow, row), Math.max(maxRow, row),
                    Math.min(minCol, column), Math.max(maxCol, column));
        }

        boolean sameSize(Bounds other) {
            return maxRow - minRow == other.maxRow - other.minRow
                    && maxCol - minCol == other.maxCol - other.minCol;
        }
    }
}

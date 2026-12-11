package com.circuitcore.item;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * The CircuitCore periodic table.
 *
 * <p>The table is deliberately curated: only the 25 best-known elements are registered,
 * so every element has a clear place in the machine chain instead of filling the
 * catalogue with synthetic superheavy entries. Every element is a normal
 * {@link ItemKey}, registered together with the rest of the catalogue, so it works with
 * {@code /cc give}, tooltips, the guide and recipes without extra plumbing.</p>
 *
 * <p>Definitions are sorted by atomic number at class load, so the guide and item lists
 * always match the real table.</p>
 */
public final class Element {

    /**
     * Periodic table block an element belongs to.
     */
    public enum Category {
        ALKALI_METAL("Alkali metal"),
        ALKALINE_EARTH_METAL("Alkaline earth metal"),
        TRANSITION_METAL("Transition metal"),
        POST_TRANSITION_METAL("Post-transition metal"),
        METALLOID("Metalloid"),
        REACTIVE_NONMETAL("Reactive nonmetal"),
        HALOGEN("Halogen"),
        NOBLE_GAS("Noble gas"),
        LANTHANIDE("Lanthanide"),
        ACTINIDE("Actinide");

        private final String display;

        Category(@NotNull String display) {
            this.display = display;
        }

        public @NotNull String display() {
            return display;
        }
    }

    private static final int MODEL_BASE = 500;

    private static final List<Element> ALL;
    private static final Map<String, Element> BY_ID;
    private static final Map<String, Element> BY_SYMBOL;

    static {
        List<Element> elements = new ArrayList<>(List.of(
                element("H", "Hydrogen", 1, Category.REACTIVE_NONMETAL,
                        "Fuel cells and hydrogenation."),
                element("He", "Helium", 2, Category.NOBLE_GAS,
                        "Coolant for superconductors and reactors."),
                element("C", "Carbon", 6, Category.REACTIVE_NONMETAL,
                        "Steel, electrodes and chemical reduction."),
                element("N", "Nitrogen", 7, Category.REACTIVE_NONMETAL,
                        "Inert atmospheres and silicon doping."),
                element("O", "Oxygen", 8, Category.REACTIVE_NONMETAL,
                        "Oxidizer for fuel cells and smelting."),
                element("Na", "Sodium", 11, Category.ALKALI_METAL,
                        "Sodium lamps and chemical reduction."),
                element("Mg", "Magnesium", 12, Category.ALKALINE_EARTH_METAL,
                        "Light alloys and flares."),
                element("Al", "Aluminium", 13, Category.POST_TRANSITION_METAL,
                        "Lightweight chassis and cabling."),
                element("Si", "Silicon", 14, Category.METALLOID,
                        "Semiconductors and solar cells."),
                element("P", "Phosphorus", 15, Category.REACTIVE_NONMETAL,
                        "N-type doping for silicon."),
                element("S", "Sulfur", 16, Category.REACTIVE_NONMETAL,
                        "Vulcanized rubber and battery chemistry."),
                element("Cl", "Chlorine", 17, Category.HALOGEN,
                        "Etchants and PVC production."),
                element("Ca", "Calcium", 20, Category.ALKALINE_EARTH_METAL,
                        "Alloys and cement."),
                element("Ti", "Titanium", 22, Category.TRANSITION_METAL,
                        "Aerospace alloys and strong frames."),
                element("Cr", "Chromium", 24, Category.TRANSITION_METAL,
                        "Stainless steel and plating."),
                element("Fe", "Iron", 26, Category.TRANSITION_METAL,
                        "Steel and machine frames."),
                element("Ni", "Nickel", 28, Category.TRANSITION_METAL,
                        "Batteries, magnets and plating."),
                element("Cu", "Copper", 29, Category.TRANSITION_METAL,
                        "Wiring and circuit boards."),
                element("Zn", "Zinc", 30, Category.TRANSITION_METAL,
                        "Galvanizing and batteries."),
                element("Ag", "Silver", 47, Category.TRANSITION_METAL,
                        "High-conductivity contacts."),
                element("Sn", "Tin", 50, Category.POST_TRANSITION_METAL,
                        "Solder and tin plating."),
                element("W", "Tungsten", 74, Category.TRANSITION_METAL,
                        "Filaments, heat shields and reactor parts."),
                element("Ir", "Iridium", 77, Category.TRANSITION_METAL,
                        "Crucibles, spark plugs and T4 parts."),
                element("Au", "Gold", 79, Category.TRANSITION_METAL,
                        "Contacts and corrosion resistance."),
                element("U", "Uranium", 92, Category.ACTINIDE,
                        "Reactor fuel and dense shielding.")
        ));
        elements.sort(Comparator.comparingInt(Element::number));

        Map<String, Element> byId = new LinkedHashMap<>();
        Map<String, Element> bySymbol = new LinkedHashMap<>();
        for (Element element : elements) {
            if (byId.put(element.id(), element) != null) {
                throw new IllegalStateException("Duplicate element id: " + element.id());
            }
            if (bySymbol.put(element.symbol(), element) != null) {
                throw new IllegalStateException("Duplicate element symbol: " + element.symbol());
            }
        }

        ALL = List.copyOf(elements);
        BY_ID = Map.copyOf(byId);
        BY_SYMBOL = Map.copyOf(bySymbol);
    }

    private final String symbol;
    private final String name;
    private final int number;
    private final Category category;
    private final String hint;
    private final ItemKey key;

    private Element(@NotNull String symbol, @NotNull String name, int number,
                    @NotNull Category category, @NotNull Material material,
                    @NotNull String hint) {
        this.symbol = symbol;
        this.name = name;
        this.number = number;
        this.category = category;
        this.hint = hint;
        this.key = new ItemKey(name.toLowerCase(Locale.ROOT), 0, material, name,
                MODEL_BASE + number);
    }

    private static @NotNull Element element(@NotNull String symbol, @NotNull String name,
                                            int number, @NotNull Category category,
                                            @NotNull String hint) {
        return new Element(symbol, name, number, category, materialFor(symbol), hint);
    }

    private static @NotNull Material materialFor(@NotNull String symbol) {
        return switch (symbol) {
            case "H", "He", "N", "O", "Cl" -> Material.GLASS_BOTTLE;
            case "C" -> Material.COAL;
            case "Na" -> Material.SUGAR;
            case "Mg" -> Material.WHITE_DYE;
            case "Al", "Ni", "Zn" -> Material.IRON_NUGGET;
            case "Si" -> Material.QUARTZ;
            case "P", "S" -> Material.GUNPOWDER;
            case "Ca" -> Material.CALCITE;
            case "Ti", "Cr", "Fe", "Ag", "Sn" -> Material.IRON_INGOT;
            case "Cu" -> Material.COPPER_INGOT;
            case "W" -> Material.NETHERITE_SCRAP;
            case "Ir" -> Material.NETHERITE_INGOT;
            case "Au" -> Material.GOLD_INGOT;
            case "U" -> Material.LIME_DYE;
            default -> Material.IRON_NUGGET;
        };
    }

    /**
     * @return the element's atomic symbol, such as {@code U}
     */
    public @NotNull String symbol() {
        return symbol;
    }

    /**
     * @return the English element name, such as {@code Uranium}
     */
    public @NotNull String name() {
        return name;
    }

    /**
     * @return the real periodic-table atomic number
     */
    public int number() {
        return number;
    }

    /**
     * @return the periodic table block
     */
    public @NotNull Category category() {
        return category;
    }

    /**
     * @return a short gameplay hint, or an empty string
     */
    public @NotNull String hint() {
        return hint;
    }

    /**
     * @return the item definition registered in the main catalogue
     */
    public @NotNull ItemKey key() {
        return key;
    }

    /**
     * @return the stable item id, such as {@code uranium}
     */
    public @NotNull String id() {
        return key.id();
    }

    /**
     * @return every registered element, sorted by atomic number
     */
    public static @NotNull List<Element> all() {
        return ALL;
    }

    /**
     * @return the item definitions of every element, in atomic order
     */
    public static @NotNull List<ItemKey> keys() {
        return ALL.stream().map(Element::key).toList();
    }

    /**
     * @return the element registered under an item id, if any
     */
    public static @NotNull Optional<Element> byId(@NotNull String id) {
        return Optional.ofNullable(BY_ID.get(id.toLowerCase(Locale.ROOT)));
    }

    /**
     * @return the element with the given atomic symbol, if any
     */
    public static @NotNull Optional<Element> bySymbol(@NotNull String symbol) {
        return Optional.ofNullable(BY_SYMBOL.get(symbol));
    }
}

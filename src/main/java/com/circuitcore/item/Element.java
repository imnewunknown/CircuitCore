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
 * <p>Every element is a normal {@link ItemKey}, registered together with the rest of the
 * catalogue, so it works with {@code /cc give}, tooltips, the guide and future recipes
 * without extra plumbing. Elements are tier 0 raw materials.</p>
 *
 * <p>Definitions are written in the order of the periodic table and sorted by atomic
 * number at class load, so the guide and item lists always match the real table.</p>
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
                        "Fuel cells, ammonia and hydrogenation."),
                element("He", "Helium", 2, Category.NOBLE_GAS,
                        "Coolant for superconductors and reactors."),
                element("Li", "Lithium", 3, Category.ALKALI_METAL,
                        "Lithium-ion battery chemistry."),
                element("Be", "Beryllium", 4, Category.ALKALINE_EARTH_METAL, ""),
                element("B", "Boron", 5, Category.METALLOID,
                        "Dopant for silicon and heat-resistant glass."),
                element("C", "Carbon", 6, Category.REACTIVE_NONMETAL,
                        "Steel, plastics and electrodes."),
                element("N", "Nitrogen", 7, Category.REACTIVE_NONMETAL,
                        "Nitrogen doping and inert atmospheres."),
                element("O", "Oxygen", 8, Category.REACTIVE_NONMETAL,
                        "Oxidizer for fuel cells and smelting."),
                element("F", "Fluorine", 9, Category.HALOGEN,
                        "Etchants and fluoropolymers."),
                element("Ne", "Neon", 10, Category.NOBLE_GAS, ""),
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
                        "Etching and PVC production."),
                element("Ar", "Argon", 18, Category.NOBLE_GAS,
                        "Inert shielding gas for welding."),
                element("K", "Potassium", 19, Category.ALKALI_METAL,
                        "Potassium batteries and fertilizers."),
                element("Ca", "Calcium", 20, Category.ALKALINE_EARTH_METAL,
                        "Alloys and cement."),
                element("Sc", "Scandium", 21, Category.TRANSITION_METAL, ""),
                element("Ti", "Titanium", 22, Category.TRANSITION_METAL,
                        "Aerospace alloys and strong frames."),
                element("V", "Vanadium", 23, Category.TRANSITION_METAL, ""),
                element("Cr", "Chromium", 24, Category.TRANSITION_METAL,
                        "Stainless steel and plating."),
                element("Mn", "Manganese", 25, Category.TRANSITION_METAL,
                        "Steel hardening and battery cathodes."),
                element("Fe", "Iron", 26, Category.TRANSITION_METAL,
                        "Steel and machine frames."),
                element("Co", "Cobalt", 27, Category.TRANSITION_METAL,
                        "Magnets and battery cathodes."),
                element("Ni", "Nickel", 28, Category.TRANSITION_METAL,
                        "Batteries, magnets and plating."),
                element("Cu", "Copper", 29, Category.TRANSITION_METAL,
                        "Wiring and circuit boards."),
                element("Zn", "Zinc", 30, Category.TRANSITION_METAL,
                        "Galvanizing and batteries."),
                element("Ga", "Gallium", 31, Category.POST_TRANSITION_METAL,
                        "Gallium nitride semiconductors."),
                element("Ge", "Germanium", 32, Category.METALLOID,
                        "Infrared optics and early transistors."),
                element("As", "Arsenic", 33, Category.METALLOID,
                        "Gallium arsenide semiconductors."),
                element("Se", "Selenium", 34, Category.REACTIVE_NONMETAL,
                        "Photocells and glass tinting."),
                element("Br", "Bromine", 35, Category.HALOGEN,
                        "Flame retardants and photography."),
                element("Kr", "Krypton", 36, Category.NOBLE_GAS,
                        "High-performance lighting."),
                element("Rb", "Rubidium", 37, Category.ALKALI_METAL,
                        "Atomic clocks and specialty glass."),
                element("Sr", "Strontium", 38, Category.ALKALINE_EARTH_METAL,
                        "Ferrite magnets and fireworks."),
                element("Y", "Yttrium", 39, Category.TRANSITION_METAL, ""),
                element("Zr", "Zirconium", 40, Category.TRANSITION_METAL,
                        "Corrosion-resistant cladding."),
                element("Nb", "Niobium", 41, Category.TRANSITION_METAL,
                        "Superconducting magnets."),
                element("Mo", "Molybdenum", 42, Category.TRANSITION_METAL,
                        "High-temperature alloys."),
                element("Tc", "Technetium", 43, Category.TRANSITION_METAL,
                        "Medical imaging isotopes."),
                element("Ru", "Ruthenium", 44, Category.TRANSITION_METAL,
                        "Catalysts and electrical contacts."),
                element("Rh", "Rhodium", 45, Category.TRANSITION_METAL,
                        "Catalytic converters."),
                element("Pd", "Palladium", 46, Category.TRANSITION_METAL,
                        "Catalysts and hydrogen storage."),
                element("Ag", "Silver", 47, Category.TRANSITION_METAL,
                        "High-conductivity contacts."),
                element("Cd", "Cadmium", 48, Category.TRANSITION_METAL,
                        "Legacy battery chemistry."),
                element("In", "Indium", 49, Category.POST_TRANSITION_METAL,
                        "Indium tin oxide displays."),
                element("Sn", "Tin", 50, Category.POST_TRANSITION_METAL,
                        "Solder and tin plating."),
                element("Sb", "Antimony", 51, Category.METALLOID,
                        "Flame retardants and alloys."),
                element("Te", "Tellurium", 52, Category.METALLOID,
                        "Solar cells and thermoelectrics."),
                element("I", "Iodine", 53, Category.HALOGEN,
                        "Specialty chemistry and lamps."),
                element("Xe", "Xenon", 54, Category.NOBLE_GAS,
                        "Ion thrusters and lighting."),
                element("Cs", "Caesium", 55, Category.ALKALI_METAL,
                        "Atomic clocks and photoelectric cells."),
                element("Ba", "Barium", 56, Category.ALKALINE_EARTH_METAL,
                        "Ferrite magnets and glassmaking."),
                element("La", "Lanthanum", 57, Category.LANTHANIDE,
                        "Camera lenses and battery alloys."),
                element("Ce", "Cerium", 58, Category.LANTHANIDE,
                        "Polishing powders and catalysts."),
                element("Pr", "Praseodymium", 59, Category.LANTHANIDE, ""),
                element("Nd", "Neodymium", 60, Category.LANTHANIDE,
                        "Strong permanent magnets."),
                element("Pm", "Promethium", 61, Category.LANTHANIDE, ""),
                element("Sm", "Samarium", 62, Category.LANTHANIDE,
                        "Samarium-cobalt magnets."),
                element("Eu", "Europium", 63, Category.LANTHANIDE,
                        "Phosphors for displays."),
                element("Gd", "Gadolinium", 64, Category.LANTHANIDE,
                        "MRI contrast and neutron shielding."),
                element("Tb", "Terbium", 65, Category.LANTHANIDE,
                        "Green phosphors and magnets."),
                element("Dy", "Dysprosium", 66, Category.LANTHANIDE,
                        "High-temperature magnets."),
                element("Ho", "Holmium", 67, Category.LANTHANIDE,
                        "Laser crystals and magnets."),
                element("Er", "Erbium", 68, Category.LANTHANIDE,
                        "Fiber-optic amplifiers."),
                element("Tm", "Thulium", 69, Category.LANTHANIDE, ""),
                element("Yb", "Ytterbium", 70, Category.LANTHANIDE,
                        "Laser and fiber-optic doping."),
                element("Lu", "Lutetium", 71, Category.LANTHANIDE,
                        "Detector crystals and catalysts."),
                element("Hf", "Hafnium", 72, Category.TRANSITION_METAL,
                        "Reactor control rods."),
                element("Ta", "Tantalum", 73, Category.TRANSITION_METAL,
                        "Capacitors and corrosion-proof parts."),
                element("W", "Tungsten", 74, Category.TRANSITION_METAL,
                        "Filaments and heat shields."),
                element("Re", "Rhenium", 75, Category.TRANSITION_METAL,
                        "High-temperature alloys."),
                element("Os", "Osmium", 76, Category.TRANSITION_METAL,
                        "Hard alloys and electrical contacts."),
                element("Ir", "Iridium", 77, Category.TRANSITION_METAL,
                        "Crucibles, spark plugs and T4 parts."),
                element("Pt", "Platinum", 78, Category.TRANSITION_METAL,
                        "Catalysts and electrodes."),
                element("Au", "Gold", 79, Category.TRANSITION_METAL,
                        "Contacts and corrosion resistance."),
                element("Hg", "Mercury", 80, Category.TRANSITION_METAL,
                        "Legacy switches and lamps."),
                element("Tl", "Thallium", 81, Category.POST_TRANSITION_METAL,
                        "Infrared detectors."),
                element("Pb", "Lead", 82, Category.POST_TRANSITION_METAL,
                        "Radiation shielding and solder."),
                element("Bi", "Bismuth", 83, Category.POST_TRANSITION_METAL,
                        "Low-melting alloys."),
                element("Po", "Polonium", 84, Category.POST_TRANSITION_METAL,
                        "Radioisotope heat sources."),
                element("At", "Astatine", 85, Category.HALOGEN,
                        "Rare halogen for research."),
                element("Rn", "Radon", 86, Category.NOBLE_GAS,
                        "Geological tracing."),
                element("Fr", "Francium", 87, Category.ALKALI_METAL,
                        "Research-only alkali metal."),
                element("Ra", "Radium", 88, Category.ALKALINE_EARTH_METAL,
                        "Legacy luminous paint."),
                element("Ac", "Actinium", 89, Category.ACTINIDE,
                        "Neutron sources."),
                element("Th", "Thorium", 90, Category.ACTINIDE,
                        "Nuclear fuel breeding."),
                element("Pa", "Protactinium", 91, Category.ACTINIDE,
                        "Research-only actinide."),
                element("U", "Uranium", 92, Category.ACTINIDE,
                        "Nuclear fuel and dense shielding."),
                element("Np", "Neptunium", 93, Category.ACTINIDE,
                        "Nuclear research and fuel breeding."),
                element("Pu", "Plutonium", 94, Category.ACTINIDE,
                        "Nuclear fuel and RTGs."),
                element("Am", "Americium", 95, Category.ACTINIDE,
                        "Smoke detectors."),
                element("Cm", "Curium", 96, Category.ACTINIDE,
                        "Radioisotope power sources."),
                element("Bk", "Berkelium", 97, Category.ACTINIDE,
                        "Research-only actinide."),
                element("Cf", "Californium", 98, Category.ACTINIDE,
                        "Neutron sources."),
                element("Es", "Einsteinium", 99, Category.ACTINIDE,
                        "Research-only actinide."),
                element("Fm", "Fermium", 100, Category.ACTINIDE,
                        "Research-only actinide."),
                element("Md", "Mendelevium", 101, Category.ACTINIDE,
                        "Research-only actinide."),
                element("No", "Nobelium", 102, Category.ACTINIDE,
                        "Research-only actinide."),
                element("Lr", "Lawrencium", 103, Category.ACTINIDE,
                        "Research-only actinide."),
                element("Rf", "Rutherfordium", 104, Category.TRANSITION_METAL,
                        "Synthetic superheavy element."),
                element("Db", "Dubnium", 105, Category.TRANSITION_METAL,
                        "Synthetic superheavy element."),
                element("Sg", "Seaborgium", 106, Category.TRANSITION_METAL,
                        "Synthetic superheavy element."),
                element("Bh", "Bohrium", 107, Category.TRANSITION_METAL,
                        "Synthetic superheavy element."),
                element("Hs", "Hassium", 108, Category.TRANSITION_METAL,
                        "Synthetic superheavy element."),
                element("Mt", "Meitnerium", 109, Category.TRANSITION_METAL,
                        "Synthetic superheavy element."),
                element("Ds", "Darmstadtium", 110, Category.TRANSITION_METAL,
                        "Synthetic superheavy element."),
                element("Rg", "Roentgenium", 111, Category.TRANSITION_METAL,
                        "Synthetic superheavy element."),
                element("Cn", "Copernicium", 112, Category.TRANSITION_METAL,
                        "Synthetic superheavy element."),
                element("Nh", "Nihonium", 113, Category.POST_TRANSITION_METAL,
                        "Synthetic superheavy element."),
                element("Fl", "Flerovium", 114, Category.POST_TRANSITION_METAL,
                        "Synthetic superheavy element."),
                element("Mc", "Moscovium", 115, Category.POST_TRANSITION_METAL,
                        "Synthetic superheavy element."),
                element("Lv", "Livermorium", 116, Category.POST_TRANSITION_METAL,
                        "Synthetic superheavy element."),
                element("Ts", "Tennessine", 117, Category.HALOGEN,
                        "Synthetic superheavy element."),
                element("Og", "Oganesson", 118, Category.NOBLE_GAS,
                        "Synthetic superheavy element.")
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
        return new Element(symbol, name, number, category, materialFor(symbol, category), hint);
    }

    private static @NotNull Material materialFor(@NotNull String symbol,
                                                 @NotNull Category category) {
        switch (symbol) {
            case "H", "He", "N", "O", "F", "Ne", "Cl", "Ar", "Kr", "Xe", "Rn", "At":
                return Material.GLASS_BOTTLE;
            case "Br", "Hg":
                return Material.HONEY_BOTTLE;
            case "C":
                return Material.COAL;
            case "Si":
                return Material.QUARTZ;
            case "P", "As", "S":
                return Material.GUNPOWDER;
            case "Se", "Te", "I":
                return Material.GLOWSTONE_DUST;
            case "B", "Ge", "Sb":
                return Material.FLINT;
            case "Ru", "Rh", "Pd", "Ag", "Re", "Os", "Ir", "Pt", "Au":
                return Material.GOLD_INGOT;
            case "Tc", "Pm", "Po", "Fr", "Ra",
                 "Ac", "Th", "Pa", "U", "Np", "Pu", "Am", "Cm", "Bk", "Cf",
                 "Es", "Fm", "Md", "No", "Lr",
                 "Rf", "Db", "Sg", "Bh", "Hs", "Mt", "Ds", "Rg", "Cn",
                 "Nh", "Fl", "Mc", "Lv", "Ts", "Og":
                return Material.GUNPOWDER;
            default:
                return switch (category) {
                    case LANTHANIDE -> Material.AMETHYST_SHARD;
                    case TRANSITION_METAL -> Material.IRON_INGOT;
                    default -> Material.IRON_NUGGET;
                };
        }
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
     * @return the atomic number, 1 to 118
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
     * @return every element, sorted by atomic number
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

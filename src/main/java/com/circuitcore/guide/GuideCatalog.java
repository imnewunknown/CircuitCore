package com.circuitcore.guide;

import com.circuitcore.item.ItemKey;

import java.util.ArrayList;
import java.util.List;

/**
 * Static item lists shown by the in-game guide.
 *
 * <p>Keeping the ids in one place lets a unit test verify that every guided item really
 * exists in {@link ItemKey#CATALOG}, so a renamed item cannot silently drop out of the
 * guide.</p>
 */
public final class GuideCatalog {

    /** Production order of the PCB chain, from raw copper to the master board. */
    public static final List<String> CHAIN = List.of(
            "copper_plate", "copper_wire", "gold_foil", "plastic_pellet",
            "silicon_chunk", "fiberglass_sheet", "blank_pcb", "copper_clad_board",
            "etchant", "etched_board", "basic_circuit_board",
            "advanced_circuit_board", "master_circuit_board", "lithium_crystal");

    /** T3 to T6 components and sub-assemblies. */
    public static final List<String> COMPONENTS = List.of(
            "resistor", "capacitor", "transistor", "ic_chip",
            "cpu_mk1", "cpu_mk2", "cpu_mk3", "gpu_mk1", "gpu_mk2",
            "ram_4gb", "ram_16gb", "ram_64gb", "ssd_256", "ssd_1tb", "ssd_4tb",
            "motherboard", "server_motherboard", "psu_300w", "psu_750w",
            "lcd_panel", "oled_panel", "li_cell", "battery_pack",
            "cooling_fan", "chassis", "compact_chassis", "keyboard", "mouse",
            "camera_module", "motion_sensor", "wifi_module", "motor", "ai_core",
            "machine_upgrade", "portable_battery", "energy_monitor", "signal_panel",
            "security_card", "industrial_backpack",
            "digital_coin", "dna_sample",
            "robot_module_farming", "robot_module_woodcutting", "robot_module_mining",
            "robot_module_sorting");

    /** Finished devices, portable and placeable. */
    public static final List<String> DEVICES = List.of(
            "monitor", "tv", "desktop_pc", "laptop", "smartphone",
            "tablet", "smartwatch", "server", "router", "console",
            "portable_charger", "planned_block", "flying_carpet");

    /** Copper, titanium and iridium tools and armour, plus the Python Sword. */
    public static final List<String> GEAR = gearList();

    private static List<String> gearList() {
        List<String> ids = new ArrayList<>(ItemKey.GEAR.stream().map(ItemKey::id).toList());
        ids.addAll(List.of(
                ItemKey.PYTHON_SWORD.id(), ItemKey.JAVA_BLADE.id(),
                ItemKey.CSHARP_SABER.id(), ItemKey.CPP_CLEAVER.id(),
                ItemKey.ASSEMBLY_AXE.id(), ItemKey.RUST_PICKAXE.id(),
                ItemKey.JAVASCRIPT_SHOVEL.id(), ItemKey.KOTLIN_HOE.id(),
                ItemKey.CYBER_HELMET.id(), ItemKey.CYBER_CHESTPLATE.id(),
                ItemKey.CYBER_LEGGINGS.id(), ItemKey.CYBER_BOOTS.id(),
                ItemKey.SERVO_HELMET.id(), ItemKey.SERVO_CHESTPLATE.id(),
                ItemKey.SERVO_LEGGINGS.id(), ItemKey.SERVO_BOOTS.id()));
        return List.copyOf(ids);
    }

    private GuideCatalog() {
    }
}

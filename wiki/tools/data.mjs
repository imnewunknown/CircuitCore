export const VERSION = "0.5.0";
export const REPO = "https://github.com/imnewunknown/CircuitCore";

export const TIERS = [
  { t: 0, name: "Basics", blurb: "Survival basics: iron, redstone and the first hand-drawn wire." },
  { t: 1, name: "Power", blurb: "Refined metals, copper cables and the first generators." },
  { t: 2, name: "PCB", blurb: "The circuit-board chain, 3D printing and the Solder Station." },
  { t: 3, name: "Electronics", blurb: "Components, advanced boards, CPU/GPU and the Assembler." },
  { t: 4, name: "Devices", blurb: "PCs, phones, servers and large energy storage." },
  { t: 5, name: "Automation", blurb: "Planned for a future milestone: automation and remote control." },
  { t: 6, name: "AI", blurb: "The AI Core and the robotics milestone." }
];

export const CATEGORIES = [
  { id: "material", name: "Refined materials", blurb: "Ore and sand processed into plates, wire, silicon, plastic and more." },
  { id: "board", name: "Circuit boards", blurb: "From a blank board to master boards used in T4 hardware." },
  { id: "component", name: "Components", blurb: "Electronic parts and hardware used to assemble finished devices." },
  { id: "device", name: "Devices", blurb: "Placeable and portable hardware with read-only information panels." },
  { id: "machine", name: "Machines", blurb: "The crafting-table machines that run the production chain." },
  { id: "energy", name: "Energy & cables", blurb: "Generators, storage and the cables that link them." }
];

// [id, tier, name, category]
export const ITEMS = [
  ["copper_plate", 1, "Copper Plate", "material"],
  ["gold_foil", 1, "Gold Foil", "material"],
  ["copper_wire", 1, "Copper Wire", "material"],
  ["silicon_chunk", 1, "Silicon Chunk", "material"],
  ["plastic_pellet", 1, "Plastic Pellet", "material"],
  ["fiberglass_sheet", 1, "Fiberglass Sheet", "material"],
  ["lithium_crystal", 1, "Lithium Crystal", "material"],
  ["etchant", 1, "Etchant", "material"],

  ["blank_pcb", 2, "Blank PCB", "board"],
  ["copper_clad_board", 2, "Copper-Clad Board", "board"],
  ["etched_board", 2, "Etched Board", "board"],
  ["basic_circuit_board", 2, "Basic Circuit Board", "board"],
  ["advanced_circuit_board", 3, "Advanced Circuit Board", "board"],
  ["master_circuit_board", 4, "Master Circuit Board", "board"],

  ["resistor", 3, "Resistor", "component"],
  ["capacitor", 3, "Capacitor", "component"],
  ["transistor", 3, "Transistor", "component"],
  ["ic_chip", 3, "Integrated Circuit", "component"],
  ["cpu_mk1", 3, "CPU Mk I", "component"],
  ["cpu_mk2", 4, "CPU Mk II", "component"],
  ["cpu_mk3", 4, "CPU Mk III", "component"],
  ["gpu_mk1", 3, "GPU Mk I", "component"],
  ["gpu_mk2", 4, "GPU Mk II", "component"],
  ["ram_4gb", 3, "RAM 4GB", "component"],
  ["ram_16gb", 3, "RAM 16GB", "component"],
  ["ram_64gb", 4, "RAM 64GB", "component"],
  ["ssd_256", 3, "SSD 256GB", "component"],
  ["ssd_1tb", 4, "SSD 1TB", "component"],
  ["ssd_4tb", 4, "SSD 4TB", "component"],
  ["motherboard", 4, "Motherboard", "component"],
  ["server_motherboard", 4, "Server Motherboard", "component"],
  ["psu_300w", 3, "PSU 300W", "component"],
  ["psu_750w", 4, "PSU 750W", "component"],
  ["lcd_panel", 3, "LCD Panel", "component"],
  ["oled_panel", 3, "OLED Panel", "component"],
  ["li_cell", 3, "Lithium Cell", "component"],
  ["battery_pack", 3, "Battery Pack", "component"],
  ["cooling_fan", 3, "Cooling Fan", "component"],
  ["chassis", 3, "Chassis", "component"],
  ["compact_chassis", 3, "Compact Chassis", "component"],
  ["keyboard", 3, "Keyboard", "component"],
  ["mouse", 3, "Mouse", "component"],
  ["camera_module", 3, "Camera Module", "component"],
  ["motion_sensor", 3, "Motion Sensor", "component"],
  ["wifi_module", 3, "Wi-Fi Module", "component"],
  ["motor", 3, "Motor", "component"],
  ["ai_core", 6, "AI Core", "component"],

  ["monitor", 4, "Monitor", "device"],
  ["tv", 4, "TV", "device"],
  ["desktop_pc", 4, "Desktop PC", "device"],
  ["laptop", 4, "Laptop", "device"],
  ["smartphone", 4, "Smartphone", "device"],
  ["tablet", 4, "Tablet", "device"],
  ["smartwatch", 4, "Smartwatch", "device"],
  ["server", 4, "Server", "device"],
  ["router", 4, "Router", "device"],
  ["console", 4, "Game Console", "device"],

  ["research_table", 0, "Research Table", "machine"],
  ["compressor", 1, "Compressor", "machine"],
  ["smelter", 1, "Smelter", "machine"],
  ["wire_drawer", 2, "Wire Drawer", "machine"],
  ["pcb_etcher", 2, "PCB Etcher", "machine"],
  ["solder_station", 2, "Solder Station", "machine"],
  ["printer_3d", 2, "3D Printer", "machine"],
  ["assembler", 3, "Assembler", "machine"],
  ["charger", 2, "Charger", "machine"],

  ["hand_crank", 1, "Hand Crank", "energy"],
  ["coal_generator", 1, "Coal Generator", "energy"],
  ["solar_mk1", 1, "Solar Panel Mk I", "energy"],
  ["solar_mk2", 2, "Solar Panel Mk II", "energy"],
  ["solar_mk3", 3, "Solar Panel Mk III", "energy"],
  ["wind_turbine", 3, "Wind Turbine", "energy"],
  ["cable_copper", 1, "Copper Cable", "energy"],
  ["cable_iron", 2, "Iron Cable", "energy"],
  ["cable_gold", 3, "Gold Cable", "energy"],
  ["cable_diamond", 3, "Diamond Cable", "energy"],
  ["battery_bank", 2, "Battery Bank", "energy"],
  ["battery_bank_large", 4, "Large Battery Bank", "energy"],
  ["reactor", 4, "Reactor", "energy"]
];

export const VANILLA = {
  copper_ingot: "Copper Ingot",
  gold_ingot: "Gold Ingot",
  sand: "Sand",
  coal: "Coal",
  charcoal: "Charcoal",
  coal_block: "Block of Coal",
  quartz: "Nether Quartz",
  amethyst_shard: "Amethyst Shard",
  redstone: "Redstone Dust",
  iron_ingot: "Iron Ingot",
  diamond: "Diamond",
  glass: "Glass",
  water_bottle: "Water Bottle",
  piston: "Piston",
  blast_furnace: "Blast Furnace",
  cauldron: "Cauldron",
  smithing_table: "Smithing Table",
  loom: "Loom"
};

// kind: processor | generator | battery | cable | device | other
export const MACHINES = [
  {
    id: "research_table", name: "Research Table", tier: 0, kind: "other",
    block: "Enchanting Table", buffer: 0, slotsIn: 0, slotsOut: 0,
    role: "Reserved for the M6 research tree. It has no panel or function in 0.5 yet."
  },
  {
    id: "compressor", name: "Compressor", tier: 1, kind: "processor",
    block: "Stonecutter", buffer: 1000, slotsIn: 3, slotsOut: 3,
    role: "Refines copper and gold, then laminates blank PCBs into copper-clad boards."
  },
  {
    id: "smelter", name: "Smelter", tier: 1, kind: "processor",
    block: "Blast Furnace", buffer: 1200, slotsIn: 3, slotsOut: 3,
    role: "Produces silicon, plastic pellets and lithium crystals."
  },
  {
    id: "wire_drawer", name: "Wire Drawer", tier: 2, kind: "processor",
    block: "Grindstone", buffer: 800, slotsIn: 2, slotsOut: 4,
    role: "Draws one copper plate into four copper wires."
  },
  {
    id: "pcb_etcher", name: "PCB Etcher", tier: 2, kind: "processor",
    block: "Cauldron", buffer: 1000, slotsIn: 2, slotsOut: 2,
    role: "Etches copper-clad boards with etchant."
  },
  {
    id: "solder_station", name: "Solder Station", tier: 2, kind: "processor",
    block: "Smithing Table", buffer: 2000, slotsIn: 9, slotsOut: 2,
    role: "Solders boards, passives, ICs, CPUs, RAM, SSDs and peripherals."
  },
  {
    id: "printer_3d", name: "3D Printer", tier: 2, kind: "processor",
    block: "Loom", buffer: 1500, slotsIn: 3, slotsOut: 3,
    role: "Prints fiberglass sheets and blank PCBs."
  },
  {
    id: "assembler", name: "Assembler", tier: 3, kind: "processor",
    block: "Crafting Table", buffer: 5000, slotsIn: 12, slotsOut: 1,
    role: "Builds T4 components, finished devices and the AI Core."
  },
  {
    id: "charger", name: "Charger", tier: 2, kind: "processor",
    block: "Respawn Anchor", buffer: 2000, slotsIn: 1, slotsOut: 1,
    role: "Registered for portable battery charging; the logic arrives with M6."
  },

  {
    id: "monitor", name: "Monitor", tier: 4, kind: "device",
    block: "Observer", buffer: 2000, slotsIn: 0, slotsOut: 0, draw: 2,
    role: "Placeable panel with server, factory and energy overview."
  },
  {
    id: "tv", name: "TV", tier: 4, kind: "device",
    block: "Black Concrete", buffer: 4000, slotsIn: 0, slotsOut: 0, draw: 4,
    role: "Large placeable status display."
  },
  {
    id: "desktop_pc", name: "Desktop PC", tier: 4, kind: "device",
    block: "Chiseled Quartz Block", buffer: 10000, slotsIn: 0, slotsOut: 0, draw: 20,
    role: "Placeable workstation with factory and network overview."
  },
  {
    id: "laptop", name: "Laptop", tier: 4, kind: "device",
    block: "Portable item", buffer: 0, slotsIn: 0, slotsOut: 0, draw: 0,
    role: "Portable device: right-click from the inventory to open the panel."
  },
  {
    id: "smartphone", name: "Smartphone", tier: 4, kind: "device",
    block: "Portable item", buffer: 0, slotsIn: 0, slotsOut: 0, draw: 0,
    role: "Portable device: opens the same read-only panel from the hand."
  },
  {
    id: "tablet", name: "Tablet", tier: 4, kind: "device",
    block: "Portable item", buffer: 0, slotsIn: 0, slotsOut: 0, draw: 0,
    role: "Portable device with a larger panel view."
  },
  {
    id: "smartwatch", name: "Smartwatch", tier: 4, kind: "device",
    block: "Portable item", buffer: 0, slotsIn: 0, slotsOut: 0, draw: 0,
    role: "Portable device: opens the read-only information panel."
  },
  {
    id: "server", name: "Server", tier: 4, kind: "device",
    block: "Iron Block", buffer: 20000, slotsIn: 0, slotsOut: 0, draw: 100,
    role: "Placeable infrastructure overview; the highest idle draw."
  },
  {
    id: "router", name: "Router", tier: 4, kind: "device",
    block: "Sculk Sensor", buffer: 3000, slotsIn: 0, slotsOut: 0, draw: 5,
    role: "Placeable network overview with a low idle draw."
  },
  {
    id: "console", name: "Game Console", tier: 4, kind: "device",
    block: "Note Block", buffer: 5000, slotsIn: 0, slotsOut: 0, draw: 10,
    role: "Placeable status panel."
  },

  {
    id: "hand_crank", name: "Hand Crank", tier: 1, kind: "generator",
    block: "Lever", buffer: 64, slotsIn: 0, slotsOut: 0, output: 0,
    role: "Manual generator: right-click with the crank to add 8 CE to its buffer."
  },
  {
    id: "coal_generator", name: "Coal Generator", tier: 1, kind: "generator",
    block: "Furnace", buffer: 4000, slotsIn: 1, slotsOut: 0, output: 20,
    role: "Burns coal, charcoal and coal blocks. Shift-right-click to insert fuel."
  },
  {
    id: "solar_mk1", name: "Solar Panel Mk I", tier: 1, kind: "generator",
    block: "Daylight Detector", buffer: 1000, slotsIn: 0, slotsOut: 0, output: 10,
    role: "Daylight and open sky required; storm output is halved."
  },
  {
    id: "solar_mk2", name: "Solar Panel Mk II", tier: 2, kind: "generator",
    block: "Daylight Detector", buffer: 2500, slotsIn: 0, slotsOut: 0, output: 25,
    role: "Daylight and open sky required; storm output is halved."
  },
  {
    id: "solar_mk3", name: "Solar Panel Mk III", tier: 3, kind: "generator",
    block: "Daylight Detector", buffer: 6000, slotsIn: 0, slotsOut: 0, output: 60,
    role: "Daylight and open sky required; storm output is halved."
  },
  {
    id: "wind_turbine", name: "Wind Turbine", tier: 3, kind: "generator",
    block: "Lightning Rod", buffer: 3000, slotsIn: 0, slotsOut: 0, output: 15,
    role: "Needs open sky and works at night; output doubles during storms."
  },
  {
    id: "reactor", name: "Reactor", tier: 4, kind: "generator",
    block: "Conduit", buffer: 50000, slotsIn: 1, slotsOut: 0, output: 500,
    role: "T4 power source. Its production rules are not enabled in 0.5."
  },

  {
    id: "cable_copper", name: "Copper Cable", tier: 1, kind: "cable",
    block: "Copper Block", buffer: 0, slotsIn: 0, slotsOut: 0, throughput: 128,
    role: "Cheapest transfer tier. A network never runs faster than its weakest cable."
  },
  {
    id: "cable_iron", name: "Iron Cable", tier: 2, kind: "cable",
    block: "Copper Block", buffer: 0, slotsIn: 0, slotsOut: 0, throughput: 512,
    role: "Four times the throughput of copper."
  },
  {
    id: "cable_gold", name: "Gold Cable", tier: 3, kind: "cable",
    block: "Copper Block", buffer: 0, slotsIn: 0, slotsOut: 0, throughput: 2048,
    role: "High-throughput tier for bigger factories."
  },
  {
    id: "cable_diamond", name: "Diamond Cable", tier: 3, kind: "cable",
    block: "Copper Block", buffer: 0, slotsIn: 0, slotsOut: 0, throughput: 8192,
    role: "The fastest cable in CircuitCore."
  },

  {
    id: "battery_bank", name: "Battery Bank", tier: 2, kind: "battery",
    block: "Lodestone", buffer: 100000, slotsIn: 0, slotsOut: 0,
    role: "Stores up to 100,000 CE of surplus energy for later."
  },
  {
    id: "battery_bank_large", name: "Large Battery Bank", tier: 4, kind: "battery",
    block: "Lodestone", buffer: 500000, slotsIn: 0, slotsOut: 0,
    role: "Stores up to 500,000 CE for large factories."
  }
];

// id, machine, inputs [[item, amount]], output [item, amount], CE, ticks
export const RECIPES = [
  ["copper_plate", "compressor", [["copper_ingot", 1]], ["copper_plate", 1], 10, 40],
  ["gold_foil", "compressor", [["gold_ingot", 1]], ["gold_foil", 2], 20, 60],
  ["copper_clad_board", "compressor", [["blank_pcb", 1], ["copper_plate", 2]], ["copper_clad_board", 1], 40, 100],

  ["copper_wire", "wire_drawer", [["copper_plate", 1]], ["copper_wire", 4], 5, 20],

  ["silicon_from_sand", "smelter", [["sand", 2], ["coal", 1]], ["silicon_chunk", 1], 15, 60],
  ["silicon_from_quartz", "smelter", [["quartz", 1], ["coal", 1]], ["silicon_chunk", 1], 15, 60],
  ["plastic_pellet", "smelter", [["coal", 2]], ["plastic_pellet", 1], 10, 40],
  ["lithium_crystal", "smelter", [["amethyst_shard", 1], ["redstone", 1]], ["lithium_crystal", 1], 30, 60],

  ["fiberglass_sheet", "printer_3d", [["sand", 2], ["plastic_pellet", 1]], ["fiberglass_sheet", 1], 25, 80],
  ["blank_pcb", "printer_3d", [["fiberglass_sheet", 2], ["plastic_pellet", 1]], ["blank_pcb", 1], 40, 100],

  ["etchant", "solder_station", [["water_bottle", 1], ["redstone", 1]], ["etchant", 1], 5, 40],
  ["basic_circuit_board", "solder_station", [["etched_board", 1], ["copper_wire", 4], ["redstone", 1]], ["basic_circuit_board", 1], 30, 80],
  ["advanced_circuit_board", "solder_station", [["basic_circuit_board", 1], ["gold_foil", 1], ["silicon_chunk", 1], ["ic_chip", 1]], ["advanced_circuit_board", 1], 80, 140],
  ["master_circuit_board", "solder_station", [["advanced_circuit_board", 2], ["silicon_chunk", 2], ["quartz", 1], ["gold_foil", 1]], ["master_circuit_board", 1], 150, 200],
  ["resistor", "solder_station", [["copper_wire", 1], ["coal", 1]], ["resistor", 2], 10, 40],
  ["capacitor", "solder_station", [["copper_wire", 1], ["plastic_pellet", 1]], ["capacitor", 2], 10, 40],
  ["transistor", "solder_station", [["silicon_chunk", 1], ["gold_foil", 1], ["copper_wire", 1]], ["transistor", 1], 25, 80],
  ["ic_chip", "solder_station", [["basic_circuit_board", 1], ["silicon_chunk", 1], ["gold_foil", 1]], ["ic_chip", 1], 40, 100],
  ["cpu_mk1", "solder_station", [["advanced_circuit_board", 1], ["ic_chip", 4], ["silicon_chunk", 2], ["gold_foil", 1]], ["cpu_mk1", 1], 120, 200],
  ["gpu_mk1", "solder_station", [["advanced_circuit_board", 1], ["ic_chip", 6], ["silicon_chunk", 2], ["cooling_fan", 1]], ["gpu_mk1", 1], 150, 240],
  ["ram_4gb", "solder_station", [["basic_circuit_board", 1], ["ic_chip", 4], ["silicon_chunk", 1]], ["ram_4gb", 1], 60, 120],
  ["ram_16gb", "solder_station", [["advanced_circuit_board", 1], ["ic_chip", 8], ["silicon_chunk", 2]], ["ram_16gb", 1], 100, 160],
  ["ssd_256", "solder_station", [["advanced_circuit_board", 1], ["silicon_chunk", 2], ["plastic_pellet", 2], ["iron_ingot", 1]], ["ssd_256", 1], 90, 160],
  ["psu_300w", "solder_station", [["iron_ingot", 2], ["copper_wire", 4], ["capacitor", 2], ["redstone", 1], ["basic_circuit_board", 1]], ["psu_300w", 1], 80, 160],
  ["li_cell", "solder_station", [["lithium_crystal", 1], ["copper_wire", 2], ["plastic_pellet", 1]], ["li_cell", 1], 40, 80],
  ["keyboard", "solder_station", [["plastic_pellet", 4], ["basic_circuit_board", 1], ["copper_wire", 1], ["redstone", 1]], ["keyboard", 1], 45, 100],
  ["mouse", "solder_station", [["plastic_pellet", 2], ["basic_circuit_board", 1], ["redstone", 1]], ["mouse", 1], 25, 60],
  ["camera_module", "solder_station", [["glass", 1], ["silicon_chunk", 1], ["basic_circuit_board", 1], ["copper_wire", 1]], ["camera_module", 1], 50, 100],
  ["motion_sensor", "solder_station", [["silicon_chunk", 1], ["basic_circuit_board", 1], ["redstone", 1], ["copper_wire", 1]], ["motion_sensor", 1], 40, 80],
  ["wifi_module", "solder_station", [["advanced_circuit_board", 1], ["copper_wire", 2], ["gold_foil", 1]], ["wifi_module", 1], 60, 120],
  ["motor", "solder_station", [["iron_ingot", 1], ["copper_wire", 6], ["redstone", 1], ["silicon_chunk", 1]], ["motor", 1], 55, 100],

  ["etched_board", "pcb_etcher", [["copper_clad_board", 1], ["etchant", 1]], ["etched_board", 1], 50, 100],

  ["lcd_panel", "assembler", [["glass", 4], ["plastic_pellet", 2], ["silicon_chunk", 1], ["basic_circuit_board", 1]], ["lcd_panel", 1], 70, 140],
  ["oled_panel", "assembler", [["lcd_panel", 1], ["advanced_circuit_board", 1], ["gold_foil", 1]], ["oled_panel", 1], 130, 180],
  ["battery_pack", "assembler", [["li_cell", 4], ["plastic_pellet", 1], ["copper_plate", 1]], ["battery_pack", 1], 90, 160],
  ["cooling_fan", "assembler", [["motor", 1], ["plastic_pellet", 4], ["copper_wire", 1]], ["cooling_fan", 1], 30, 80],
  ["chassis", "assembler", [["iron_ingot", 4], ["plastic_pellet", 2], ["copper_wire", 4]], ["chassis", 1], 60, 120],
  ["compact_chassis", "assembler", [["iron_ingot", 2], ["plastic_pellet", 2], ["copper_wire", 2]], ["compact_chassis", 1], 45, 100],
  ["cpu_mk2", "assembler", [["cpu_mk1", 1], ["master_circuit_board", 1], ["ic_chip", 2], ["silicon_chunk", 1]], ["cpu_mk2", 1], 200, 300],
  ["cpu_mk3", "assembler", [["cpu_mk2", 2], ["master_circuit_board", 2], ["ic_chip", 4], ["diamond", 1]], ["cpu_mk3", 1], 400, 500],
  ["gpu_mk2", "assembler", [["gpu_mk1", 1], ["master_circuit_board", 1], ["ic_chip", 4], ["gold_foil", 1]], ["gpu_mk2", 1], 300, 360],
  ["ram_64gb", "assembler", [["master_circuit_board", 1], ["ic_chip", 16], ["silicon_chunk", 4]], ["ram_64gb", 1], 180, 240],
  ["ssd_1tb", "assembler", [["ssd_256", 1], ["silicon_chunk", 2], ["advanced_circuit_board", 1]], ["ssd_1tb", 1], 150, 200],
  ["ssd_4tb", "assembler", [["ssd_1tb", 2], ["master_circuit_board", 1], ["silicon_chunk", 4]], ["ssd_4tb", 1], 250, 300],
  ["motherboard", "assembler", [["master_circuit_board", 1], ["ic_chip", 8], ["copper_wire", 4], ["gold_foil", 2], ["plastic_pellet", 1]], ["motherboard", 1], 350, 400],
  ["server_motherboard", "assembler", [["motherboard", 2], ["ic_chip", 4], ["gold_foil", 2]], ["server_motherboard", 1], 500, 600],
  ["psu_750w", "assembler", [["psu_300w", 1], ["advanced_circuit_board", 1], ["copper_wire", 4], ["capacitor", 2], ["gold_foil", 2]], ["psu_750w", 1], 180, 240],
  ["monitor", "assembler", [["lcd_panel", 1], ["chassis", 1], ["psu_300w", 1], ["basic_circuit_board", 1], ["copper_wire", 2]], ["monitor", 1], 200, 360],
  ["tv", "assembler", [["lcd_panel", 3], ["chassis", 1], ["psu_300w", 1], ["advanced_circuit_board", 1], ["wifi_module", 1]], ["tv", 1], 320, 500],
  ["desktop_pc", "assembler", [["motherboard", 1], ["cpu_mk2", 1], ["gpu_mk1", 1], ["ram_16gb", 2], ["ssd_1tb", 1], ["psu_750w", 1], ["chassis", 1], ["cooling_fan", 1], ["keyboard", 1], ["mouse", 1]], ["desktop_pc", 1], 600, 800],
  ["laptop", "assembler", [["motherboard", 1], ["cpu_mk1", 1], ["ram_4gb", 2], ["ssd_256", 1], ["oled_panel", 1], ["battery_pack", 1], ["keyboard", 1], ["compact_chassis", 1], ["cooling_fan", 1], ["wifi_module", 1]], ["laptop", 1], 450, 700],
  ["smartphone", "assembler", [["cpu_mk1", 1], ["gpu_mk1", 1], ["ram_4gb", 1], ["oled_panel", 1], ["battery_pack", 1], ["camera_module", 1], ["wifi_module", 1], ["compact_chassis", 1], ["basic_circuit_board", 1]], ["smartphone", 1], 400, 600],
  ["tablet", "assembler", [["cpu_mk1", 1], ["gpu_mk1", 1], ["ram_4gb", 1], ["oled_panel", 2], ["battery_pack", 1], ["wifi_module", 1], ["compact_chassis", 1], ["camera_module", 1]], ["tablet", 1], 380, 560],
  ["smartwatch", "assembler", [["cpu_mk1", 1], ["ram_4gb", 1], ["lcd_panel", 1], ["li_cell", 2], ["motion_sensor", 1], ["wifi_module", 1], ["compact_chassis", 1]], ["smartwatch", 1], 250, 400],
  ["server", "assembler", [["server_motherboard", 1], ["cpu_mk2", 2], ["ram_16gb", 4], ["ssd_1tb", 4], ["psu_750w", 2], ["cooling_fan", 2], ["chassis", 2], ["wifi_module", 1]], ["server", 1], 900, 1200],
  ["router", "assembler", [["advanced_circuit_board", 1], ["wifi_module", 2], ["copper_wire", 4], ["psu_300w", 1], ["compact_chassis", 1]], ["router", 1], 220, 360],
  ["console", "assembler", [["cpu_mk1", 1], ["gpu_mk1", 1], ["ram_4gb", 1], ["ssd_256", 1], ["psu_300w", 1], ["compact_chassis", 1], ["keyboard", 1]], ["console", 1], 300, 500],
  ["ai_core", "assembler", [["master_circuit_board", 2], ["cpu_mk3", 1], ["gpu_mk2", 1], ["ram_64gb", 2], ["ssd_4tb", 1], ["motion_sensor", 4], ["camera_module", 2], ["server_motherboard", 1]], ["ai_core", 1], 2000, 2400]
];

export const CRAFTING = [
  {
    id: "copper_wire_manual", name: "Copper Wire (manual)", tier: 1,
    shapeless: [["mc:copper_ingot", 2]], output: ["copper_wire", 1],
    note: "Bootstrap recipe. The Wire Drawer turns one plate into four wire, so this is four times worse."
  },
  {
    id: "compressor", name: "Compressor", tier: 1,
    shape: ["IPI", "W.W", "IPI"],
    keys: { I: "mc:iron_ingot", P: "mc:piston", W: "copper_wire" },
    output: ["compressor", 1]
  },
  {
    id: "smelter", name: "Smelter", tier: 1,
    shape: ["IWI", "WFW", "IWI"],
    keys: { I: "mc:iron_ingot", W: "copper_wire", F: "mc:blast_furnace" },
    output: ["smelter", 1]
  },
  {
    id: "wire_drawer", name: "Wire Drawer", tier: 2,
    shape: ["IWI", ".R.", "IWI"],
    keys: { I: "mc:iron_ingot", W: "copper_wire", R: "mc:redstone" },
    output: ["wire_drawer", 1]
  },
  {
    id: "pcb_etcher", name: "PCB Etcher", tier: 2,
    shape: ["IWI", "ICI", "IWI"],
    keys: { I: "mc:iron_ingot", W: "copper_wire", C: "mc:cauldron" },
    output: ["pcb_etcher", 1]
  },
  {
    id: "solder_station", name: "Solder Station", tier: 2,
    shape: ["IWI", "ISI", "IRI"],
    keys: { I: "mc:iron_ingot", W: "copper_wire", S: "mc:smithing_table", R: "mc:redstone" },
    output: ["solder_station", 1]
  },
  {
    id: "printer_3d", name: "3D Printer", tier: 2,
    shape: ["IPI", "ILI", "IPI"],
    keys: { I: "mc:iron_ingot", P: "mc:piston", L: "mc:loom" },
    output: ["printer_3d", 1]
  },
  {
    id: "assembler", name: "Assembler", tier: 3,
    shape: ["IPI", "PMA", "IPI"],
    keys: { I: "mc:iron_ingot", P: "mc:piston", M: "motor", A: "advanced_circuit_board" },
    output: ["assembler", 1]
  },
  {
    id: "charger", name: "Charger", tier: 2,
    shape: ["IWI", "WLW", "IBI"],
    keys: { I: "mc:iron_ingot", W: "copper_wire", L: "li_cell", B: "basic_circuit_board" },
    output: ["charger", 1]
  }
];

export const FUELS = [
  ["Coal", 1600],
  ["Charcoal", 1600],
  ["Block of Coal", 16000]
];

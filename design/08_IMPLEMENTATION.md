# CircuitCore — Implementation Plan

## Stack
- Paper **1.21.4** (`io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT`, compileOnly)
- Java **21** (Gradle toolchain + foojay auto-download)
- Gradle **8.10.2** wrapper, Kotlin DSL
- Adventure / MiniMessage برای پیام‌ها
- PersistentDataContainer برای شناسه آیتم‌ها
- Gson (روی سرور Paper موجود است) برای ذخیره‌سازی JSON
- bStats در M6

## ساختار پکیج

```
com.circuitcore
├─ CircuitCore.java              main plugin
├─ api/                          ← API عمومی برای addonها
│  ├─ CircuitCoreAPI.java
│  ├─ energy/EnergyStorage.java  (interface)
│  └─ machine/Machine.java       (interface)
├─ core/
│  ├─ Registry.java              ثبت ماشین‌ها/آیتم‌ها
│  ├─ ConfigManager.java
│  └─ TickService.java           حلقه تیک انرژی/ماشین
├─ item/
│  ├─ ItemKey.java               (enum-ish id + tier)
│  ├─ ItemRegistry.java          ساخت ItemStack از id
│  └─ ItemBuilder.java           PDC + نام + lore
├─ energy/
│  ├─ EnergyNetwork.java         BFS + کش
│  ├─ CableTier.java
│  └─ EnergyStorageImpl.java
├─ machine/
│  ├─ MachineType.java           رکورد تعریف
│  ├─ MachineInstance.java       وضعیت ذخیره‌شده
│  ├─ MachineManager.java
│  ├─ MachineProcessor.java      اجرای رسپی‌های داخل ماشین
│  └─ impl/                      HandCrank, CoalGenerator, Crusher, ...
├─ recipe/
│  ├─ Ingredient.java            ورودی رسپی (آیتم سفارشی یا vanilla)
│  ├─ ProcessingRecipe.java      رسپی ماشین: ورودی، خروجی، CE، زمان
│  └─ RecipeRegistry.java        کاتالوگ زنجیره PCB
├─ device/
│  ├─ DeviceType.java
│  └─ impl/                      PcDevice, PhoneDevice, AiRobotDevice ...
├─ research/
│  ├─ ResearchTree.java
│  └─ ResearchNode.java
├─ listener/                     Place, Break, Interact, ChunkLoad/Unload
├─ storage/
│  └─ JsonStorage.java
├─ command/CircuitCoreCommand.java
└─ util/                         Text, LocationKey, Cooldown
```

## APIهای کلیدی

```java
public interface Machine {
    MachineType type();
    MachineInstance instance();
    void tick(TickContext ctx);   // هر 10 تیک
    boolean canRun();
    void onPlace(Player player);
    void onBreak(Player player);
}

public record MachineType(
    String id, String display, int tier,
    double maxEnergy, double energyPerTick,
    int inputSlots, int outputSlots,
    Material block, List<ItemKey> recipe
) {}

public interface EnergyStorage {
    double stored();
    double capacity();
    double insert(double ce, boolean simulate);
    double extract(double ce, boolean simulate);
}
```

## شبکه انرژی (v0.1)
- شبکه = مؤلفه‌ی همبندِ کابل‌ها (BFS، سقف 4096 بلاک)
- `dirty` روی place/break/chunk-load؛ محاسبه‌ی lazy در اولین تیک
- ترتیب توزیع: ماشین‌های فعال → شارژ باتری‌ها → تولیدکننده‌ها
- GUI ماشین نوار انرژی نشان می‌دهد (BossBar یا Inventory item)

## چرخه تیک
- یک task جهانی هر **10 تیک**
- فقط ماشین‌های chunk‌های load شده
- هر ماشین: `if (!canRun()) return;` سپس consume → progress → output
- پیشرفت ذخیره می‌شود (ضد کرش/ری‌استارت)

### پردازش رسپی (M4)
- اسلات‌ها: ورودی‌ها `0 … inputSlots-1`، خروجی‌ها از `inputSlots` به بعد
- تطبیق ورودی با backtracking روی اسلات‌ها؛ هر Ingredient باید در یک اسلات کامل باشد
- ورودی‌ها هنگام شروع کار مصرف می‌شوند؛ `recipeId` و `progress` ذخیره می‌شوند
- هزینه انرژی هر رسپی به‌صورت مجموع CE تقسیم بر تعداد تیک‌ها کسر می‌شود
- اگر اسلات خروجی پر باشد، کار در ۱۰۰٪ می‌ماند و آیتم تولید نمی‌شود

## آیتم‌ها و PDC
کلیدها: `cc:item` (id)، `cc:tier`، `cc:charge` (باتری‌ها)، `cc:owner`
همه آیتم‌ها از `ItemRegistry.create(id, amount)` ساخته می‌شوند — هیچ `new ItemStack` پراکنده.

## دستگاه‌ها (M5)
دستگاه‌های قابل‌نصب از همان فریم‌ورک `MachineType` استفاده می‌کنند تا place/break،
ذخیره‌سازی JSON و اتصال به شبکه انرژی رایگان به دست بیاید. `DeviceService` فقط مصرف
بی‌کار (idle draw) و لیست دستگاه‌های قابل‌حمل را اضافه می‌کند:
- PC / مانیتور / TV / سرور / روتر / کنسول → پنل Device با TPS، کارهای فعال، شبکه‌ها و CE
- لپ‌تاپ / گوشی / تبلت / ساعت → همان پنل از داخل اینونتوری (right-click)
- پنل فقط‌خواندنی است؛ `DeviceGuiListener` همه کلیک/درگ‌ها را لغو می‌کند
- دستگاه بدون شبکه پس از خالی شدن بافر «Offline» نشان داده می‌شود
- پهپاد/بازوی ربات/ربات AI → M6

## ذخیره‌سازی v0.1
`plugins/CircuitCore/machines/<world>.json`

```json
{"version":1,"machines":[{"id":"uuid","type":"crusher","x":10,"y":64,"z":-3,"energy":120.0,"progress":0.4,"fuel":0.0,"recipe":"copper_plate","inv":{}}]}
```

ذخیره: هر ۵ دقیقه (async) + onDisable. لود در ChunkLoad.

## دستورات و پرمیشن‌ها
| دستور | کار | پرمیشن |
|---|---|---|
| `/cc` , `/cc help` | راهنما | `circuitcore.use` (default true) |
| `/cc info` | نسخه/آمار | `circuitcore.use` |
| `/cc give <id> [n]` | گرفتن آیتم | `circuitcore.give` (op) |
| `/cc guide [item\|machine\|elements]` | راهنمای درون‌بازی | `circuitcore.guide` (default true) |
| `/cc guidebook` | دریافت دوباره کتاب راهنما | `circuitcore.guide` |
| `/cc workbench` | دریافت دوباره میز کار | `circuitcore.guide` |
| `/cc research` | باز کردن درخت تحقیق | `circuitcore.research` |
| `/cc reload` | ری‌لود کانفیگ | `circuitcore.admin` (op) |
| `/cc debug energy` | نمایش شبکه | `circuitcore.admin` |

## مایل‌استون‌ها

### M1 — اسکلت (۰.۵ روز) ✅
- Gradle wrapper، plugin.yml، main class، `/cc info|reload`
- CI سبز + artifact
- **معیار:** `gradlew build` → jar قابل نصب روی Paper 1.21.4

### M2 — آیتم‌ها + فریمورک ماشین ✅
- ItemRegistry/PDC، MachineType/Instance، place/break، JSON storage
- **معیار:** یک ماشین تستی بذار/بردار، ری‌استارت کن، وضعیت حفظ شود
- **وضعیت:** ۳۹ آیتم و ۲۱ نوع ماشین ثبت شد؛ آیتم‌ها PDC (`cc:item`/`cc:tier`)
  دارند، ماشین‌ها با `cc:item` روی بلاک ساخته می‌شوند و در
  `plugins/CircuitCore/machines/<world>.json` ذخیره می‌شوند. دستور
  `/cc debug machine` برای تست/ادمین اضافه شد. API عمومی (`api/`) با M3 می‌آید.

### M3 — انرژی ✅
- CE، دسته‌گردان، کابل، باتری، زغال‌سوز، GUI
- **معیار:** زغال‌سوز → کابل → باتری، عدد انرژی در GUI درست بالا برود
- **وضعیت:** شبکه BFS با کش و invalidate، چهار تیر کابل، زغال‌سوز/خورشیدی/بادی/دسته‌گردان،
  باتری، پنل خواندنی ماشین و `/cc debug energy` پیاده‌سازی شد. تست زنده: ۱۶۰۰ CE از
  زغال‌سوز به باتری رسید، سقف ۱۰۰٬۰۰۰ CE رعایت شد و قطع/وصل کابل شبکه را درست تغییر داد.

### M4 — زنجیره PCB ✅
- Compressor، Wire Drawer، Smelter، Etcher، Solder
- **معیار:** سنگ معدن → … → Basic Circuit Board با ماشین‌ها
- **وضعیت:** کاتالوگ رسپی (۱۳ رسپی) اضافه شد و هر ماشین ورودی را از اسلات‌ها
  برمی‌دارد، CE مصرف می‌کند و خروجی می‌دهد. پنل ماشین حالا اسلات ورودی/خروجی
  تعاملی دارد و کلیک‌ها دستی همگام می‌شوند. `recipeId` و پیشرفت در JSON ذخیره
  می‌شوند و کار نیمه‌تمام بعد از ری‌استارت ادامه پیدا می‌کند. شش رسپی کرفتینگ
  برای ماشین‌های M4 و یک رسپی دستی سیم برای شروع اضافه شد. تست زنده: شمش مس →
  ورق → سیم ۴تایی، زغال → پلاستیک، شن+پلاستیک → فایبرگلاس، PCB خام → مس‌اندود →
  اچ‌شده → برد مدار پایه، و شارژ ماشین در حال کار از شبکه کابل.

### M5 — قطعات + دستگاه‌ها ✅
- CPU/GPU/RAM/SSD/مادربرد/PSU/نمایشگر/باتری
- Assembler + دستگاه‌های اصلی
- **معیار:** PC کامل از صفر ساخته شود و کار کند
- **وضعیت:** ۳۹ آیتم قطعه/دستگاه، ۵۸ رسپی ماشینی و ۹ رسپی کرفتینگ اضافه شد.
  زنجیره Solder Station (قطعات T3 و بردهای پیشرفته/مستر) و Assembler (قطعات T4 و
  دستگاه‌ها) تست زنده شد: LCD، مانیتور، IC، برد پیشرفته و مصرف بی‌کار دستگاه.
  دستگاه‌های قابل‌نصب با راست‌کلیک پنل Device (TPS سرور، کارهای فعال، شبکه و CE)
  را باز می‌کنند؛ لپ‌تاپ/گوشی/تبلت/ساعت همان پنل را از دست باز می‌کنند. پنل
  فقط‌خواندنی است. شارژ باتری قابل‌حمل و Entityهای رباتیک به M6 موکول شدند.

### 0.6 — راهنمای درون‌بازی ✅
- کتاب راهنما در اولین ورود + پیام خوش‌آمد کلیک‌پذیر
- فصل‌ها: شروع سریع، ماشین‌ها، زنجیره PCB، قطعات، دستگاه‌ها، انرژی، دستورات
- صفحه ماشین از رسپی کرفتینگ زنده و رسپی‌های پردازش همان ماشین ساخته می‌شود
- صفحه آیتم ورودی‌ها، هزینه CE، زمان، خروجی و مصرف‌کننده‌ها را نشان می‌دهد
- `/cc guide <item|machine>` پرش مستقیم؛ پنل فقط‌خواندنی با لغو کلیک/درگ
- `GuideCatalogTest` وجود همه آیتم‌های راهنما را تضمین می‌کند
- **معیار:** بازیکن بدون خواندن README از صفر تا برد مدار و دستگاه را بسازد

### 0.7 — میز کار + دستگاه‌های کاربردی ✅
- رسپی‌ها از کرفتینگ‌تیبل وانیلا خارج و به **Circuit Workbench** منتقل شدند؛
  هیچ رسپی سفارشی با Bukkit ثبت نمی‌شود
- شبکه ۳×۳ در خود بلاک ذخیره می‌شود؛ بستن پنل، شکستن بلاک و ری‌استارت مواد را
  تکثیر یا حذف نمی‌کند. رسپی‌های shaped در هر جای شبکه و shapeless با هر ترتیب
  تطبیق می‌شوند (منطق `CraftingMatcher`)
- هر بازیکن در اولین ورود میز کار می‌گیرد؛ `/cc workbench` و `/cc guidebook`
  جایگزین آیتم‌های گم‌شده هستند
- تولتیپ SlimeFun-style برای همه آیتم‌ها: مصرف/تولید CE، بافر، اسلات‌ها،
  throughput کابل، برد و کارکرد دستگاه
- دستگاه‌ها ترمینال از راه دور شدند: **Remote Access** ماشین‌های داخل برد را
  فهرست می‌کند و پنل واقعی هر ماشین را باز می‌کند (ساعت ۱۶، مانیتور ۲۴،
  TV/گوشی ۳۲، PC/تبلت ۴۸، روتر/لپ‌تاپ ۶۴، سرور/کنسول global)
- دستگاه بدون برق **Offline** است؛ مصرف بی‌کار دستگاه‌ها کم شد
- Reactor مثل Coal Generator سوخت می‌سوزاند
- راست‌کلیک کتاب راهنما از هر دو دست و از داخل اینونتوری کار می‌کند و پنل در
  تیک بعد باز می‌شود تا با بسته‌شدن اینونتوری تداخل نکند
- رسپی‌های پردازش کمی سخت‌تر شدند (طلا، سیم، IC، سیلیکون و فویل بیشتر)

### 0.8 — جدول تناوبی ✅
- هر ۱۱۸ عنصر به‌صورت `ItemKey` تیر ۰ ثبت می‌شوند و از `Element` تولید می‌شوند تا
  فهرست آیتم‌ها و جدول تناوبی هرگز از هم جدا نشوند
- شناسه هر عنصر نام انگلیسی آن است (`uranium`، `oxygen`، `iridium`) و CMD آن
  `500 + عدد اتمی` است
- تولتیپ: نماد، عدد اتمی، دسته (فلز قلیایی، نافلز، گاز نجیب و…) و راهنمای کاربردی
- فصل **Elements** راهنما به ترتیب عدد اتمی؛ `/cc guide elements` و تکمیل خودکار
- `ElementCatalogTest` تعداد ۱۱۸، ترتیب عدد اتمی و یکتا بودن شناسه/نماد/CMD را
  تضمین می‌کند

### 0.9 — زنجیره شیمی ✅
- جدول تناوبی به **۲۵ عنصر معروف** محدود شد تا هر عنصر جای مشخصی در زنجیره داشته
  باشد: H, He, C, N, O, Na, Mg, Al, Si, P, S, Cl, Ca, Ti, Cr, Fe, Ni, Cu, Zn, Ag,
  Sn, W, Ir, Au, U
- ماشین **Chemical Extractor** (تیر ۲، ۳ ورودی/۳ خروجی) در میز کار ساخته می‌شود و
  هر ۲۵ عنصر را از سنگ معدن، آب، هوا و مواد معدنی تولید می‌کند
- **Air Canister** در Compressor از بطری شیشه‌ای + شمش آهن ساخته می‌شود؛ اکسیژن و
  نیتروژن از آن جدا می‌شوند
- عناصر به زنجیره برمی‌گردند: مس عنصری → ۲ صفحه مسی، طلا عنصری → ۲ فویل طلا،
  سیلیکون عنصری + زغال → ۲ تکه سیلیکون
- گیت سطح بالا: CPU Mk III به ایریدیم، AI Core به تنگستن + ایریدیم و Reactor به
  اورانیوم + تنگستن نیاز دارد
- `ElementCatalogTest` و `RecipeRegistryTest` تعداد ۲۵، وجود رسپی برای همه عناصر و
  حضور عناصر در قطعات سطح بالا را تضمین می‌کنند

### 0.10 — برچسب شناور و تنظیمات ✅
- `HologramService` بالای هر ماشین/دستگاه یک `TextDisplay` غیرذخیره‌شدنی می‌سازد:
  نام، `used / capacity CE` و وضعیت زنده (`Working 45%`، `Charging`، `Generating`،
  `Online`، `No power`)
- برچسب‌ها هر ۲۰ تیک (۱ ثانیه) به‌روز می‌شوند، با شکستن ماشین یا آنلود چانک حذف
  می‌شوند و با `settings.holograms` قابل خاموش‌کردن‌اند؛ اندازه متن با
  `settings.holograms.scale` (پیش‌فرض ۰.۵) و ارتفاع/برد دید هم قابل تنظیم است
- صفحه **Settings** راهنما (`/cc guide settings`) برای همه باز است: نرخ‌های زنده، کارت
  معرفی و کلید شخصی صدای راهنما را نشان می‌دهد؛ سوییچ سراسری هولوگرام و جزئیات
  ذخیره‌سازی/config فقط برای کارکنان دیده می‌شود
- فصل **Commands** به نوار پایین منتقل شد و **Back** یک ردیف بالاتر (اسلات ۴۰) رفت؛
  Close در ۴۵ و Settings در ۴۸ قرار گرفت
- جستجوی راهنما با `/cc guide search <text>` نتایج آیتم/ماشین را کلیک‌پذیر در چت نشان
  می‌دهد؛ Sneak + راست‌کلیک با کتاب راهنما صفحهٔ بلوک را باز می‌کند و روی کابل آمار زندهٔ
  شبکه را می‌دهد؛ ورودی‌های سفارشی صفحهٔ رسپی هم به صفحهٔ آیتم خودشان لینک شده‌اند
- `ResearchService` وضعیت تحقیق هر بازیکن را در PDC نگه می‌دارد؛ صفحه‌های تیر
  `settings.guide.research-min-tier` (پیش‌فرض ۳) و بالاتر قفل‌اند تا آیتم در
  **Research Table** اسکن شود (بدون مصرف آیتم) و صفحه بلافاصله باز شود
- `settings.energy.generator-multiplier` و `consumption-multiplier` خروجی تولیدکننده‌ها
  و هزینه رسپی/مصرف دستگاه‌ها را مقیاس می‌دهند
- تولید انرژی سخت‌تر شد: زغال‌سوز ۸ CE/t، خورشیدی ۱/۳/۸ CE/t، باد ۲ CE/t، راکتور
  ۱۵۰ CE/t و هر زغال ۸۰۰ CE؛ بافرها هم به همان نسبت کم شدند
- `GuiLayoutTest` اسلات‌های ناوبری راهنما را بررسی می‌کند
- ۱۳ رسپی جدید میز کار برای Research Table، دسته‌چرخ، زغال‌سوز، خورشیدی Mk I/II/III،
  توربین بادی، چهار سطح کابل و هر دو باتری‌بانک اضافه شد (مجموع ۲۴ رسپی) تا هیچ ماشینی
  به `/cc give` نیاز نداشته باشد
- خودِ میز کار هم اکنون در کرفتینگ‌تیبل وانیلا (۴ آهن، ۴ مس، ۱ میز ساخت) و داخل میز کار
  قابل ساخت است تا پیشرفت حتی با از دست رفتن همهٔ میزها از صفر شروع شود
- پرمیشن `circuitcore.settings` (پیش‌فرض `op`) فقط سوییچ‌های سراسری صفحه Settings را
  محافظت می‌کند؛ خطوط راهنما و تکمیل خودکار `give`/`reload`/`debug` برای کاربران بدون
  پرمیشن فیلتر می‌شوند
- کابل‌ها حالا Player Head با تکسچر واقعی سنگ معدن هستند تا اکسید نشوند و از شبکه حذف
  نشوند؛ کابل‌های قدیمی هنگام لود چانک به‌صورت خودکار تبدیل و تکسچر می‌شوند
- دکمه **Back** راهنما از تاریخچه بازدید خارج شد و حالا یک سطح بالا می‌رود: آیتم به فصل
  مربوطه، ماشین به فهرست ماشین‌ها و فصل‌ها به منوی اصلی (مثل SlimeFun)
- سه ست تجهیزات Copper/Titanium/Iridium (شمشیر، کلنگ، تبر، بیل، بیلچه و زره کامل) با
  بونوس حمله/سختی/جان و دوام پله‌ای در `GearItems` و رسپی‌های میز کار
- پنج رسپی فارم منابع (Stone، Gravel، Sand، Netherrack، Nether Quartz)؛ فصل جداگانه‌ای
  در راهنما ندارند و روی صفحهٔ ماشین‌های مربوطه دیده می‌شوند
- هشت ابزار تکنولوژی‌محور (Python Sword، Java Blade، C# Saber، C++ Cleaver، Assembly Axe،
  Rust Pickaxe، JavaScript Shovel، Kotlin Hoe) با آمار مستقل در `GearItems`
- دو ست زره تکنولوژی‌محور **Servo** (T3) و **Cyber** (T4) با سختی/مقاومت ضربه/جان و
  دوام پله‌ای در `GearItems`
- بیست **Finder** (Basic/Advanced) برای Stone/Coal/Copper/Iron/Quartz/Redstone/Lapis/Gold/
  Diamond/Emerald، سه سطح **Resource Generator** و **Cargo Hub** در `ResourceMachine` و
  `CargoService`؛ همه بدون اسلات ورودی و با مصرف CE کار می‌کنند. Basic منبع خودش را
  تضمین می‌کند، Advanced سریع‌تر است، دو آیتم در هر چرخه می‌دهد و سطح‌های پایین‌تر را هم
  رول می‌کند. Cargo Hub خروجی ماشین‌های شبکه را به صندوق‌های مجاور یا ۹ اسلات خودش منتقل
  می‌کند.
- کابل‌ها Player Head با تکسچر واقعی بلاک همان سنگ معدن (مس/آهن/طلا/دایموند) هستند؛
  تکسچر داخل پروفایل آیتم ذخیره می‌شود و Custom Model Data با شناسهٔ `1001` تا `1004`
  برای ریسورس‌پک روی آیکون آیتم تنظیم شده است.
- **Auto Farm** حذف شد؛ Finderها و Generatorها تولید منابع را پوشش می‌دهند.
- میدان پشتیبانی دستگاه‌ها در `DeviceService`: دستگاه برق‌دار به بازیکن‌های داخل برد
  Night Vision/Haste/Regeneration/Speed می‌دهد و دستگاه قابل‌حمل تا وقتی در دست است
  همان اثر را اعمال می‌کند

### M6 — اتوماسیون + AI + انتشار
- نوار نقاله، اسمبلر خودکار، پهپاد، ربات AI، پژوهش، مستندات، bStats
- **معیار:** انتشار روی Modrinth + Hangar

## تست
- JUnit 5 برای منطق خالص: انرژی، BFS، رسپی، research unlock
- چک‌لیست دستی هر M
- `gradlew test` در CI

## CI (`.github/workflows/build.yml`)
```yaml
name: build
on: [push, pull_request]
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with: { distribution: temurin, java-version: '21' }
      - uses: gradle/actions/setup-gradle@v4
      - run: ./gradlew build --no-daemon
      - uses: actions/upload-artifact@v4
        with: { name: CircuitCore, path: build/libs/*.jar }
```

## گیت‌هاب
1. ریپوی خالی بساز (بدون README)
2. `git init && git add -A && git commit -m "chore: scaffold"`
3. `git remote add origin <url>`
4. `git push -u origin main`

## پرامپت برای چت بعدی
```
Continue developing "CircuitCore", a Paper 1.21.4 Minecraft plugin
(Java 21, Gradle Kotlin DSL, MIT). Design docs are in:
E:\about_apps\plugin\design
Read 00_OVERVIEW.md and 08_IMPLEMENTATION.md first, then only the
files needed for the current task. M1 (scaffold) and M2 (items +
machine framework + JSON persistence) are done. Implement milestone
M3: the CE energy network, cables, batteries, generators (hand crank,
coal generator, solar) and the machine GUI. Follow the package
structure in 08_IMPLEMENTATION.md exactly.
```

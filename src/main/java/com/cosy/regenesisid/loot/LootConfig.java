package com.cosy.regenesisid.loot;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.items.IItemHandlerModifiable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * ================================================================================================
 *  CAŁY LOOT I GENEROWANIE DZBANKÓW STEROWANE Z TEJ JEDNEJ KLASY
 * ================================================================================================
 *
 *  Edytujesz tylko sekcje oznaczone "TU EDYTUJESZ" (na górze). Reszta pliku to mechanizm.
 *
 *  JAK DZIAŁA TABELA LOOTU
 *  Tabela to lista wpisów. Każdy wpis to:  przedmiot, SZANSA W %, ilość od-do.
 *  Każdy wpis jest losowany OSOBNO: wpis ze szansą 40 daje przedmiot w 40% przypadków,
 *  niezależnie od pozostałych. Ilość jest losowana z zakresu od-do.
 *
 *      item("minecraft:gold_nugget", 35, 1, 5)            -> 35% szans na 1-5 sztuk
 *      item("minecraft:dye", 4, 10, 2, 5)                 -> z uszkodzeniem/metą 4 (lapis), 10%, 2-5 sztuk
 *
 *  Nazwy przedmiotów to nazwy z gry (jak w komendzie /give), np. "minecraft:diamond" albo
 *  "regenesis:jade". Działa też z przedmiotami z innych modów.
 *
 *  OPCJE TABELI (dopisujesz po table(...)):
 *      .maxStacks(3)             maksymalnie tyle różnych przedmiotów naraz (0 = bez limitu)
 *      .guaranteeAtLeastOne()    jeśli nic nie wypadło, dostajesz jeden przedmiot (losowany według szans)
 *
 *  SKRZYNIE Z MINECRAFTA (dungeony, kopalnie, świątynie...):
 *      vanillaChest("minecraft:chests/simple_dungeon", Mode.ADD)       dokłada Twoje wpisy do oryginalnych
 *      vanillaChest("minecraft:chests/simple_dungeon", Mode.REPLACE)   zastępuje cały oryginalny loot Twoim
 *
 *  WŁASNE SKRZYNIE (np. tier 2 i 3 z Twoich dungeonów):
 *      Stwórz tabelę z własnym id (np. CHEST_TIER_2 poniżej), a w kodzie skrzynki wywołaj
 *      LootConfig.fill(LootConfig.CHEST_TIER_2, inwentarz, random)  albo  LootConfig.roll(id, random).
 * ================================================================================================
 */
public class LootConfig {

    // =========================================================================================
    //  TU EDYTUJESZ: ID tabel (dopisuj nowe, np. CHEST_TIER_4)
    // =========================================================================================
    public static final String POT = "pot";
    public static final String CHEST_TIER_2 = "chest_tier_2";
    public static final String CHEST_TIER_3 = "chest_tier_3";

    // =========================================================================================
    //  TU EDYTUJESZ: generowanie dzbanków w świecie
    // =========================================================================================
    // --- Jaskinie ---
    public static final int CAVE_ATTEMPTS_PER_CHUNK = 10;   // ile losowych kolumn sprawdzamy w chunku
    public static final double CAVE_POT_CHANCE = 7.0;       // szansa (w %) na dzbanek na znalezionej podłodze jaskini
    public static final int CAVE_CLUSTER_MAX = 2;           // do tylu dodatkowych dzbanków obok pierwszego (0 = pojedyncze)
    public static final int CAVE_MIN_Y = 5;                 // najniżej
    public static final int CAVE_MAX_Y = 62;                // najwyżej
    // --- Dungeony (pokoje ze spawnerem) ---
    public static final int DUNGEON_POTS_MIN = 1;           // minimalnie tyle dzbanków w pokoju
    public static final int DUNGEON_POTS_MAX = 4;           // maksymalnie tyle (0 i 0 = wyłącza dzbanki w dungeonach)
    public static final int DUNGEON_ROOM_RADIUS = 4;        // jak daleko od spawnera szukamy miejsc (pokoje mają 5-9 kratek)

    // Mapy muszą być zadeklarowane PRZED blokiem static {}
    private static final Map<String, Table> TABLES = new LinkedHashMap<>();
    private static final Map<String, Table> VANILLA_TABLES = new LinkedHashMap<>();

    // =========================================================================================
    //  TU EDYTUJESZ: tabele lootu
    // =========================================================================================
    static {
        // ---------------- DZBANKI ----------------
        table(POT).maxStacks(3).guaranteeAtLeastOne()
                .item("minecraft:gold_nugget", 25, 1, 2)
                // ... reszta Twoich wpisów bez zmian ...     .item("regenesis:", 4, 1, 1)  .item("minecraft:", 4, 1, 1)
                .item("regenesis:jade", 2, 1, 1)
                .item("regenesis:amethyst_shard", 4, 1, 1)
                .item("miencraft:air", 5, 1, 1)
                .item("miencraft:redstone", 9, 1, 7)
                .item("miencraft:coal", 10, 1, 3)
                .item("regenesis:copper_ingot", 4, 1, 1)

                .item("regenesis:necklace_brawler", 0.2, 1, 1)
                .item("regenesis:necklace_miner", 0.2, 1, 1)
                .item("regenesis:necklace_restoration", 0.2, 1, 1)
                .item("regenesis:necklace_traveler", 0.2, 1, 1)

                .item("regenesis:ring_earth", 0.2, 1, 1)
                .item("regenesis:ring_fire", 0.2, 1, 1)
                .item("regenesis:ring_wind", 0.2, 1, 1)
                .item("regenesis:ring_water", 0.2, 1, 1)
                .item("regenesis:hook", 0.2, 1, 1)

                .item("minecraft:iron_nugget", 30, 1, 3)
                .item("minecraft:gold_ingot", 1, 1, 1)
                .item("minecraft:iron_ingot", 1, 1, 1)
                .item("minecraft:torch", 4, 1, 1)
                .item("minecraft:diamond", 1, 1, 1);
    }

    // =========================================================================================
    //  MECHANIZM (nie musisz tego edytować)
    // =========================================================================================

    public enum Mode { ADD, REPLACE }

    private static Table table(String id) {
        Table table = new Table(id, null);
        TABLES.put(id, table);
        return table;
    }

    private static Table vanillaChest(String vanillaId, Mode mode) {
        Table table = new Table(vanillaId, mode);
        VANILLA_TABLES.put(vanillaId, table);
        return table;
    }

    /** Wpis tabeli: przedmiot, szansa w procentach, zakres ilości. */
    public static class Entry {
        private final String itemName;
        private final int meta;
        private final double chance;
        private final int min;
        private final int max;
        private Item item;
        private boolean resolved;

        Entry(String itemName, int meta, double chance, int min, int max) {
            this.itemName = itemName;
            this.meta = meta;
            this.chance = Math.max(0.0, Math.min(100.0, chance));
            this.min = Math.max(1, Math.min(min, max));
            this.max = Math.max(1, Math.max(min, max));
        }

        /** Przedmiot z gry albo null, gdy nazwa jest błędna (wtedy wpis jest pomijany, błąd trafia do logu). */
        public Item getItem() {
            if (!resolved) {
                resolved = true;
                item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(itemName));
                if (item == null) {
                    System.err.println("[ReGenesis] LootConfig: nie ma przedmiotu \"" + itemName + "\", wpis pominięty");
                }
            }
            return item;
        }

        public int getMeta() {
            return meta;
        }

        public double getChance() {
            return chance;
        }

        public int getMin() {
            return min;
        }

        public int getMax() {
            return max;
        }

        ItemStack createStack(Random random) {
            Item resolvedItem = getItem();
            if (resolvedItem == null) {
                return ItemStack.EMPTY;
            }
            int count = min + random.nextInt(max - min + 1);
            return new ItemStack(resolvedItem, Math.min(count, resolvedItem.getItemStackLimit()), meta);
        }
    }

    /** Tabela lootu. */
    public static class Table {
        private final String id;
        private final Mode mode;
        private final List<Entry> entries = new ArrayList<>();
        private int maxStacks = 0;
        private boolean guaranteeOne = false;

        Table(String id, Mode mode) {
            this.id = id;
            this.mode = mode;
        }

        public Table item(String name, double chancePercent, int min, int max) {
            return item(name, 0, chancePercent, min, max);
        }

        public Table item(String name, int meta, double chancePercent, int min, int max) {
            entries.add(new Entry(name, meta, chancePercent, min, max));
            return this;
        }

        public Table maxStacks(int maxStacks) {
            this.maxStacks = maxStacks;
            return this;
        }

        public Table guaranteeAtLeastOne() {
            this.guaranteeOne = true;
            return this;
        }

        public String getId() {
            return id;
        }

        public Mode getMode() {
            return mode;
        }

        public List<Entry> getEntries() {
            return Collections.unmodifiableList(entries);
        }
    }

    /** Tabela skrzyni z Minecrafta (po id, np. "minecraft:chests/simple_dungeon") albo null. */
    public static Table getVanillaTable(String vanillaId) {
        return VANILLA_TABLES.get(vanillaId);
    }

    /** Losuje przedmioty z tabeli o podanym id. Używają tego dzbanki i własne skrzynie. */
    public static List<ItemStack> roll(String tableId, Random random) {
        Table table = TABLES.get(tableId);
        List<ItemStack> result = new ArrayList<>();
        if (table == null) {
            System.err.println("[ReGenesis] LootConfig: nie ma tabeli \"" + tableId + "\"");
            return result;
        }

        for (Entry entry : table.entries) {
            if (random.nextDouble() * 100.0 < entry.chance) {
                ItemStack stack = entry.createStack(random);
                if (!stack.isEmpty()) {
                    result.add(stack);
                }
            }
        }

        // Gwarancja: jeśli nic nie wypadło, losujemy jeden wpis proporcjonalnie do jego szansy
        if (result.isEmpty() && table.guaranteeOne) {
            double total = 0;
            for (Entry entry : table.entries) {
                total += entry.chance;
            }
            if (total > 0) {
                double pick = random.nextDouble() * total;
                for (Entry entry : table.entries) {
                    pick -= entry.chance;
                    if (pick < 0) {
                        ItemStack stack = entry.createStack(random);
                        if (!stack.isEmpty()) {
                            result.add(stack);
                        }
                        break;
                    }
                }
            }
        }

        // Limit liczby różnych przedmiotów: losowe nadmiarowe odpadają
        while (table.maxStacks > 0 && result.size() > table.maxStacks) {
            result.remove(random.nextInt(result.size()));
        }
        return result;
    }

    /** Losuje loot z tabeli i rozkłada go po losowych wolnych miejscach w inwentarzu (dla własnych skrzyń). */
    public static void fill(String tableId, IItemHandlerModifiable inventory, Random random) {
        List<Integer> freeSlots = new ArrayList<>();
        for (int i = 0; i < inventory.getSlots(); i++) {
            if (inventory.getStackInSlot(i).isEmpty()) {
                freeSlots.add(i);
            }
        }
        for (ItemStack stack : roll(tableId, random)) {
            if (freeSlots.isEmpty()) {
                break;
            }
            inventory.setStackInSlot(freeSlots.remove(random.nextInt(freeSlots.size())), stack);
        }
    }
}

package com.cosy.regenesisid.loot;

import com.cosy.regenesisid.util.Reference;
import net.minecraft.item.Item;
import net.minecraft.world.storage.loot.LootEntry;
import net.minecraft.world.storage.loot.LootEntryItem;
import net.minecraft.world.storage.loot.LootPool;
import net.minecraft.world.storage.loot.LootTable;
import net.minecraft.world.storage.loot.RandomValueRange;
import net.minecraft.world.storage.loot.conditions.LootCondition;
import net.minecraft.world.storage.loot.conditions.RandomChance;
import net.minecraft.world.storage.loot.functions.LootFunction;
import net.minecraft.world.storage.loot.functions.SetCount;
import net.minecraft.world.storage.loot.functions.SetMetadata;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

/** Wstrzykuje wpisy z LootConfig do skrzyń z Minecrafta (dungeony, kopalnie, świątynie itd.). */
@EventBusSubscriber(modid = Reference.MODID)
public class LootEvents {

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        LootConfig.Table config = LootConfig.getVanillaTable(event.getName().toString());
        if (config == null) {
            return;
        }

        // Każdy wpis to osobna pula z jednym przedmiotem i własną szansą, dzięki temu wpisy losują się niezależnie
        List<LootPool> pools = new ArrayList<>();
        int index = 0;
        for (LootConfig.Entry entry : config.getEntries()) {
            Item item = entry.getItem();
            if (item == null) {
                continue;
            }
            List<LootFunction> functions = new ArrayList<>();
            functions.add(new SetCount(new LootCondition[0], new RandomValueRange(entry.getMin(), entry.getMax())));
            if (entry.getMeta() != 0) {
                functions.add(new SetMetadata(new LootCondition[0], new RandomValueRange(entry.getMeta())));
            }
            LootEntry lootEntry = new LootEntryItem(item, 1, 0, functions.toArray(new LootFunction[0]),
                    new LootCondition[0], "regenesis_entry_" + index);
            pools.add(new LootPool(new LootEntry[]{lootEntry},
                    new LootCondition[]{new RandomChance((float) (entry.getChance() / 100.0D))},
                    new RandomValueRange(1.0F), new RandomValueRange(0.0F), "regenesis_pool_" + index));
            index++;
        }

        if (config.getMode() == LootConfig.Mode.REPLACE) {
            event.setTable(new LootTable(pools.toArray(new LootPool[0])));
        } else {
            for (LootPool pool : pools) {
                event.getTable().addPool(pool);
            }
        }
    }
}

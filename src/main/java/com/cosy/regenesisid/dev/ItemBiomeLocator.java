package com.cosy.regenesisid.dev;

import com.cosy.regenesisid.util.ModTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.event.ClickEvent;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeProvider;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Przedmiot deweloperski (tylko w kreatywnym, bez receptury).
 * Prawy klik: wypisuje na czacie najbliższe współrzędne każdego zarejestrowanego biomu (też z modów).
 * Przy kucaniu szuka dwa razy dalej. Kliknięcie linii na czacie wpisuje komendę /tp na te współrzędne.
 */
public class ItemBiomeLocator extends Item {

    private static final int SEARCH_RADIUS = 2048; // w kratkach (przy kucaniu x2)

    public ItemBiomeLocator() {
        setRegistryName("biome_locator");
        setTranslationKey("biome_locator");
        setCreativeTab(ModTabs.REGENESIS_TAB);
        setMaxStackSize(1);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (!world.isRemote) {
            int radius = player.isSneaking() ? SEARCH_RADIUS * 2 : SEARCH_RADIUS;
            report(world, player, radius);
            player.getCooldownTracker().setCooldown(this, 40);
        }
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    private static void report(World world, EntityPlayer player, int radius) {
        int px = (int) Math.floor(player.posX);
        int pz = (int) Math.floor(player.posZ);

        // Mapa biomów ma rozdzielczość 1:4, czyli jedna komórka to 4x4 kratki
        BiomeProvider provider = world.getBiomeProvider();
        int cellRadius = radius / 4;
        int startX = (px >> 2) - cellRadius;
        int startZ = (pz >> 2) - cellRadius;
        int size = cellRadius * 2 + 1;
        Biome[] map = provider.getBiomesForGeneration(null, startX, startZ, size, size);

        // Dla każdego biomu zapamiętujemy najbliższą komórkę: {kwadrat odległości, x, z}
        Map<Biome, long[]> nearest = new HashMap<>();
        for (int i = 0; i < map.length; i++) {
            Biome biome = map[i];
            if (biome == null) {
                continue;
            }
            long bx = ((long) (startX + (i % size)) << 2) + 2;
            long bz = ((long) (startZ + (i / size)) << 2) + 2;
            long dx = bx - px;
            long dz = bz - pz;
            long dist2 = dx * dx + dz * dz;
            long[] best = nearest.get(biome);
            if (best == null || dist2 < best[0]) {
                nearest.put(biome, new long[]{dist2, bx, bz});
            }
        }

        // Wszystkie zarejestrowane biomy: znalezione posortowane od najbliższego, potem brakujące
        List<Biome> found = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (Biome biome : ForgeRegistries.BIOMES) {
            if (nearest.containsKey(biome)) {
                found.add(biome);
            } else {
                missing.add(String.valueOf(biome.getRegistryName()));
            }
        }
        found.sort((a, b) -> Long.compare(nearest.get(a)[0], nearest.get(b)[0]));

        TextComponentString header = new TextComponentString(
                "=== Biome Locator: promień " + radius + " kratek, Twoja pozycja X: " + px + " Z: " + pz + " ===");
        header.getStyle().setColor(TextFormatting.GOLD);
        player.sendMessage(header);

        for (Biome biome : found) {
            long[] best = nearest.get(biome);
            int x = (int) best[1];
            int z = (int) best[2];
            int distance = (int) Math.round(Math.sqrt((double) best[0]));
            TextComponentString line = new TextComponentString(
                    biome.getRegistryName() + "  X: " + x + "  Z: " + z + "  (" + distance + " m)");
            line.getStyle().setColor(TextFormatting.GREEN);
            line.getStyle().setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND,
                    "/tp @s " + x + " ~ " + z));
            player.sendMessage(line);
        }

        if (!missing.isEmpty()) {
            TextComponentString notFound = new TextComponentString(
                    "Nie znaleziono w promieniu " + radius + " (kucnij, żeby szukać dalej): " + String.join(", ", missing));
            notFound.getStyle().setColor(TextFormatting.GRAY);
            player.sendMessage(notFound);
        }
    }
}

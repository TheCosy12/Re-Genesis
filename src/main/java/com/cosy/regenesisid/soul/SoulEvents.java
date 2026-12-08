package com.cosy.regenesisid.soul;

import com.cosy.regenesisid.accessory.AccessoryCapability;
import com.cosy.regenesisid.accessory.IAccessories;
import com.cosy.regenesisid.util.Reference;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerDropsEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Śmierć z Pierścieniem Duszy (tworzy Kryształ Odkupienia) oraz usunięcie Totemu Nieśmiertelności z gry. */
@EventBusSubscriber(modid = Reference.MODID)
public class SoulEvents {

    // ---- USTAWIENIA ----
    private static final double KEEP_FRACTION = 0.75D;  // tyle ekwipunku trafia do kryształu
    private static final int SEARCH_RADIUS = 3;         // jak daleko od miejsca śmierci szukamy miejsca na kryształ
    private static final int SEARCH_DOWN = 64;          // jak głęboko szukamy ziemi pod miejscem śmierci
    private static final int SEARCH_UP = 16;            // i jak wysoko

    // Priorytet HIGH: działamy przed systemem akcesoriów (AccessoryEvents), który inaczej wyrzuciłby
    // akcesoria na ziemię, zanim zdążymy zobaczyć, czy gracz miał założony pierścień.
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onPlayerDrops(PlayerDropsEvent event) {
        EntityPlayer player = event.getEntityPlayer();
        World world = player.world;
        if (world.isRemote || !(player instanceof EntityPlayerMP) || world.getGameRules().getBoolean("keepInventory")) {
            return;
        }
        IAccessories accessories = player.getCapability(AccessoryCapability.ACCESSORIES, null);
        if (accessories == null) {
            return;
        }
        ItemStackHandler handler = accessories.getHandler();

        // Czy pierścień jest ZAŁOŻONY (pierścień w zwykłym ekwipunku się nie liczy)
        int ringSlot = -1;
        for (int i = 0; i < handler.getSlots(); i++) {
            if (handler.getStackInSlot(i).getItem() == SoulRegistry.RING_SOUL) {
                ringSlot = i;
                break;
            }
        }
        if (ringSlot < 0) {
            return;
        }

        // 1) Zbieramy cały ekwipunek: zwykły, zbroję, drugą rękę, pasek (to wszystko są drops) i akcesoria
        List<ItemStack> all = new ArrayList<>();
        for (EntityItem drop : event.getDrops()) {
            if (!drop.getItem().isEmpty()) {
                all.add(drop.getItem().copy());
            }
        }
        event.getDrops().clear();
        for (int i = 0; i < handler.getSlots(); i++) {
            ItemStack stack = handler.getStackInSlot(i);
            handler.setStackInSlot(i, ItemStack.EMPTY);
            if (i != ringSlot && !stack.isEmpty()) {
                all.add(stack.copy());
            }
            // Pierścień Duszy (i = ringSlot) jest bezpowrotnie zniszczony: nie trafia nigdzie
        }

        // 2) 25% ekwipunku przepada (losowe stosy; liczba zaokrąglana losowo, średnio dokładnie 25%)
        Random random = world.rand;
        List<ItemStack> kept = new ArrayList<>(all);
        double lossExact = all.size() * (1.0D - KEEP_FRACTION);
        int loss = (int) lossExact;
        if (random.nextDouble() < lossExact - loss) {
            loss++;
        }
        for (int i = 0; i < loss && !kept.isEmpty(); i++) {
            kept.remove(random.nextInt(kept.size()));
        }

        if (kept.isEmpty()) {
            player.sendMessage(message("You hear You hear the screams of souls from beyond."));
            return;
        }

        // 3) Kryształ w miejscu śmierci (albo jak najbliżej, na ziemi)
        BlockPos spot = findSpot(world, player.getPosition());
        if (spot == null) {
            for (ItemStack stack : kept) {
                InventoryHelper.spawnItemStack(world, player.posX, player.posY, player.posZ, stack);
            }
            player.sendMessage(message(""));
            return;
        }
        world.setBlockState(spot, SoulRegistry.CRYSTAL.getDefaultState(), 3);
        TileEntity tileEntity = world.getTileEntity(spot);
        List<ItemStack> overflow = kept;
        if (tileEntity instanceof TileEntityCrystal) {
            overflow = ((TileEntityCrystal) tileEntity).setStored(kept);
        }
        for (ItemStack stack : overflow) {
            InventoryHelper.spawnItemStack(world, spot.getX() + 0.5D, spot.getY() + 0.5D, spot.getZ() + 0.5D, stack);
        }
        player.sendMessage(message("Souls whisper coordinates: X: "
                + spot.getX() + " Y: " + spot.getY() + " Z: " + spot.getZ()));
    }

    private static TextComponentString message(String text) {
        TextComponentString component = new TextComponentString(text);
        component.getStyle().setColor(TextFormatting.LIGHT_PURPLE);
        return component;
    }

    // Miejsce na kryształ: 2 wolne kratki nad litą ziemią. Najpierw dokładnie w miejscu śmierci,
    // potem coraz dalej. Przy śmierci w pustce użyjemy punktu odrodzenia świata.
    private static BlockPos findSpot(World world, BlockPos origin) {
        for (int radius = 0; radius <= SEARCH_RADIUS; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) {
                        continue;
                    }
                    BlockPos spot = scanColumn(world, origin.add(dx, 0, dz));
                    if (spot != null) {
                        return spot;
                    }
                }
            }
        }
        BlockPos spawn = world.getTopSolidOrLiquidBlock(world.getSpawnPoint());
        return scanColumn(world, spawn);
    }

    private static BlockPos scanColumn(World world, BlockPos column) {
        int startY = Math.max(1, Math.min(250, column.getY()));
        for (int dy = 0; dy <= SEARCH_DOWN; dy++) {
            BlockPos pos = new BlockPos(column.getX(), startY - dy, column.getZ());
            if (pos.getY() < 1) {
                break;
            }
            if (isSpot(world, pos)) {
                return pos;
            }
        }
        for (int dy = 1; dy <= SEARCH_UP; dy++) {
            BlockPos pos = new BlockPos(column.getX(), startY + dy, column.getZ());
            if (pos.getY() > 250) {
                break;
            }
            if (isSpot(world, pos)) {
                return pos;
            }
        }
        return null;
    }

    private static boolean isSpot(World world, BlockPos pos) {
        return world.isBlockLoaded(pos)
                && world.getBlockState(pos).getBlock().isReplaceable(world, pos)
                && world.getBlockState(pos.up()).getBlock().isReplaceable(world, pos.up())
                && world.getBlockState(pos.down()).getMaterial().isSolid();
    }

    // ---------------------------------------------------------------------------------------
    // Totem Nieśmiertelności jest całkowicie usunięty z gry
    // ---------------------------------------------------------------------------------------

    // Wypadające totemy (np. z przywoływaczy) w ogóle się nie pojawiają
    @SubscribeEvent
    public static void onItemSpawn(EntityJoinWorldEvent event) {
        if (event.getEntity() instanceof EntityItem
                && ((EntityItem) event.getEntity()).getItem().getItem() == Items.TOTEM_OF_UNDYING) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onPickup(EntityItemPickupEvent event) {
        if (event.getItem().getItem().getItem() == Items.TOTEM_OF_UNDYING) {
            event.setCanceled(true);
        }
    }

    // Totem, który mimo to trafiłby do gracza (np. komenda /give), jest natychmiast usuwany
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != Side.SERVER) {
            return;
        }
        EntityPlayer player = event.player;
        for (EnumHand hand : EnumHand.values()) {
            if (player.getHeldItem(hand).getItem() == Items.TOTEM_OF_UNDYING) {
                player.setHeldItem(hand, ItemStack.EMPTY);
            }
        }
        if (player.ticksExisted % 20 == 0) {
            for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
                if (player.inventory.getStackInSlot(i).getItem() == Items.TOTEM_OF_UNDYING) {
                    player.inventory.setInventorySlotContents(i, ItemStack.EMPTY);
                }
            }
        }
    }
}

package com.cosy.regenesisid;

import com.cosy.regenesisid.accessory.Accessories;
import com.cosy.regenesisid.accessory.AccessoriesStorage;
import com.cosy.regenesisid.accessory.IAccessories;
import com.cosy.regenesisid.client.AccessoryKeyHandler;
import com.cosy.regenesisid.init.ModRecipes;
import com.cosy.regenesisid.inventory.GuiHandler;
import com.cosy.regenesisid.network.MessageDoubleJump;
import com.cosy.regenesisid.network.ModNetwork;
import com.cosy.regenesisid.util.Reference;
import com.cosy.regenesisid.world.gen.WorldGenHandler;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.Mod.Instance;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.Side;

import static com.cosy.regenesisid.network.ModNetwork.CHANNEL;

@Mod(modid = Reference.MODID, name = Reference.NAME, version = Reference.VERSION)
public class ReGenesis {

    @Instance
    public static ReGenesis instance;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        GameRegistry.registerWorldGenerator(new WorldGenHandler(), 0);
        CapabilityManager.INSTANCE.register(IAccessories.class, new AccessoriesStorage(), Accessories::new);
        ModNetwork.init();
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        NetworkRegistry.INSTANCE.registerGuiHandler(instance, new GuiHandler());
        ModRecipes.init();
        if (event.getSide() == Side.CLIENT) {
            AccessoryKeyHandler.register();
            CHANNEL.registerMessage(MessageDoubleJump.Handler.class, MessageDoubleJump.class, 1, Side.SERVER);
        }
    }

    @EventHandler
    public void postInit(FMLPostInitializationEvent event) {
    }
}
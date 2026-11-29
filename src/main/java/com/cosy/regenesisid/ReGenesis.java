package com.cosy.regenesisid;

import com.example.modid.Tags;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.Logger;

@Mod(modid = Tags.MOD_ID, name = Tags.MOD_NAME, version = Tags.VERSION)
public class ExampleMod {

    public static final String MODID = "ReGenesis";
    public static final String MODNAME = "ReGenesis";
    public static final String MODVERSION= "a1";

    @SidedProxy(clientSide = "cosy.ReGenesis.proxy.ClientProxy", serverSide = "cosy.ReGenesis.proxy.ServerProxy")
    public static CommonProxy proxy;

    @Mod.Instance
    public static ReGenesis instance;

    public static Logger logger

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {

    }

    @Mod.EventHandler
    public void Init(FMLInitializationEvent event) {

    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {

    }

}

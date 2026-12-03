package com.cosy.regenesisid.ore;

import net.minecraft.block.BlockStone;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;

import java.util.function.Predicate;

/** Rodzaje skał, w których mogą rosnąć rudy. Do każdej skały są osobne odmiany rud. */
public enum HostRock {
    STONE("stone", state -> state.getBlock() == Blocks.STONE
            && state.getValue(BlockStone.VARIANT) == BlockStone.EnumType.STONE),
    GRANITE("granite", state -> state.getBlock() == Blocks.STONE
            && state.getValue(BlockStone.VARIANT) == BlockStone.EnumType.GRANITE),
    DIORITE("diorite", state -> state.getBlock() == Blocks.STONE
            && state.getValue(BlockStone.VARIANT) == BlockStone.EnumType.DIORITE),
    ANDESITE("andesite", state -> state.getBlock() == Blocks.STONE
            && state.getValue(BlockStone.VARIANT) == BlockStone.EnumType.ANDESITE),
    SANDSTONE_HARDENED("sandstone_hardened", state -> state.getBlock() == OreRegistry.SANDSTONE_HARDENED);

    private final String name;
    private final Predicate<IBlockState> matcher;

    HostRock(String name, Predicate<IBlockState> matcher) {
        this.name = name;
        this.matcher = matcher;
    }

    public String getName() {
        return name;
    }

    public boolean matches(IBlockState state) {
        return matcher.test(state);
    }

    /** Zwraca skałę, którą jest dany blok, albo null, jeśli to nie jest żadna z naszych skał. */
    public static HostRock of(IBlockState state) {
        for (HostRock rock : values()) {
            if (rock.matches(state)) {
                return rock;
            }
        }
        return null;
    }
}

package com.cosy.regenesisid.network;

import com.cosy.regenesisid.accessory.AccessoryHelper;
import com.cosy.regenesisid.accessory.AccessorySounds;
import com.cosy.regenesisid.init.ModItems;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** Wiadomość klient -> serwer: "gracz wykonał podwójny skok". Nie niesie danych. */
public class MessageDoubleJump implements IMessage {

    public MessageDoubleJump() {
    }

    @Override
    public void fromBytes(ByteBuf buf) {
    }

    @Override
    public void toBytes(ByteBuf buf) {
    }

    public static class Handler implements IMessageHandler<MessageDoubleJump, IMessage> {
        @Override
        public IMessage onMessage(MessageDoubleJump message, MessageContext ctx) {
            final EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                // Serwer sprawdza, czy gracz naprawdę ma pierścień wiatru
                if (!AccessoryHelper.has(player, ModItems.RING_WIND)) {
                    return;
                }
                // Jak w Terrarii: skok zeruje licznik upadku
                player.fallDistance = 0.0F;
                // Chmurki pod nogami gracza, widoczne dla wszystkich dookoła
                player.getServerWorld().spawnParticle(EnumParticleTypes.CLOUD,
                        player.posX, player.posY + 0.1D, player.posZ,
                        15,                    // ile chmurek
                        0.35D, 0.05D, 0.35D,   // rozrzut (na boki, w pionie, na boki)
                        0.02D);                // prędkość rozchodzenia się
                // Dźwięk słyszą wszyscy dookoła
                player.world.playSound(null, player.posX, player.posY, player.posZ,
                        AccessorySounds.DOUBLE_JUMP, SoundCategory.PLAYERS, 0.6F, 1.5F);
            });
            return null;
        }
    }
}

package com.cosy.regenesisid.network;

import com.cosy.regenesisid.accessory.HookLogic;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** Wiadomość klient -> serwer: "gracz nacisnął klawisz haka". Nie niesie żadnych danych. */
public class MessageHook implements IMessage {

    public MessageHook() {
    }

    @Override
    public void fromBytes(ByteBuf buf) {
    }

    @Override
    public void toBytes(ByteBuf buf) {
    }

    public static class Handler implements IMessageHandler<MessageHook, IMessage> {
        @Override
        public IMessage onMessage(MessageHook message, MessageContext ctx) {
            final EntityPlayerMP player = ctx.getServerHandler().player;
            // Wykonujemy w głównym wątku serwera
            player.getServerWorld().addScheduledTask(() -> HookLogic.start(player));
            return null;
        }
    }
}

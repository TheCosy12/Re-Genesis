package com.cosy.regenesisid.network;

import com.cosy.regenesisid.accessory.HookLogic;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** Wiadomość klient -> serwer: "gracz nacisnął skok na haku, puść mnie". */
public class MessageHookRelease implements IMessage {

    public MessageHookRelease() {
    }

    @Override
    public void fromBytes(ByteBuf buf) {
    }

    @Override
    public void toBytes(ByteBuf buf) {
    }

    public static class Handler implements IMessageHandler<MessageHookRelease, IMessage> {
        @Override
        public IMessage onMessage(MessageHookRelease message, MessageContext ctx) {
            final EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> HookLogic.release(player));
            return null;
        }
    }
}

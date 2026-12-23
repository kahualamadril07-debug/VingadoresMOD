package com.fiskmods.heroes.common.network;

/**
 * Port fiel da interface IMessageHandler (cpw.mods.fml 1.7.10).
 */
public interface IMessageHandler<REQ extends IMessage, REPLY extends IMessage> {
   REPLY onMessage(REQ message, MessageContext ctx);
}

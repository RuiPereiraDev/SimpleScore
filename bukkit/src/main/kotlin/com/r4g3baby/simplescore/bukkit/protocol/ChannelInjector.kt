package com.r4g3baby.simplescore.bukkit.protocol

import com.r4g3baby.simplescore.bukkit.util.NMS
import com.r4g3baby.simplescore.bukkit.util.OBC
import com.r4g3baby.simplescore.core.util.Reflection
import io.netty.channel.Channel
import org.bukkit.entity.Player
import java.util.*
import java.util.Collections.synchronizedMap

object ChannelInjector {
    private val getPlayerHandle: Reflection.MethodInvoker
    private val connectionField: Reflection.FieldAccessor
    private val networkManagerField: Reflection.FieldAccessor
    private val channelField: Reflection.FieldAccessor

    private val channelLookup: MutableMap<Player, Channel> = synchronizedMap(WeakHashMap())

    init {
        try {
            val craftPlayer = Reflection.getClass("${OBC}.entity.CraftPlayer")
            val entityPlayer = Reflection.findClass(
                "net.minecraft.server.level.ServerPlayer",
                "net.minecraft.server.level.EntityPlayer", "${NMS}.EntityPlayer"
            )
            val playerConnection = Reflection.findClass(
                "net.minecraft.server.network.ServerGamePacketListenerImpl",
                "net.minecraft.server.network.PlayerConnection", "${NMS}.PlayerConnection"
            )
            val networkManager = Reflection.findClass(
                "net.minecraft.network.Connection",
                "net.minecraft.network.NetworkManager", "${NMS}.NetworkManager"
            )

            getPlayerHandle = Reflection.getMethodByName(craftPlayer, "getHandle")
            connectionField = Reflection.getField(entityPlayer, playerConnection)
            networkManagerField = Reflection.getField(playerConnection, networkManager)
            channelField = Reflection.getField(networkManager, Channel::class.java)
        } catch (throwable: Throwable) {
            throw ExceptionInInitializerError(throwable)
        }
    }

    fun getChannel(player: Player): Channel? {
        var channel = channelLookup[player]

        if (channel == null || !channel.isOpen) {
            val handle = getPlayerHandle.invoke(player) ?: return null
            val connection = connectionField.get(handle) ?: return null
            val networkManager = networkManagerField.get(connection) ?: return null

            channel = channelField.get(networkManager) as? Channel ?: return null
            if (channel.isOpen) channelLookup[player] = channel
        }

        return channel
    }

    fun removeChannel(player: Player) {
        channelLookup.remove(player)
    }

    fun clearChannels() {
        channelLookup.clear()
    }

    fun Channel.writePackets(packets: Collection<WrappedPacket>): Boolean {
        if (packets.isEmpty() || !isActive) return false

        val eventLoop = eventLoop()
        if (eventLoop.isShuttingDown) return false

        val writeBatch = Runnable {
            if (!isActive) return@Runnable
            for (packet in packets) {
                write(packet.handle)
            }
            flush()
        }

        if (!eventLoop.inEventLoop()) {
            eventLoop.execute(writeBatch)
        } else writeBatch.run()

        return true
    }
}

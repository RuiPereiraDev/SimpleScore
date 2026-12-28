package com.r4g3baby.simplescore.bukkit.protocol

import com.r4g3baby.simplescore.bukkit.util.NMS
import com.r4g3baby.simplescore.bukkit.util.OBC
import com.r4g3baby.simplescore.core.util.Reflection
import io.netty.channel.Channel
import org.bukkit.entity.Player
import java.util.*
import java.util.concurrent.ConcurrentHashMap

object ChannelInjector {
    private val getPlayerHandle: Reflection.MethodInvoker
    private val connectionField: Reflection.FieldAccessor
    private val networkManagerField: Reflection.FieldAccessor
    private val channelField: Reflection.FieldAccessor

    private val channelLookup = ConcurrentHashMap<UUID, Channel>()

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

    private fun resolveChannel(player: Player): Channel? {
        val handle = getPlayerHandle.invoke(player) ?: return null
        val connection = connectionField.get(handle) ?: return null
        val networkManager = networkManagerField.get(connection) ?: return null
        return channelField.get(networkManager) as? Channel
    }

    fun getChannel(player: Player): Channel? {
        val cached = channelLookup[player.uniqueId]
        if (cached != null && cached.isOpen) return cached

        val channel = resolveChannel(player)
        if (channel != null && channel.isOpen) {
            channelLookup[player.uniqueId] = channel
            return channel
        }

        if (cached != null) {
            channelLookup.remove(player.uniqueId, cached)
        }
        return null
    }

    fun removeChannel(uniqueID: UUID) {
        channelLookup.remove(uniqueID)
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

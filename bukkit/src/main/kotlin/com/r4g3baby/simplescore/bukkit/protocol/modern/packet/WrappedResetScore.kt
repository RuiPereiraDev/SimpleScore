package com.r4g3baby.simplescore.bukkit.protocol.modern.packet

import com.r4g3baby.simplescore.bukkit.protocol.WrappedPacket
import com.r4g3baby.simplescore.core.util.Reflection

data class WrappedResetScore(
    val entityName: String,
    val objectiveName: String? = null
) : WrappedPacket(Reflection.allocateInstance(clientboundResetScorePacket)) {
    private companion object {
        private val clientboundResetScorePacket: Class<*>

        private val entityNameField: Reflection.FieldAccessor
        private val objectiveNameField: Reflection.FieldAccessor

        init {
            try {
                clientboundResetScorePacket = Reflection.getClass(
                    "net.minecraft.network.protocol.game.ClientboundResetScorePacket"
                )

                entityNameField = Reflection.getField(clientboundResetScorePacket, String::class.java, 0)
                objectiveNameField = Reflection.getField(clientboundResetScorePacket, String::class.java, 1)
            } catch (throwable: Throwable) {
                throw ExceptionInInitializerError(throwable)
            }
        }
    }

    init {
        entityNameField.set(handle, entityName)
        objectiveNameField.set(handle, objectiveName)
    }
}

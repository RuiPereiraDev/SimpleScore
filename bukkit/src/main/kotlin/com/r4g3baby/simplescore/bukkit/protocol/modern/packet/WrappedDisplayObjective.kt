package com.r4g3baby.simplescore.bukkit.protocol.modern.packet

import com.r4g3baby.simplescore.bukkit.protocol.WrappedPacket
import com.r4g3baby.simplescore.bukkit.util.NMS
import com.r4g3baby.simplescore.core.util.Reflection

data class WrappedDisplayObjective(
    val objectiveName: String,
    val position: Position
) : WrappedPacket(Reflection.allocateInstance(packetPlayOutScoreboardDisplayObjective)) {
    private companion object {
        private val packetPlayOutScoreboardDisplayObjective: Class<*>

        private val objectiveNameField: Reflection.FieldAccessor
        private val displaySlotField: Reflection.FieldAccessor
        private val displaySlotFieldEnums: Array<out Any>

        private val usesDisplaySlotEnum = Reflection.classExists("net.minecraft.world.scores.DisplaySlot")

        init {
            try {
                packetPlayOutScoreboardDisplayObjective = Reflection.findClass(
                    "net.minecraft.network.protocol.game.ClientboundSetDisplayObjectivePacket",
                    "net.minecraft.network.protocol.game.PacketPlayOutScoreboardDisplayObjective",
                    "${NMS}.PacketPlayOutScoreboardDisplayObjective"
                )

                objectiveNameField = Reflection.getField(packetPlayOutScoreboardDisplayObjective, String::class.java)

                if (usesDisplaySlotEnum) {
                    val displaySlot = Reflection.getClass("net.minecraft.world.scores.DisplaySlot")

                    displaySlotField = Reflection.getField(packetPlayOutScoreboardDisplayObjective, displaySlot)
                    displaySlotFieldEnums = displaySlot.enumConstants
                } else {
                    displaySlotField = Reflection.getField(packetPlayOutScoreboardDisplayObjective, Int::class.java)
                    displaySlotFieldEnums = emptyArray()
                }
            } catch (throwable: Throwable) {
                throw ExceptionInInitializerError(throwable)
            }
        }
    }

    enum class Position(val id: Int) {
        LIST(0), SIDEBAR(1), BELLOW_NAME(2);
    }

    init {
        objectiveNameField.set(handle, objectiveName)

        if (usesDisplaySlotEnum) {
            displaySlotField.set(handle, displaySlotFieldEnums[position.id])
        } else displaySlotField.set(handle, position.id)
    }
}

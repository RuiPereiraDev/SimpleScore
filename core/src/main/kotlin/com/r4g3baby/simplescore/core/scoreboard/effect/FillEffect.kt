package com.r4g3baby.simplescore.core.scoreboard.effect

import com.r4g3baby.simplescore.api.scoreboard.effect.TextEffect
import com.r4g3baby.simplescore.core.util.stripColorCodes

class FillEffect(private val length: Int) : TextEffect {
    override fun apply(text: String): String {
        val padding = length - stripColorCodes(text).length
        if (padding <= 0) return text
        val leftPadding = padding / 2
        val rightPadding = padding - leftPadding
        val sb = StringBuilder(text.length + padding)
        for (_ in 1..leftPadding) sb.append(' ')
        sb.append(text)
        for (_ in 1..rightPadding) sb.append(' ')
        return sb.toString()
    }
}

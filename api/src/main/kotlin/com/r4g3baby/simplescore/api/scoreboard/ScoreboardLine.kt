package com.r4g3baby.simplescore.api.scoreboard

import com.r4g3baby.simplescore.api.scoreboard.condition.Conditional
import com.r4g3baby.simplescore.api.scoreboard.effect.TextEffect

/**
 * Represents a renderable line of text for a scoreboard title or score, supporting [TextEffect]
 * styling and visibility conditions.
 *
 * @param V The platform-specific player type.
 */
public interface ScoreboardLine<V : Any> : Conditional<V> {
    /**
     * The [TextEffect] instances applied sequentially to the rendered text of this line.
     */
    public val textEffects: List<TextEffect>

    /**
     * The unique identifier distinguishing this line across render updates.
     */
    public val uid: String

    /**
     * Advances the internal animation and render counter of this line by one tick.
     */
    public fun tick()

    /**
     * Checks whether this line's text should be re-evaluated on the current tick, such as on a frame
     * change or render interval.
     *
     * @return `true` if [currentText] should be recomputed this tick, `false` to reuse the previously
     * rendered text.
     */
    public fun shouldRender(): Boolean

    /**
     * Produces the rendered text of this line for the given player, resolving placeholders and applying
     * [textEffects].
     *
     * @param viewer The player to render the text for.
     * @param varReplacer The [VarReplacer] used to resolve placeholders in the line text.
     * @return The rendered line text.
     */
    public fun currentText(viewer: V, varReplacer: VarReplacer<V>): String

    /**
     * Applies all [textEffects] in order to the given text.
     *
     * @param text The input text to transform.
     * @return The text after applying every effect in [textEffects].
     */
    public fun applyEffects(text: String): String {
        return textEffects.fold(text) { acc, textEffect -> textEffect.apply(acc) }
    }
}

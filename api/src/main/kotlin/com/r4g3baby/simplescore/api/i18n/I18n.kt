package com.r4g3baby.simplescore.api.i18n

/**
 * Provides localized message translation using configured language bundles.
 */
public interface I18n {
    /**
     * Shorthand alias for [trans].
     *
     * @param key The translation key to look up.
     * @param args Optional formatting arguments substituted into the translated message.
     * @param prefixed Whether to prepend the configured plugin prefix to the translated message.
     * @return The formatted, color-translated message.
     */
    public fun t(key: String, vararg args: Any, prefixed: Boolean = true): String = trans(key, *args, prefixed = prefixed)

    /**
     * Translates the given key into a localized string, applying color codes and optional formatting arguments.
     *
     * @param key The translation key to look up.
     * @param args Optional formatting arguments substituted into the translated message.
     * @param prefixed Whether to prepend the configured plugin prefix to the translated message.
     * @return The formatted, color-translated message.
     */
    public fun trans(key: String, vararg args: Any, prefixed: Boolean = true): String
}

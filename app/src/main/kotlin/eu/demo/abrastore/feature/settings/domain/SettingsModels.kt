package eu.demo.abrastore.feature.settings.domain

enum class ThemeMode { System, Light, Dark }

/** In-app language. [languageTag] is a BCP-47 tag, null means "follow the system". */
enum class AppLanguage(val languageTag: String?) {
    System(null),
    English("en"),
    Czech("cs"),
}

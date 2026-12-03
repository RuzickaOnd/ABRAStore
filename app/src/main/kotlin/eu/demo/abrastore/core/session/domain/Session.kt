package eu.demo.abrastore.core.session.domain

/** Logged-in user on an ABRA Gen API connection. */
data class Session(
    val serverUrl: String,
    val username: String,
)

/** Values to prefill the login form with. */
data class LoginDefaults(
    val serverUrl: String,
    val username: String,
    val password: String,
)

package dev.mstheesha.afk

import android.content.Context
import dev.mstheesha.afk.engine.AfkEngine
import dev.mstheesha.afk.engine.BotListener
import dev.mstheesha.afk.engine.StoredTokens
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.concurrent.ConcurrentHashMap

/**
 * Owns the ONE engine for the whole process, instantiated lazily on first bot
 * start or account sign-in so an idle app creates zero engine threads,
 * selectors, or compression buffers.
 */
object EngineHost {

    private val listeners = ConcurrentHashMap<Long, BotListener>()
    private val emptyAccounts = MutableStateFlow<List<AccountInfo>>(emptyList())

    @Volatile
    private var engineInstance: AfkEngine? = null

    @Volatile
    private var tokenStore: KeystoreTokenStore? = null

    @Volatile
    private var pendingUiVisible = true

    @Volatile
    private var pendingNetworkAvailable = true

    @Synchronized
    fun init(context: Context) {
        if (tokenStore == null) {
            tokenStore = KeystoreTokenStore(context)
        }
    }

    fun engine(): AfkEngine {
        engineInstance?.let { return it }
        synchronized(this) {
            engineInstance?.let { return it }
            val store = tokenStore ?: throw IllegalStateException("EngineHost.init() was not called")
            return AfkEngine(
                listenerFactory = { id -> listeners[id] ?: NoopListener },
                tokenStore = store,
            ).also {
                it.setUiVisible(pendingUiVisible)
                it.setNetworkAvailable(pendingNetworkAvailable)
                engineInstance = it
            }
        }
    }

    fun accountsFlow(): StateFlow<List<AccountInfo>> = tokenStore?.accounts ?: emptyAccounts

    fun register(id: Long, listener: BotListener) {
        listeners[id] = listener
    }

    fun unregister(id: Long) {
        listeners.remove(id)
    }

    fun clearTokens(accountKey: String = KeystoreTokenStore.DEFAULT_KEY) {
        tokenStore?.clear(accountKey)
    }

    fun signInAccount(
        accountKey: String,
        onCode: (url: String, code: String) -> Unit,
        onResult: (Result<StoredTokens>) -> Unit,
    ) {
        engine().signInAccount(accountKey, onCode, onResult)
    }

    fun setUiVisible(visible: Boolean) {
        pendingUiVisible = visible
        engineInstance?.setUiVisible(visible)
    }

    fun setNetworkAvailable(available: Boolean) {
        pendingNetworkAvailable = available
        engineInstance?.setNetworkAvailable(available)
    }

    fun trimMemory() {
        engineInstance?.trimMemory()
    }

    private object NoopListener : BotListener {
        override fun onSnapshot(snapshot: dev.mstheesha.afk.engine.BotSnapshot) = Unit
        override fun onLog(line: String) = Unit
        override fun onChat(line: dev.mstheesha.afk.engine.ChatLine) = Unit
        override fun onAuthRequired(url: String, code: String) = Unit
    }
}

package com.flowlock.coloros.core

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import com.flowlock.coloros.BuildConfig
import com.flowlock.coloros.IShellService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku

/**
 * Manages Shizuku lifecycle, permission prompts, and the bound [IShellService]
 * UserService running under UID 2000 (no root required).
 */
class ShizukuManager(private val context: Context) {

    companion object {
        const val SHIZUKU_PACKAGE = "moe.shizuku.privileged.api"
        private const val REQUEST_CODE_SHIZUKU = 4207
    }

    private val _state = MutableStateFlow(ShizukuState.NOT_INSTALLED)
    val state: StateFlow<ShizukuState> = _state.asStateFlow()

    private val _uid = MutableStateFlow(-1)
    val uid: StateFlow<Int> = _uid.asStateFlow()

    private val _bound = MutableStateFlow(false)
    val bound: StateFlow<Boolean> = _bound.asStateFlow()

    @Volatile
    private var shellService: IShellService? = null

    private val userServiceArgs = Shizuku.UserServiceArgs(
        ComponentName(context.packageName, ShellUserService::class.java.name)
    )
        .daemon(false)
        .processNameSuffix("flowlock_shell")
        .debuggable(BuildConfig.DEBUG)
        .version(BuildConfig.VERSION_CODE)

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            if (service != null && service.pingBinder()) {
                val iface = IShellService.Stub.asInterface(service)
                shellService = iface
                _bound.value = true
                _uid.value = runCatching { iface.uid }.getOrDefault(-1)
                _state.value = ShizukuState.READY
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            shellService = null
            _bound.value = false
            _uid.value = -1
            refreshState()
        }
    }

    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        refreshState()
    }

    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        shellService = null
        _bound.value = false
        _uid.value = -1
        refreshState()
    }

    private val permissionResultListener =
        Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
            if (requestCode == REQUEST_CODE_SHIZUKU) {
                if (grantResult == PackageManager.PERMISSION_GRANTED) {
                    bindService()
                } else {
                    refreshState()
                }
            }
        }

    fun register() {
        runCatching {
            Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)
            Shizuku.addBinderDeadListener(binderDeadListener)
            Shizuku.addRequestPermissionResultListener(permissionResultListener)
        }
        refreshState()
    }

    fun unregister() {
        runCatching {
            Shizuku.removeBinderReceivedListener(binderReceivedListener)
            Shizuku.removeBinderDeadListener(binderDeadListener)
            Shizuku.removeRequestPermissionResultListener(permissionResultListener)
        }
        unbindService()
    }

    fun isInstalled(): Boolean = runCatching {
        context.packageManager.getPackageInfo(SHIZUKU_PACKAGE, 0)
        true
    }.getOrDefault(false)

    fun refreshState() {
        val installed = isInstalled()
        val binderAlive = runCatching { Shizuku.pingBinder() }.getOrDefault(false)
        if (!binderAlive) {
            shellService = null
            _bound.value = false
            _uid.value = -1
            _state.value = if (installed) ShizukuState.NOT_RUNNING else ShizukuState.NOT_INSTALLED
            return
        }

        val granted = runCatching {
            if (Shizuku.isPreV11()) false
            else Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        }.getOrDefault(false)

        if (!granted) {
            _state.value = ShizukuState.PERMISSION_REQUIRED
            return
        }

        if (shellService != null && _bound.value) {
            _state.value = ShizukuState.READY
        } else {
            bindService()
        }
    }

    fun requestPermission() {
        runCatching {
            if (!Shizuku.pingBinder()) {
                refreshState()
                return
            }
            if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                bindService()
            } else {
                Shizuku.requestPermission(REQUEST_CODE_SHIZUKU)
            }
        }
    }

    private fun bindService() {
        _state.value = ShizukuState.CONNECTING
        runCatching {
            Shizuku.bindUserService(userServiceArgs, serviceConnection)
        }.onFailure {
            _state.value = ShizukuState.PERMISSION_REQUIRED
        }
    }

    private fun unbindService() {
        runCatching {
            Shizuku.unbindUserService(userServiceArgs, serviceConnection, true)
        }
        shellService = null
        _bound.value = false
    }

    suspend fun exec(command: String): Result<String> = withContext(Dispatchers.IO) {
        val service = shellService
        if (service == null || !_bound.value) {
            return@withContext Result.failure(IllegalStateException("Shizuku shell service is not bound"))
        }
        runCatching {
            val response = service.exec(command)
            if (response.startsWith("ERR:")) {
                throw RuntimeException(response.removePrefix("ERR:"))
            }
            response
        }
    }
}

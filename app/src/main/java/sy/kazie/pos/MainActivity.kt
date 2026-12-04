package sy.kazie.pos

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import sy.kazie.pos.ui.AppViewModelFactory
import sy.kazie.pos.ui.nav.AppNav
import sy.kazie.pos.ui.pin.PinScreen
import sy.kazie.pos.ui.theme.KazieTheme

class MainActivity : ComponentActivity() {
    private var hasPhonePermission by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as MaktabApp).container
        val factory = AppViewModelFactory(container)
        refreshPermission()
        val pinVm: sy.kazie.pos.ui.pin.PinViewModel = viewModel(factory = factory)
        val pinUi by pinVm.ui.collectAsStateWithLifecycle()
        val unlocked by pinVm.unlock.collectAsStateWithLifecycle()
        val loaded = pinUi.stored != null
        val hasPin = loaded && pinUi.stored.isNotEmpty()

        setContent {
            val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) refreshPermission()
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }
            KazieTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { inner ->
                    androidx.compose.foundation.layout.Box(Modifier.padding(inner)) {
                        if (!loaded) {
                            androidx.compose.material3.Text("جاري التحميل…")
                        } else if (hasPin && !unlocked) {
                            PinScreen(
                                ui = pinUi,
                                onInput = pinVm::setInput,
                                onAttempt = pinVm::attempt,
                                onSetPin = pinVm::setPin,
                                onClearPin = pinVm::clearPin,
                                onUnlock = { unlocked = true },
                                onBack = {},
                            )
                        } else {
                            AppNav(factory = factory, hasPhonePermission = hasPhonePermission)
                        }
                    }
                }
            }
        }
    }

    private fun refreshPermission() {
        val call = ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
        val state = ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE)
        hasPhonePermission =
            call == PackageManager.PERMISSION_GRANTED && state == PackageManager.PERMISSION_GRANTED
    }
}


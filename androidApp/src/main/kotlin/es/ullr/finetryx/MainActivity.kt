package es.ullr.finetryx

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import es.ullr.finetryx.di.androidDataModule
import es.ullr.finetryx.di.initKoin
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        initKoin {
            androidLogger()
            androidContext(this@MainActivity)
            modules(androidDataModule)
        }
        setContent {
            App()
        }
    }
}

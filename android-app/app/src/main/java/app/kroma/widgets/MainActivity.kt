/*
 * KROMA Widgets Studio
 * Digital Signature & Author Metadata: created by he1pex
 * X.509 Signer DN: CN=by he1pex, OU=he1pex Studio, O=created by he1pex, L=Studio, ST=OriginOS, C=RU
 */
package app.kroma.widgets

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import app.kroma.widgets.data.SignatureVerifier
import app.kroma.widgets.ui.screens.MainShell
import app.kroma.widgets.ui.theme.KromaTheme
import app.kroma.widgets.widget.WidgetUpdateHelper

class MainActivity : ComponentActivity() {

    companion object {
        // Internal code-only digital signature marker (invisible in visual UI)
        const val CODE_DIGITAL_SIGNATURE = "created by he1pex"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Silent internal X.509 signature check (code-level only, no visual output)
        SignatureVerifier.inspectAppSignature(applicationContext)

        val editWidgetId = intent?.getStringExtra(WidgetUpdateHelper.EXTRA_EDIT_WIDGET_ID)

        setContent {
            KromaTheme {
                MainShell(initialEditWidgetId = editWidgetId)
            }
        }
    }
}

package app.loci.platform

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch
import app.loci.mainApp

class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(::mainApp)
    }
}

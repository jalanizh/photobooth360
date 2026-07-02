package com.jeda.photobooth360
import com.jeda.photobooth360.core.permissions.AppPermissions
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.jeda.photobooth360.core.navigation.AppNavigation
import com.jeda.photobooth360.ui.theme.PhotoBooth360Theme
import android.view.WindowManager

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent {
            PhotoBooth360Theme {
                AppPermissions {

                    AppNavigation()

                }
            }
        }
    }
}

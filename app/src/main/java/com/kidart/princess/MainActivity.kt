package com.kidart.princess

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.kidart.princess.coloring.ColoringMenuScreen
import com.kidart.princess.coloring.ColoringScreen
import com.kidart.princess.content.Catalog
import com.kidart.princess.drawing.DrawMenuScreen
import com.kidart.princess.drawing.DrawScreen
import com.kidart.princess.fashion.FashionScreen
import com.kidart.princess.gallery.GalleryScreen
import com.kidart.princess.home.HomeScreen
import com.kidart.princess.lessons.LessonScreen
import com.kidart.princess.parent.ParentScreen
import com.kidart.princess.storage.ArtworkStore
import com.kidart.princess.tracing.TracingScreen
import com.kidart.princess.ui.AppServices
import com.kidart.princess.ui.Kid
import com.kidart.princess.ui.LocalServices
import com.kidart.princess.ui.PrincessTheme
import com.kidart.princess.ui.Settings
import com.kidart.princess.ui.Sfx
import com.kidart.princess.ui.Speaker
import java.io.File

/** Every place the child can be. Plain data so the back stack is a simple list. */
sealed interface Screen {
    data object Home : Screen
    data object DrawMenu : Screen
    data class Draw(val artworkId: String? = null, val background: String? = null) : Screen
    data class Tracing(val set: String, val index: Int = 0) : Screen
    data class Lesson(val id: String, val artworkId: String? = null) : Screen
    data class ColoringMenu(val theme: String? = null) : Screen
    data class Coloring(val pageId: String, val artworkId: String? = null) : Screen
    data class Fashion(val artworkId: String? = null) : Screen
    data object Gallery : Screen
    data object Parent : Screen
}

class Nav(start: Screen) {
    val stack = mutableStateListOf(start)
    val current get() = stack.last()
    fun go(s: Screen) { stack.add(s) }
    fun back() { if (stack.size > 1) stack.removeAt(stack.lastIndex) }
    /** Replace the top screen (e.g. after a first save, so Back does not reopen an empty canvas). */
    fun replace(s: Screen) { stack[stack.lastIndex] = s }
}

class MainActivity : ComponentActivity() {
    private lateinit var services: AppServices

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Hide system bars so little hands do not hit Home/Back by accident; a swipe reveals them.
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
        val settings = Settings(this)
        services = AppServices(settings, Speaker(this, settings), Sfx(this, settings))
        val store = ArtworkStore(File(filesDir, "artworks").apply { mkdirs() }).apply { cleanupIncomplete() }
        val catalog = Catalog(assets)
        setContent {
            PrincessTheme {
                CompositionLocalProvider(LocalServices provides services) {
                    App(store, catalog)
                }
            }
        }
    }

    override fun onDestroy() {
        services.speaker.shutdown()
        services.sfx.release()
        super.onDestroy()
    }
}

@Composable
fun App(store: ArtworkStore, catalog: Catalog) {
    val nav = remember { Nav(Screen.Home) }
    BackHandler(nav.stack.size > 1) { nav.back() }
    Box(Modifier.fillMaxSize().background(Kid.Cream)) {
        AnimatedContent(nav.current, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "nav") { s ->
            when (s) {
                Screen.Home -> HomeScreen(nav)
                Screen.DrawMenu -> DrawMenuScreen(nav, catalog)
                is Screen.Draw -> DrawScreen(nav, store, catalog, s)
                is Screen.Tracing -> TracingScreen(nav, store, catalog, s)
                is Screen.Lesson -> LessonScreen(nav, store, catalog, s)
                is Screen.ColoringMenu -> ColoringMenuScreen(nav, catalog, s)
                is Screen.Coloring -> ColoringScreen(nav, store, catalog, s)
                is Screen.Fashion -> FashionScreen(nav, store, catalog, s)
                Screen.Gallery -> GalleryScreen(nav, store, catalog)
                Screen.Parent -> ParentScreen(nav, store)
            }
        }
    }
}

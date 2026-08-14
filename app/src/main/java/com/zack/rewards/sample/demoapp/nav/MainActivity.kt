package com.zack.rewards.sample.demoapp.nav

import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavController
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import com.zack.rewards.sample.demoapp.R
import com.zack.rewards.sample.demoapp.notification.NotificationManager
import com.zack.rewards.sample.demoapp.shortcut.ShortcutFragment.Companion.ACTION_OPEN_WEB
import com.zack.rewards.sample.demoapp.util.ImagePicker

class MainActivity : AppCompatActivity() {

    private lateinit var appBarConfiguration: AppBarConfiguration
    private val mNotificationManager: NotificationManager = NotificationManager(this)
    private val imagePicker: ImagePicker = ImagePicker(this)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_root)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }

        setSupportActionBar(findViewById(R.id.toolbar))
        val host: NavHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment?
                ?: return

        val navController = host.navController
        appBarConfiguration = AppBarConfiguration(navController.graph)
        setUpActionBar(navController)
        checkAction(navController, intent.action, intent.data)

        mNotificationManager.createNotificationChannel(this)
    }

    private fun checkAction(navController: NavController, action: String?, uri: Uri?) {
        action?.let {
            if (it == ACTION_OPEN_WEB) {
                Log.d("DemoApp", "Shortcut to open web")
                navController.navigate(MainFragmentDirections.goToShortcutFragment(uri?.toString()))
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return findNavController(R.id.nav_host_fragment).navigateUp(appBarConfiguration)
    }

    private fun setUpActionBar(navController: NavController) {
        setupActionBarWithNavController(navController, appBarConfiguration)
    }

    fun getNotificationManager(): NotificationManager = mNotificationManager

    fun getImagePicker(): ImagePicker = imagePicker
}
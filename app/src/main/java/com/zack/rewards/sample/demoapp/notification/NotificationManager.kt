package com.zack.rewards.sample.demoapp.notification

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.zack.rewards.sample.demoapp.R
import java.lang.ref.WeakReference

/**
 *
 * @author zack.keng
 * Created on 2025/07/10
 * Copyright © 2025 Rakuten Asia. All rights reserved.
 */
class NotificationManager(activity: ComponentActivity) {
    companion object {
        const val NOTIFICATION_CHANNEL_ID = "zack_demoapp_notification_channel_default"
    }

    interface NotificationPermissionListener {
        fun onPermissionGranted()
        fun onPermissionDenied()
    }

    private val activityWeakRef = WeakReference(activity)

    val requestPermissionLauncher =
        activity.registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                // Permission granted, proceed with notification setup
                listener?.onPermissionGranted()
            } else {
                // Permission denied, handle accordingly
                listener?.onPermissionDenied()
            }
        }

    private var listener: NotificationPermissionListener? = null

    fun setNotificationPermissionListener(listener: NotificationPermissionListener?) {
        this.listener = listener
    }

    fun checkNotificationPermission() {
        activityWeakRef.get()?.let { context ->
            when {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    listener?.onPermissionGranted()
                }

                else -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        // For Android versions below TIRAMISU, notifications do not require explicit permission
                        listener?.onPermissionGranted()
                    }
                }
            }
        }
    }

    fun createBasicNotification(
        title: String,
        content: String,
        priority: Int = NotificationCompat.PRIORITY_DEFAULT
    ) {
        activityWeakRef.get()?.let { context ->
            val builder = NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground) // Replace with your notification icon
                .setContentTitle("$title-basic")
                .setContentText(content)
                .setPriority(priority)

            notifyNotification(context, 1001, builder)
        }
    }

    fun createExpandedNotification(
        title: String,
        content: String,
        bigText: String,
        priority: Int = NotificationCompat.PRIORITY_DEFAULT
    ) {
        activityWeakRef.get()?.let { context ->
            val builder = NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground) // Replace with your notification icon
                .setContentTitle("$title-expanded")
                .setContentText(content)
                .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
                .setPriority(priority)

            notifyNotification(context, 1002, builder)
        }
    }

    fun createIntentNotification(
        title: String,
        content: String,
        intent: Intent,
        priority: Int = NotificationCompat.PRIORITY_DEFAULT
    ) {
        activityWeakRef.get()?.let { context ->
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val builder = NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground) // Replace with your notification icon
                .setContentTitle("$title-intent")
                .setContentText(content)
                .setPriority(priority)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true) // Dismiss the notification when tapped

            notifyNotification(context, 1003, builder)
        }
    }

    fun createImageNotification(title: String, content: String, bitmap: Bitmap, priority: Int) {
        activityWeakRef.get()?.let { context ->
            val builder = NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground) // Replace with your notification icon
                .setContentTitle("$title-image")
                .setContentText(content)
                .setLargeIcon(bitmap) // Set the large icon for the notification
                .setPriority(priority)
                .setStyle(NotificationCompat.BigPictureStyle().bigPicture(bitmap).bigLargeIcon(null as Bitmap?))

            notifyNotification(context, 1004, builder)
        }
    }

    @SuppressLint("MissingPermission")
    private fun notifyNotification(
        context: Context,
        notificationId: Int,
        builder: NotificationCompat.Builder
    ) {
        with(NotificationManagerCompat.from(context)) {
            notify(notificationId, builder.build())
        }
    }

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = context.getString(R.string.notification_channel_name)
            val descriptionText = context.getString(R.string.notification_channel_desc)
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(NOTIFICATION_CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}
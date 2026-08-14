package com.zack.rewards.sample.demoapp.notification

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.core.app.NotificationCompat
import com.google.android.material.textfield.TextInputLayout
import com.zack.rewards.sample.demoapp.databinding.FragmentNotificationDemoBinding
import com.zack.rewards.sample.demoapp.databinding.LayoutMoreContentBinding
import com.zack.rewards.sample.demoapp.nav.InfoFragment
import com.zack.rewards.sample.demoapp.nav.MainActivity
import com.zack.rewards.sample.demoapp.util.ImagePicker
import com.zack.rewards.sample.demoapp.util.toBitmap

/**
 *
 * @author zack.keng
 * Created on 2025/07/10
 * Copyright © 2025 Rakuten Asia. All rights reserved.
 */
class NotificationDemoFragment : InfoFragment() {
    private lateinit var binding: FragmentNotificationDemoBinding

    private val notificationManager: NotificationManager by lazy {
        (requireActivity() as MainActivity).getNotificationManager()
    }

    private val imagePicker: ImagePicker by lazy {
        (requireActivity() as MainActivity).getImagePicker()
    }

    private var notificationPriority = NotificationCompat.PRIORITY_DEFAULT

    override fun createFragmentView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentNotificationDemoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun infoIconClicked() {
        showInfoDialog("This is a demo for different notification types")
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        notificationManager.setNotificationPermissionListener(object :
            NotificationManager.NotificationPermissionListener {
            override fun onPermissionGranted() {
                setButtonStatus(true)
            }

            override fun onPermissionDenied() {
                setButtonStatus(false)
                showInfoDialog("Notification permission is required to use this feature. Please enable it in settings.")
            }
        })
        notificationManager.checkNotificationPermission()
        binding.priorityDefault.isChecked = true
        setListener()
    }

    private fun setListener() {
        binding.buttonBasic.setOnClickListener {
            createBasicNotification()
        }
        binding.buttonExpanded.setOnClickListener {
            createExpandedNotification()
        }
        binding.buttonIntent.setOnClickListener {
            createIntentNotification()
        }
        binding.buttonImage.setOnClickListener {
            createImageNotification()
        }
        binding.priorityRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                binding.priorityDefault.id -> {
                    notificationPriority = NotificationCompat.PRIORITY_DEFAULT
                }

                binding.priorityHigh.id -> {
                    notificationPriority = NotificationCompat.PRIORITY_HIGH
                }

                binding.priorityMax.id -> {
                    notificationPriority = NotificationCompat.PRIORITY_MAX
                }

                binding.priorityLow.id -> {
                    notificationPriority = NotificationCompat.PRIORITY_LOW
                }

                binding.priorityMin.id -> {
                    notificationPriority = NotificationCompat.PRIORITY_MIN
                }
            }
        }
    }

    private fun createExpandedNotification() {
        handleNotificationCreation { title, content ->
            val context = requireContext()
            val moreContentBinding =
                LayoutMoreContentBinding.inflate(LayoutInflater.from(context), null, false)
            val alertDialog = AlertDialog.Builder(context)
                .setView(moreContentBinding.root)
                .setPositiveButton("OK") { _, _ ->
                    val moreContent = try {
                        getText(moreContentBinding.moreContentField)
                    } catch (_: IllegalArgumentException) {
                        content
                    }
                    notificationManager.createExpandedNotification(
                        title,
                        content,
                        moreContent,
                        notificationPriority
                    )
                }
            alertDialog.show()
        }
    }

    private fun createBasicNotification() {
        handleNotificationCreation { title, content ->
            notificationManager.createBasicNotification(title, content, notificationPriority)
        }
    }

    private fun createIntentNotification() {
        handleNotificationCreation { title, content ->
            val intent = Intent(requireContext(), SampleNotificationActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            notificationManager.createIntentNotification(
                title,
                content,
                intent,
                notificationPriority
            )
        }
    }

    private fun createImageNotification() {
        handleNotificationCreation { title, content ->
            imagePicker.setImagePickerListener { imageUri ->
                val bitmap = imageUri.toBitmap(requireContext())
                notificationManager.createImageNotification(
                    title,
                    content,
                    bitmap,
                    notificationPriority
                )
            }
            imagePicker.launchImagePicker()
        }
    }

    private fun getTitleContent(): Pair<String, String> {
        val title = getText(binding.titleField)
        val content = getText(binding.contentField)
        return Pair(title, content)
    }

    private fun getText(layout: TextInputLayout): String {
        val text = layout.editText?.text.toString()
        return if (text.isBlank()) {
            layout.error = "This field cannot be empty"
            throw IllegalArgumentException("Field cannot be empty")
        } else {
            layout.error = null
            text
        }
    }

    private inline fun handleNotificationCreation(
        createNotification: (String, String) -> Unit
    ) {
        try {
            val (title, content) = getTitleContent()
            createNotification(title, content)
        } catch (e: IllegalArgumentException) {
            // Error is already handled in getText
        }
    }

    private fun setButtonStatus(enable: Boolean) {
        binding.buttonBasic.isEnabled = enable
        binding.buttonImage.isEnabled = enable
        binding.buttonExpanded.isEnabled = enable
        binding.buttonIntent.isEnabled = enable
    }
}
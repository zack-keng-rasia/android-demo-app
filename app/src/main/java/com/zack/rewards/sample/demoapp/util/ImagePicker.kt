package com.zack.rewards.sample.demoapp.util

import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts

/**
 *
 * @author zack.keng
 * Created on 2025/07/10
 * Copyright © 2025 Rakuten Asia. All rights reserved.
 */
class ImagePicker(activity: ComponentActivity) {
    private val pickMedia =
        activity.registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            // Handle the selected image URI
            uri?.let {
                // Do something with the selected image
                imagePickerListener?.invoke(it)
            }
        }

    private var imagePickerListener: ((Uri) -> Unit)? = null

    fun setImagePickerListener(listener: ((Uri) -> Unit)?) {
        imagePickerListener = listener
    }

    fun launchImagePicker() {
        pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }
}
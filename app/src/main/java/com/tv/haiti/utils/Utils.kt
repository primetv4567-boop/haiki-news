package com.tv.haiti.utils

import android.app.AlertDialog
import android.app.UiModeManager
import android.content.Context
import android.content.DialogInterface
import android.content.res.Configuration
import android.os.Build
import android.util.Log
import com.tv.network.models.Item
import com.tv.network.models.JsonMain

object Utils {
    var jsonData: ArrayList<Item> = arrayListOf()

    fun showAlertDialog(
        context: Context,
        useTheme: Boolean = true,
        title: String?,
        message: String?,
        positiveButton: String?,
        negativeButton: String?,
        isCancelable: Boolean,
        onPositiveButton: (dialog: DialogInterface?) -> Unit,
        onNegativeButton: (dialog: DialogInterface?) -> Unit
    ) {
        val builder = if (useTheme){
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
                AlertDialog.Builder(context, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            } else {
                AlertDialog.Builder(context)
            }
        } else {
            AlertDialog.Builder(context)
        }
        if (title.isNullOrEmpty().not()){
            builder.setTitle(title)
        }
        builder.setMessage(message)
        builder.setCancelable(isCancelable)
        builder.setNegativeButton(positiveButton) { dialog, _ -> onPositiveButton.invoke(dialog) }
            .setPositiveButton(negativeButton) { dialog, _ -> onNegativeButton.invoke(dialog) }.show()
    }
}
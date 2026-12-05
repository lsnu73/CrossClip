package com.crossclip.app.receiver

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import com.crossclip.app.util.DebugLogger

/**
 * 接收系统选择框的 EXTRA_CHOSEN_COMPONENT 广播，记住用户选定的「打开保存目录」应用。
 * 下次打开目录时由 SaveDirManager 按记录的组件直接调起，不再弹选择框。
 *
 * 必须 Manifest 静态注册：广播在用户做出选择后才发出，此刻发起打开的
 * OpenSaveDirActivity 早已 finish()，动态注册的接收器收不到。
 */
class OpenDirChoiceReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val chosen = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(Intent.EXTRA_CHOSEN_COMPONENT, ComponentName::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra<ComponentName>(Intent.EXTRA_CHOSEN_COMPONENT)
        } ?: return
        context.getSharedPreferences("cross_clip_config", Context.MODE_PRIVATE).edit()
            .putString("open_dir_package", chosen.packageName)
            .putString("open_dir_activity", chosen.className)
            .apply()
        DebugLogger.log("OPEN_SAVE_DIR", "已记住打开保存目录的应用: ${chosen.flattenToShortString()}")
    }
}
package com.example.bvtnviewweb;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

/**
 * Box khởi động xong -> tự mở màn hình xem web.
 * <p>
 * Android 10+ chặn mở Activity từ nền, nên phải cấp quyền "hiển thị trên ứng dụng khác"
 * một lần cho mỗi box:
 *   adb shell appops set com.example.bvtnviewweb SYSTEM_ALERT_WINDOW allow
 */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (Intent.ACTION_BOOT_COMPLETED.equals(action)
                || "android.intent.action.QUICKBOOT_POWERON".equals(action)) {

            String url = context.getSharedPreferences(MainActivity.SHARED_PREFS, Context.MODE_PRIVATE)
                    .getString("text", "").trim();
            if (url.isEmpty()) return; // chưa cấu hình URL thì không tự mở

            Log.i("BVTNViewWeb", "Boot completed -> mở ViewActivity");
            Intent i = new Intent(context, ViewActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            context.startActivity(i);
        }
    }
}

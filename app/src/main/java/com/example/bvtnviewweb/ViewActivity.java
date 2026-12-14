package com.example.bvtnviewweb;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import org.mozilla.geckoview.GeckoResult;
import org.mozilla.geckoview.GeckoRuntime;
import org.mozilla.geckoview.GeckoRuntimeSettings;
import org.mozilla.geckoview.GeckoSession;
import org.mozilla.geckoview.GeckoSessionSettings;
import org.mozilla.geckoview.GeckoView;
import org.mozilla.geckoview.WebRequestError;

public class ViewActivity extends AppCompatActivity {

    private static final String TAG = "BVTNViewWeb";
    private static final String TEXT = "text";

    private static final int TIME_INTERVAL = 2000;   // bấm Back 2 lần trong 2s để thoát
    private static final long RETRY_DELAY = 10_000;  // mất mạng: tự tải lại sau 10s

    // Mỗi tiến trình chỉ được tạo MỘT GeckoRuntime
    private static GeckoRuntime sRuntime;

    private GeckoSession session;
    private String url;
    private long mBackPressed;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable retryLoad = () -> {
        if (session != null && url != null) {
            Log.i(TAG, "Tải lại: " + url);
            session.loadUri(url);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Màn hình treo tường: không cho box tắt màn hình
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_view);
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                handleBackPressed();
            }
        });

        url = getSharedPreferences(MainActivity.SHARED_PREFS, MODE_PRIVATE)
                .getString(TEXT, "").trim();
        if (url.isEmpty()) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }
        // Người dùng nhập thiếu http:// thì tự thêm
        if (!url.matches("(?i)^[a-z][a-z0-9+.-]*://.*")) {
            url = "http://" + url;
        }

        GeckoView geckoView = findViewById(R.id.geckoView);

        GeckoRuntime runtime = getRuntime();

        GeckoSessionSettings sessionSettings = new GeckoSessionSettings.Builder()
                .usePrivateMode(false)          // giữ cookie => không bị đá ra trang login
                .useTrackingProtection(false)
                // Giả lập trình duyệt máy tính để Grafana/Zabbix hiện bố cục đầy đủ
                .userAgentMode(GeckoSessionSettings.USER_AGENT_MODE_DESKTOP)
                .build();

        session = new GeckoSession(sessionSettings);
        session.setNavigationDelegate(new GeckoSession.NavigationDelegate() {
            @Nullable
            @Override
            public GeckoResult<String> onLoadError(@NonNull GeckoSession s,
                                                   @Nullable String uri,
                                                   @NonNull WebRequestError error) {
                Log.w(TAG, "Lỗi tải trang (" + error.code + "), thử lại sau 10s");
                handler.removeCallbacks(retryLoad);
                handler.postDelayed(retryLoad, RETRY_DELAY);
                return null; // hiện trang lỗi mặc định trong lúc chờ
            }
        });
        session.setContentDelegate(new GeckoSession.ContentDelegate() {
            @Override
            public void onCrash(@NonNull GeckoSession s) {
                // Tiến trình nội dung bị crash -> mở lại phiên
                Log.e(TAG, "Content process crash, mở lại");
                recreate();
            }
        });

        session.open(runtime);
        geckoView.setSession(session);
        session.loadUri(url);
    }

    /** Tạo GeckoRuntime một lần duy nhất, kèm extension phóng to/thu nhỏ. */
    private GeckoRuntime getRuntime() {
        if (sRuntime == null) {
            GeckoRuntimeSettings settings = new GeckoRuntimeSettings.Builder()
                    .javaScriptEnabled(true)
                    .consoleOutput(false)
                    .build();
            sRuntime = GeckoRuntime.create(getApplicationContext(), settings);

            // Extension tích hợp sẵn: thanh nút - % + Vừa 1:1 (app/src/main/assets/zoomext)
            sRuntime.getWebExtensionController()
                    .ensureBuiltIn("resource://android/assets/zoomext/", "zoom@bvtn.local")
                    .accept(
                            ext -> Log.i(TAG, "Đã nạp extension zoom"),
                            e -> Log.e(TAG, "Không nạp được extension zoom", e));
        }
        return sRuntime;
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemUi();
    }

    /** Ẩn thanh trạng thái + thanh điều hướng (toàn màn hình thật sự). */
    private void hideSystemUi() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        controller.hide(WindowInsetsCompat.Type.systemBars());
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // Phím MENU trên remote: tải lại trang
        if (keyCode == KeyEvent.KEYCODE_MENU) {
            if (session != null) session.reload();
            Toast.makeText(this, R.string.reloading, Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    private void handleBackPressed() {
        if (mBackPressed + TIME_INTERVAL > System.currentTimeMillis()) {
            startActivity(new Intent(ViewActivity.this, LoginActivity.class));
            finish();
        } else {
            Toast.makeText(ViewActivity.this,
                    R.string.back_to_settings, Toast.LENGTH_SHORT).show();
        }
        mBackPressed = System.currentTimeMillis();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(retryLoad);
        if (session != null) {
            session.close();
            session = null;
        }
        super.onDestroy();
    }
}

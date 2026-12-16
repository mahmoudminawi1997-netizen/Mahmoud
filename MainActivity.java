package ps.pef.sandooq;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.*;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import android.net.Uri;

public class MainActivity extends Activity {
    private WebView web;
    private FrameLayout root;
    private static final String HOME = "https://e.pef.ps/ar/Jobs";
    private static final int NOTIFY_PERMISSION = 41;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(8,47,58));
        getWindow().setNavigationBarColor(Color.rgb(8,47,58));
        showSplash();
        createNotificationChannel();
        requestNotificationPermission();
        new Handler(Looper.getMainLooper()).postDelayed(() -> showWebView(state), 900);
    }

    private void showSplash() {
        FrameLayout splash = new FrameLayout(this);
        splash.setBackgroundColor(Color.rgb(8,47,58));
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER);
        TextView mark = new TextView(this);
        mark.setText("PEF");
        mark.setTextColor(Color.rgb(226,190,105));
        mark.setTextSize(42);
        mark.setGravity(Gravity.CENTER);
        mark.setTypeface(null, 1);
        TextView title = new TextView(this);
        title.setText("صندوق التشغيل");
        title.setTextColor(Color.WHITE);
        title.setTextSize(25);
        title.setGravity(Gravity.CENTER);
        content.addView(mark);
        content.addView(title);
        splash.addView(content, new FrameLayout.LayoutParams(-1,-1));
        setContentView(splash);
    }

    private void showWebView(Bundle state) {
        root = new FrameLayout(this);
        web = new WebView(this);
        web.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setLoadsImagesAutomatically(true);
        web.getSettings().setSupportZoom(true);
        web.getSettings().setBuiltInZoomControls(false);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if ("e.pef.ps".equals(uri.getHost()) || "pef.ps".equals(uri.getHost())) return false;
                startActivity(new Intent(Intent.ACTION_VIEW, uri));
                return true;
            }
        });
        web.setWebChromeClient(new WebChromeClient());
        root.addView(web, new FrameLayout.LayoutParams(-1,-1));

        Button refresh = new Button(this);
        refresh.setText("تحديث");
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(
            dp(76), dp(46), Gravity.BOTTOM | Gravity.LEFT);
        p.setMargins(dp(12),0,0,dp(14));
        root.addView(refresh,p);
        refresh.setOnClickListener(v -> web.reload());

        setContentView(root);
        if (state != null) web.restoreState(state);
        if (web.getUrl() == null) web.loadUrl(HOME);
        enterImmersiveMode();
    }

    private int dp(int value) { return (int)(value * getResources().getDisplayMetrics().density); }

    private void enterImmersiveMode() {
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
            View.SYSTEM_UI_FLAG_FULLSCREEN |
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(
                "jobs", "إشعارات الوظائف", NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("تنبيهات فرص العمل الجديدة");
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTIFY_PERMISSION);
        }
    }

    @Override public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        if (web != null) web.saveState(out);
        super.onSaveInstanceState(out);
    }

    @Override public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus && web != null) enterImmersiveMode();
    }
}

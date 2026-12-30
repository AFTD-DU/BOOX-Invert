package cn.aftd.booxinvert;

import android.app.Activity;
import android.os.Bundle;
import android.provider.Settings;
import android.content.Intent;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String KEY = "accessibility_display_inversion_enabled";
    private TextView status;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        buildUi();
        refreshStatus();
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(28), dp(24), dp(24));
        root.setBackgroundColor(0xFFF4F4F1);
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("文石黑白反转");
        title.setTextSize(27);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(0xFF171717);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("BOOX INVERT  ·  墨水屏辅助工具");
        sub.setTextSize(12);
        sub.setTextColor(0xFF666666);
        sub.setPadding(0, dp(6), 0, dp(24));
        root.addView(sub);

        status = new TextView(this);
        status.setTextSize(18);
        status.setTypeface(null, Typeface.BOLD);
        status.setTextColor(0xFF202020);
        status.setPadding(dp(16), dp(18), dp(16), dp(18));
        status.setBackgroundColor(0xFFFFFFFF);
        root.addView(status, new LinearLayout.LayoutParams(-1, -2));

        Button toggle = button("切换黑白反转");
        toggle.setOnClickListener(v -> toggleInvert());
        addButton(root, toggle);

        Button refresh = button("刷新状态");
        refresh.setOnClickListener(v -> refreshStatus());
        addButton(root, refresh);

        Button settings = button("打开系统无障碍设置");
        settings.setOnClickListener(v -> openAccessibilitySettings());
        addButton(root, settings);

        TextView heading = new TextView(this);
        heading.setText("首次使用 · ADB 授权");
        heading.setTextSize(17);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setTextColor(0xFF171717);
        heading.setPadding(0, dp(26), 0, dp(8));
        root.addView(heading);

        TextView help = new TextView(this);
        help.setText("普通安装不会自动获得系统设置权限。若要让应用直接切换全局反色，请将文石设备连接到电脑并开启 USB 调试，在 Windows 命令行执行：\n\nadb shell pm grant cn.aftd.booxinvert android.permission.WRITE_SECURE_SETTINGS\n\n授权后返回本应用，点击“刷新状态”再切换。不同文石固件可能不支持此系统设置键；若失败，请使用系统无障碍设置中的“颜色反转”。");
        help.setTextSize(14);
        help.setTextColor(0xFF444444);
        help.setLineSpacing(dp(4), 1f);
        root.addView(help);

        TextView note = new TextView(this);
        note.setText("说明：本工具尝试调用 Android 系统全局颜色反转开关，不会对文石固件兼容性作未经验证的保证。");
        note.setTextSize(12);
        note.setTextColor(0xFF777777);
        note.setPadding(0, dp(22), 0, 0);
        root.addView(note);
        setContentView(scroll);
    }

    private Button button(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        return b;
    }

    private void addButton(LinearLayout root, Button b) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(54));
        p.topMargin = dp(12);
        root.addView(b, p);
    }

    private void refreshStatus() {
        try {
            int value = Settings.Secure.getInt(getContentResolver(), KEY, 0);
            status.setText(value == 1 ? "当前状态：全局反色已开启" : "当前状态：全局反色未开启");
        } catch (Exception e) {
            status.setText("暂时无法读取系统反色状态");
        }
    }

    private void toggleInvert() {
        try {
            int old = Settings.Secure.getInt(getContentResolver(), KEY, 0);
            boolean ok = Settings.Secure.putInt(getContentResolver(), KEY, old == 1 ? 0 : 1);
            if (!ok) throw new SecurityException("系统拒绝写入设置");
            refreshStatus();
            Toast.makeText(this, "已发送系统反色切换指令", Toast.LENGTH_SHORT).show();
        } catch (SecurityException e) {
            Toast.makeText(this, "尚未获得权限。请按下方 ADB 步骤授权，或到系统设置手动开启。", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "当前系统不支持直接切换，请使用系统无障碍设置。", Toast.LENGTH_LONG).show();
        }
    }

    private void openAccessibilitySettings() {
        try {
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
        } catch (Exception e) {
            Toast.makeText(this, "无法打开系统设置", Toast.LENGTH_SHORT).show();
        }
    }

    @Override protected void onResume() {
        super.onResume();
        if (status != null) refreshStatus();
    }
}

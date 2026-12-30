package br.gnz.iptv;

import android.os.Build;
import android.os.Bundle;
import android.view.ViewGroup.MarginLayoutParams;
import android.view.WindowManager;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import com.getcapacitor.BridgeActivity;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

public class MainActivity extends BridgeActivity {
    private boolean cheia = false;

    @Override
    public void onCreate(Bundle estado) {
        registerPlugin(Tela.class);
        super.onCreate(estado);
        // sem margens na tela cheia, inclusive na área da câmera
        ViewCompat.setOnApplyWindowInsetsListener(getBridge().getWebView(), (v, todos) -> {
            Insets i = todos.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            MarginLayoutParams m = (MarginLayoutParams) v.getLayoutParams();
            m.setMargins(cheia ? 0 : i.left, cheia ? 0 : i.top, cheia ? 0 : i.right, cheia ? 0 : i.bottom);
            v.setLayoutParams(m);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    @Override
    public void onWindowFocusChanged(boolean temFoco) {
        super.onWindowFocusChanged(temFoco);
        if (temFoco && cheia) aplicar();
    }

    private void aplicar() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            WindowManager.LayoutParams p = getWindow().getAttributes();
            p.layoutInDisplayCutoutMode = cheia
                ? WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                : WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT;
            getWindow().setAttributes(p);
        }
        WindowCompat.setDecorFitsSystemWindows(getWindow(), !cheia);
        WindowInsetsControllerCompat c = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        c.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        if (cheia) c.hide(WindowInsetsCompat.Type.systemBars());
        else c.show(WindowInsetsCompat.Type.systemBars());
        ViewCompat.requestApplyInsets(getBridge().getWebView());
    }

    @CapacitorPlugin(name = "Tela")
    public static class Tela extends Plugin {
        @PluginMethod
        public void cheia(PluginCall chamada) {
            MainActivity a = (MainActivity) getActivity();
            a.runOnUiThread(() -> {
                a.cheia = Boolean.TRUE.equals(chamada.getBoolean("ligar", false));
                a.aplicar();
                chamada.resolve();
            });
        }
    }
}

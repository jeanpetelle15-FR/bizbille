package ca.bizbille.jeu;

import android.os.Bundle;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    /** Ce que le jeu peut demander à l'appli, sous le nom « BZNative » : garder l'écran allumé, ou permettre la veille. Rien d'autre. */
    public class Natif {
        @JavascriptInterface
        public void ecran(final boolean allume) {
            runOnUiThread(() -> garderAllume(allume));
        }
    }

    private void garderAllume(boolean allume) {
        if (allume) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // au départ, l'écran reste allumé ; le jeu permet la veille à l'accueil et dans les menus, et la bloque pendant une partie (wakeMaj)
        garderAllume(true);
        if (getBridge() != null) getBridge().getWebView().addJavascriptInterface(new Natif(), "BZNative"); // (null : pas de WebView sur ce téléphone)
    }
}

package ca.bizbille.jeu;

import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    private static final int LETTRES_MAX = 130; // en %

    /** Ce que le jeu peut demander à l'appli, sous le nom « BZNative » : garder l'écran allumé (ou permettre la veille), et savoir si le téléphone est chaud. Rien d'autre. */
    public class Natif {
        @JavascriptInterface
        public void ecran(final boolean allume) {
            runOnUiThread(() -> garderAllume(allume));
        }

        /** À quel point le téléphone est chaud, d'après Android : 0, frais (ou on ne sait pas) ; 100, si chaud qu'Android le ralentit beaucoup. Le jeu fait alors moins d'images par seconde (partie 10 bis). */
        @JavascriptInterface
        public int chaleur() {
            int c = 0;
            try {
                PowerManager p = (PowerManager) getSystemService(POWER_SERVICE);
                if (p == null) return 0;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    int etat = p.getCurrentThermalStatus(); // 0 : rien ; 1 : léger ; 2 : modéré ; 3 : sévère…
                    if (etat > 0) c = 70 + 10 * etat;
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    float part = p.getThermalHeadroom(0); // 1 : le seuil « sévère » (NaN : on ne sait pas, ou on l'a demandé il y a moins d'une seconde)
                    if (!Float.isNaN(part)) c = Math.max(c, Math.round(part * 100));
                }
            } catch (Exception e) {
                return c; // un téléphone qui ne sait pas répondre : on fait comme s'il était frais
            }
            return c;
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
        // les grosses lettres du téléphone (Réglages, Taille de la police) : le jeu les suit, jusqu'à 130 % (au-delà, des boutons sortiraient de l'écran). Le bandeau des scores, lui, garde sa taille (TZ, partie 1 du jeu)
        if (getBridge() != null) {
            WebSettings r = getBridge().getWebView().getSettings();
            if (r.getTextZoom() > LETTRES_MAX) r.setTextZoom(LETTRES_MAX);
        }
    }
}

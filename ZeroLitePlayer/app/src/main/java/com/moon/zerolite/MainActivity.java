package com.moon.zerolite;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class MainActivity extends AppCompatActivity {
    private EditText urlInput;
    private PlayerView playerView;
    private WebView webView;
    private ExoPlayer player;
    private LinearLayout root;
    private TextView status;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(16,24,39));
        getWindow().setNavigationBarColor(Color.rgb(16,24,39));
        buildUi();
        handleIntent(getIntent());
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + .5f); }
    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color); return t;
    }
    private void buildUi() {
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(Color.rgb(12,18,30));
        root.setPadding(dp(16),dp(18),dp(16),dp(12)); setContentView(root);
        TextView brand = text("ZERO LITE", 25, Color.WHITE); brand.setGravity(Gravity.CENTER); brand.setTypeface(null,1);
        root.addView(brand,new LinearLayout.LayoutParams(-1,dp(48)));
        TextView subtitle = text("Facebook video player",14,Color.rgb(155,170,194)); subtitle.setGravity(Gravity.CENTER);
        root.addView(subtitle,new LinearLayout.LayoutParams(-1,dp(28)));
        urlInput = new EditText(this); urlInput.setSingleLine(false); urlInput.setMinLines(2); urlInput.setTextSize(14);
        urlInput.setHint("Collez le lien vidéo Facebook ici…"); urlInput.setHintTextColor(Color.GRAY); urlInput.setTextColor(Color.WHITE);
        urlInput.setPadding(dp(12),dp(10),dp(12),dp(10)); urlInput.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(55,75,105)));
        root.addView(urlInput,new LinearLayout.LayoutParams(-1,dp(76)));
        LinearLayout actions = new LinearLayout(this); actions.setOrientation(LinearLayout.HORIZONTAL); actions.setPadding(0,dp(10),0,dp(10));
        Button play = button("▶  LIRE"); play.setOnClickListener(v -> playLink(urlInput.getText().toString().trim()));
        Button paste = button("COLLER"); paste.setOnClickListener(v -> {
            android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
            if(cm!=null && cm.hasPrimaryClip() && cm.getPrimaryClip().getItemCount()>0) urlInput.setText(cm.getPrimaryClip().getItemAt(0).coerceToText(this));
            else Toast.makeText(this,"Presse-papiers vide",Toast.LENGTH_SHORT).show();
        });
        actions.addView(play,new LinearLayout.LayoutParams(0,dp(48),1));
        LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(0,dp(48),1); pp.leftMargin=dp(8); actions.addView(paste,pp);
        root.addView(actions);
        status=text("Prêt à lire une vidéo",13,Color.rgb(155,170,194)); status.setPadding(0,dp(4),0,dp(8)); root.addView(status);
        playerView = new PlayerView(this); playerView.setUseController(true); playerView.setBackgroundColor(Color.BLACK);
        root.addView(playerView,new LinearLayout.LayoutParams(-1,0,1));
        webView = new WebView(this); webView.setVisibility(View.GONE); webView.setBackgroundColor(Color.BLACK);
        WebSettings ws=webView.getSettings(); ws.setJavaScriptEnabled(true); ws.setDomStorageEnabled(true); ws.setMediaPlaybackRequiresUserGesture(false);
        ws.setUserAgentString("Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/120.0 Mobile Safari/537.36");
        webView.setWebChromeClient(new WebChromeClient()); webView.setWebViewClient(new WebViewClient());
        root.addView(webView,new LinearLayout.LayoutParams(-1,0,1));
        TextView foot=text("Les vidéos privées ou protégées peuvent nécessiter une connexion Facebook.",11,Color.rgb(125,143,169)); foot.setGravity(Gravity.CENTER); foot.setPadding(0,dp(8),0,0); root.addView(foot);
    }
    private Button button(String label) {
        Button b=new Button(this); b.setText(label); b.setTextColor(Color.WHITE); b.setTextSize(13); b.setAllCaps(false);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(23,105,255))); return b;
    }
    private void handleIntent(Intent i) {
        if(i==null)return; String value=null;
        if(Intent.ACTION_SEND.equals(i.getAction())) value=i.getStringExtra(Intent.EXTRA_TEXT);
        else if(Intent.ACTION_VIEW.equals(i.getAction()) && i.getData()!=null) value=i.getData().toString();
        if(value!=null){ urlInput.setText(value); }
    }
    private boolean isFacebook(String s) {
        try { String h=Uri.parse(s).getHost(); return h!=null && (h.equalsIgnoreCase("facebook.com") || h.endsWith(".facebook.com") || h.equalsIgnoreCase("fb.watch")); }
        catch(Exception e){return false;}
    }
    private void playLink(String url) {
        if(url.isEmpty()){Toast.makeText(this,"Entrez un lien vidéo",Toast.LENGTH_SHORT).show();return;}
        if(!url.startsWith("https://") && !url.startsWith("http://")){Toast.makeText(this,"Lien invalide",Toast.LENGTH_SHORT).show();return;}
        releasePlayer();
        if(isFacebook(url)) {
            playerView.setVisibility(View.GONE); webView.setVisibility(View.VISIBLE);
            try {
                String embed="https://www.facebook.com/plugins/video.php?href="+URLEncoder.encode(url,"UTF-8")+"&show_text=0&width=500";
                status.setText("Ouverture du lecteur Facebook…"); webView.loadUrl(embed);
            } catch(Exception e){ status.setText("Impossible d'ouvrir ce lien"); }
        } else {
            webView.setVisibility(View.GONE); playerView.setVisibility(View.VISIBLE);
            try {
                player=new ExoPlayer.Builder(this).build(); playerView.setPlayer(player);
                player.setMediaItem(MediaItem.fromUri(Uri.parse(url))); player.prepare(); player.play();
                status.setText("Lecture du flux vidéo");
                player.addListener(new Player.Listener(){ @Override public void onPlayerError(androidx.media3.common.PlaybackException error){runOnUiThread(()->status.setText("Erreur de lecture : format ou lien non pris en charge"));} });
            } catch(Exception e){status.setText("Lien vidéo non pris en charge");}
        }
    }
    private void releasePlayer(){ if(player!=null){player.release();player=null;} playerView.setPlayer(null); }
    @Override protected void onNewIntent(Intent intent){super.onNewIntent(intent);setIntent(intent);handleIntent(intent);}
    @Override protected void onDestroy(){releasePlayer();if(webView!=null)webView.destroy();super.onDestroy();}
}

package time.precious;

import android.app.*;
import android.app.job.*;
import android.content.*;
import android.os.Bundle;
import android.provider.Settings;
import android.webkit.*;

public class Main extends Activity {
    WebView view;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        view = new WebView(this);
        view.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r){return true;}
        });
        view.getSettings().setJavaScriptEnabled(true);
        view.getSettings().setDomStorageEnabled(true);
        view.getSettings().setBlockNetworkLoads(true);
        view.getSettings().setAllowContentAccess(false);
        view.addJavascriptInterface(this,"Device");
        view.setOnApplyWindowInsetsListener((v,i)->{
            v.setPadding(0,i.getSystemWindowInsetTop(),0,i.getSystemWindowInsetBottom());
            return i;
        });
        setContentView(view);
        view.loadUrl("file:///android_asset/index.html");
    }
    @JavascriptInterface public void settings(){
        runOnUiThread(()->startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));
    }
    @JavascriptInterface public String history(){
        return Archive.allowed(this)?getSharedPreferences("time",0).getString("days","{}"):"null";
    }
    @Override public void onResume(){
        super.onResume();
        JobScheduler jobs=getSystemService(JobScheduler.class);
        if(Archive.allowed(this)&&jobs.getPendingJob(1)==null)
            jobs.schedule(new JobInfo.Builder(1,new ComponentName(this,Archive.class))
                .setPersisted(true).setPeriodic(21600000L).build());
        new Thread(()->{
            Archive.collect(this);
            runOnUiThread(()->view.evaluateJavascript("window.refresh && refresh()",null));
        }).start();
    }
}

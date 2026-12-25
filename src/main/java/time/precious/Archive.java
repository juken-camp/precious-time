package time.precious;

import android.app.*;
import android.app.job.*;
import android.app.usage.*;
import android.content.*;
import java.time.*;
import org.json.*;
import static android.app.usage.UsageEvents.Event.*;

public class Archive extends JobService {
    static boolean allowed(Context c){
        return c.getSystemService(AppOpsManager.class).unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,android.os.Process.myUid(),c.getPackageName())==AppOpsManager.MODE_ALLOWED;
    }
    public boolean onStartJob(JobParameters p){
        new Thread(()->{collect(this);jobFinished(p,false);}).start();
        return true;
    }
    public boolean onStopJob(JobParameters p){return true;}

    static synchronized void collect(Context c){
        if(!allowed(c))return;
        try {
            SharedPreferences store=c.getSharedPreferences("time",0);
            JSONObject days=new JSONObject(store.getString("days","{}"));
            long end=System.currentTimeMillis(), cursor=store.getLong("until",end-30L*86400000);
            if(end<=cursor)return;
            UsageEvents events=c.getSystemService(UsageStatsManager.class).queryEvents(cursor,end);
            if(events==null)return;
            UsageEvents.Event e=new UsageEvents.Event();
            boolean lit=store.getBoolean("lit",false);
            String app=store.getString("app","");
            ZoneId zone=ZoneId.systemDefault();
            while(true){
                boolean more=events.getNextEvent(e);
                long at=more?e.getTimeStamp():end;
                while(cursor<at&&(lit||!app.isEmpty())){
                    LocalDate date=Instant.ofEpochMilli(cursor).atZone(zone).toLocalDate();
                    long next=Math.min(at,date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli());
                    JSONObject d=row(days,date);
                    if(lit)d.put("ms",d.getLong("ms")+next-cursor);
                    if(!app.isEmpty())add(d,app,next-cursor,0);
                    cursor=next;
                }
                if(!more)break;
                cursor=at;
                JSONObject d=row(days,Instant.ofEpochMilli(at).atZone(zone).toLocalDate());
                switch(e.getEventType()){
                    case SCREEN_INTERACTIVE: lit=true;d.put("w",d.getInt("w")+1);break;
                    case KEYGUARD_HIDDEN: d.put("o",d.getInt("o")+1);break;
                    case DEVICE_SHUTDOWN: case DEVICE_STARTUP: case SCREEN_NON_INTERACTIVE:
                        lit=false;app="";break;
                    case ACTIVITY_RESUMED: app=e.getPackageName();add(d,app,0,1);break;
                    case ACTIVITY_PAUSED: if(app.equals(e.getPackageName()))app="";break;
                }
            }
            store.edit().putString("days",days.toString()).putLong("until",end)
                .putBoolean("lit",lit).putString("app",app).commit();
        }catch(Exception error){android.util.Log.e("TIME","Archive failed",error);}
    }
    static JSONObject row(JSONObject days,LocalDate date)throws JSONException{
        String key=date.toString();
        if(!days.has(key))days.put(key,new JSONObject().put("ms",0).put("w",0).put("o",0).put("apps",new JSONObject()));
        return days.getJSONObject(key);
    }
    static void add(JSONObject d,String app,long ms,int n)throws JSONException{
        JSONObject apps=d.getJSONObject("apps");
        JSONArray a=apps.optJSONArray(app);
        if(a==null)a=new JSONArray();
        apps.put(app,a.put(0,a.optLong(0)+ms).put(1,a.optInt(1)+n));
    }
}

package ru.onermain.vpn;
import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.net.Uri;
import android.widget.RemoteViews;
public class ControlWidget extends AppWidgetProvider{
 public void onUpdate(Context c,AppWidgetManager manager,int[] ids){
 String pkg=c.getPackageName();
 RemoteViews v=new RemoteViews(pkg,c.getResources().getIdentifier("widget","layout",pkg));
 for(String a:new String[]{"connect","disconnect"}){
 Intent i=new Intent(c,Main.class).setAction(Intent.ACTION_VIEW).setData(Uri.parse("oner://"+a));
 v.setOnClickPendingIntent(c.getResources().getIdentifier(a,"id",pkg),PendingIntent.getActivity(c,0,i,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
 }
 manager.updateAppWidget(ids,v);
 }
}

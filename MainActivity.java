package com.awf.apartmentmanager;

import android.app.*;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {
    LinearLayout root, content;
    final int bg=Color.rgb(12,17,27), panel=Color.rgb(25,34,49), gold=Color.rgb(238,180,66), muted=Color.rgb(177,188,204);
    final String[] homes={"Alta Street Apartment","Del Perro Heights","Eclipse Towers","Integrity Way"};
    final String[] prices={"$120,000","$185,000","$250,000","$310,000"};
    final String[] desc={"Compact city apartment with a clean modern finish.","Ocean-side residence with a wide city view.","Premium high-rise living with a private lounge.","Quiet luxury residence close to downtown."};
    boolean[] owned=new boolean[4];
    SharedPreferences prefs;
    int garageSlots;

    public void onCreate(Bundle b){super.onCreate(b); prefs=getSharedPreferences("properties",0); load(); showHome();}
    void load(){for(int i=0;i<4;i++) owned[i]=prefs.getBoolean("home"+i,false); garageSlots=prefs.getInt("slots",0);}
    void save(){for(int i=0;i<4;i++) prefs.edit().putBoolean("home"+i,owned[i]).apply(); prefs.edit().putInt("slots",garageSlots).apply();}
    TextView txt(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setPadding(16,12,16,12);return t;}
    void shell(String page){
        root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(bg);
        TextView h=txt("LOS SANTOS  /  "+page,17,gold);h.setTypeface(null,Typeface.BOLD);root.addView(h);
        ScrollView sc=new ScrollView(this);content=new LinearLayout(this);content.setOrientation(1);content.setPadding(14,8,14,22);sc.addView(content);
        root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout nav=new LinearLayout(this);nav.setBackgroundColor(panel);
        navButton(nav,"HOME",this::showHome);navButton(nav,"HOMES",this::showHomes);navButton(nav,"GARAGE",this::showGarage);
        root.addView(nav);setContentView(root);
    }
    void navButton(LinearLayout bar,String label,Runnable r){Button b=new Button(this);b.setText(label);b.setTextSize(10);b.setOnClickListener(v->r.run());bar.addView(b,new LinearLayout.LayoutParams(0,56,1));}
    void card(String title,String sub,String action,Runnable run){
        LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(8,7,8,10);box.setBackgroundColor(panel);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,8,0,8);
        TextView a=txt(title,18,Color.WHITE);a.setTypeface(null,Typeface.BOLD);box.addView(a);box.addView(txt(sub,14,muted));
        Button btn=new Button(this);btn.setText(action);btn.setOnClickListener(v->run.run());box.addView(btn);content.addView(box,lp);
    }
    int count(){int n=0;for(boolean b:owned)if(b)n++;return n;}
    void showHome(){
        shell("PROPERTY DASHBOARD");content.addView(txt("YOUR LOS SANTOS",27,Color.WHITE));content.addView(txt("Manage apartments, interiors and vehicle spaces.",14,muted));
        card("MY PROPERTIES",count()+" owned apartment(s)","VIEW PROPERTIES",this::showHomes);
        card("PERSONAL GARAGE",garageSlots+" vehicle slot(s) unlocked","OPEN GARAGE",this::showGarage);
        card("INTERIOR TOUR","Open a purchased property to view its room layout.","BROWSE HOMES",this::showHomes);
        content.addView(txt("Standalone fan-made demo. Purchases are saved on this device. Not affiliated with Rockstar Games.",12,Color.GRAY));
    }
    void showHomes(){
        shell("APARTMENT COLLECTION");content.addView(txt("CHOOSE YOUR PROPERTY",22,Color.WHITE));
        for(int i=0;i<homes.length;i++){final int n=i;card(homes[i],desc[i]+"\nPrice: "+prices[i],owned[i]?"OPEN PROPERTY":"VIEW / PURCHASE",()->property(n));}
    }
    void property(int n){
        shell("PROPERTY DETAILS");content.addView(txt(homes[n],24,Color.WHITE));content.addView(txt(desc[n],15,muted));
        content.addView(txt("PRICE  "+prices[n],18,gold));
        if(owned[n]){
            card("APARTMENT INTERIOR","Living room • Kitchen • Bedroom • Bathroom","TAKE INTERIOR TOUR",()->interior(n));
            card("PRIVATE GARAGE","2 vehicle spaces included","OPEN GARAGE",this::showGarage);
        }else card("PURCHASE PROPERTY","Demo purchase only. No real payment will be made.","CONFIRM PURCHASE",()->new AlertDialog.Builder(this).setTitle("Purchase "+homes[n]+"?").setMessage("Buy this property in the demo?").setNegativeButton("CANCEL",null).setPositiveButton("BUY",(d,w)->{owned[n]=true;garageSlots+=2;save();property(n);}).show());
    }
    void interior(int n){
        shell("INTERIOR TOUR");content.addView(txt(homes[n].toUpperCase(),21,Color.WHITE));content.addView(txt("VIRTUAL FLOOR PLAN",13,gold));
        String[][] rooms={{"LIVING ROOM","Sofa • TV • City window"},{"KITCHEN","Counter • Cabinets • Dining area"},{"BEDROOM","Bed • Wardrobe • Side table"},{"BATHROOM","Shower • Sink • Mirror"}};
        for(String[] room:rooms)card(room[0],room[1],"ROOM SELECTED",()->new AlertDialog.Builder(this).setTitle(room[0]).setMessage("This is a room preview in the apartment demo.").setPositiveButton("OK",null).show());
        card("BACK TO PROPERTY","Return to property management.","PROPERTY DETAILS",()->property(n));
    }
    void showGarage(){
        shell("PERSONAL GARAGE");content.addView(txt("VEHICLE STORAGE",23,Color.WHITE));content.addView(txt("Unlocked spaces: "+garageSlots,17,gold));
        if(garageSlots==0)card("NO GARAGE AVAILABLE","Purchase an apartment to unlock two vehicle spaces.","BROWSE APARTMENTS",this::showHomes);
        else {for(int i=1;i<=garageSlots;i++){ final int slot=i; card("VEHICLE SLOT "+slot,"Empty parking space • Los Santos","SLOT AVAILABLE",()->new AlertDialog.Builder(this).setTitle("Vehicle slot "+slot).setMessage("Vehicle storage is a visual demo feature. It does not read or modify GTA V files.").setPositiveButton("OK",null).show()); }}
    }
}

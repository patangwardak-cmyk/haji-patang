package com.hajipatang.app;

import android.app.*;
import android.os.*;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import android.content.*;
import java.util.*;

public class MainActivity extends Activity {
    LinearLayout layout;
    int green = Color.rgb(25,170,105);
    int dark = Color.rgb(20,25,30);

    TextView text(String s,int size,int color) {
        TextView t=new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER); t.setPadding(12,18,12,18);
        return t;
    }

    Button button(String s) {
        Button b=new Button(this);
        b.setText(s); b.setTextSize(17); b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(green));
        return b;
    }

    void show(String s) {
        new AlertDialog.Builder(this).setMessage(s)
        .setPositiveButton("سمه ده",null).show();
    }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(dark);
        getWindow().setNavigationBarColor(dark);

        ScrollView scroll=new ScrollView(this);
        scroll.setBackgroundColor(dark);
        layout=new LinearLayout(this);
        layout.setOrientation(1);
        layout.setPadding(20,25,20,25);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);
        layout.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        layout.addView(text("🛡️ حاجي پتنګ",30,green));
        layout.addView(text("WHATSAPP PROTECTOR",15,Color.WHITE));
        layout.addView(text("خوندي او اسانه راپورونه",18,Color.LTGRAY));

        Button pin=button("🔐 د PIN جوړول");
        Button country=button("🌍 د نمبر هېواد پېژندل");
        Button report=button("📝 د ځورونې راپور ثبتول");
        Button records=button("📋 ثبت شوي راپورونه");
        Button official=button("🛡️ رسمي شکایت لارښوونې");
        Button channel=button("📢 زموږ چینل");

        layout.addView(pin);
        layout.addView(country);
        layout.addView(report);
        layout.addView(records);
        layout.addView(official);
        layout.addView(channel);

        pin.setOnClickListener(v->show("د PIN ساتنه به په راتلونکي پړاو کې بشپړه شي."));

        country.setOnClickListener(v->{
            EditText input=new EditText(this);
            input.setHint("+93");
            new AlertDialog.Builder(this).setTitle("د موبایل نړیوال کوډ")
            .setView(input).setPositiveButton("پېژندل",(d,w)->{
                String n=input.getText().toString().replace(" ","");
                String result="هېواد ونه پېژندل شو.";
                if(n.startsWith("+93")) result="🇦🇫 افغانستان";
                else if(n.startsWith("+98")) result="🇮🇷 ایران";
                else if(n.startsWith("+92")) result="🇵🇰 پاکستان";
                else if(n.startsWith("+91")) result="🇮🇳 هند";
                else if(n.startsWith("+31")) result="🇳🇱 هالنډ";
                else if(n.startsWith("+44")) result="🇬🇧 برېتانیا";
                else if(n.startsWith("+49")) result="🇩🇪 جرمني";
                show(result);
            }).setNegativeButton("لغوه",null).show();
        });

        report.setOnClickListener(v->{
            LinearLayout box=new LinearLayout(this);
            box.setOrientation(1);
            EditText number=new EditText(this);
            number.setHint("د نمبر شمېره");
            EditText reason=new EditText(this);
            reason.setHint("د راپور موضوع");
            box.addView(number); box.addView(reason);
            new AlertDialog.Builder(this).setTitle("راپور ثبتول")
            .setView(box).setPositiveButton("ثبت",(d,w)->{
                String n=number.getText().toString().trim();
                String r=reason.getText().toString().trim();
                if(n.isEmpty()||r.isEmpty()) show("ټول معلومات ولیکه.");
                else {
                    getPreferences(0).edit().putString("report",
                    n+" | "+r+" | "+new Date().toString()).apply();
                    show("راپور په دې موبایل کې ثبت شو. WhatsApp ته نه دی لېږل شوی.");
                }
            }).setNegativeButton("لغوه",null).show();
        });

        records.setOnClickListener(v->{
            String r=getPreferences(0).getString("report","");
            show(r.isEmpty()?"تر اوسه راپور نشته.":r);
        });

        official.setOnClickListener(v->show(
        "۱. د اړوند کس چټ خلاص کړه.\n۲. د پروفایل معلومات وګوره.\n۳. Report وټاکه.\n۴. یوازې رښتینی شکایت ثبت کړه.\n\nدا اپ په خپله راپور نه لېږي او حساب نه بندوي."));

        channel.setOnClickListener(v->{
            Intent i=new Intent(Intent.ACTION_VIEW,
            android.net.Uri.parse("https://whatsapp.com/channel/0029Vb9y2ekHltY8v0ah1s10"));
            startActivity(i);
        });

        layout.addView(text("جوړوونکی: مجتبي امینی",14,Color.LTGRAY));
        scroll.addView(layout);
        setContentView(scroll);
    }
}

package com.hajipatang.app;

import android.app.*;
import android.os.*;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import android.content.*;
import java.util.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.security.MessageDigest;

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


    String pinHash(String pin, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(pin.toCharArray(), salt, 60000, 256);
        byte[] result = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
                .generateSecret(spec).getEncoded();
        spec.clearPassword();
        return android.util.Base64.encodeToString(result, android.util.Base64.NO_WRAP);
    }

    void savePin(String pin) {
        try {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);
            String hash = pinHash(pin, salt);
            getPreferences(0).edit()
                .putString("pin_salt", android.util.Base64.encodeToString(salt, android.util.Base64.NO_WRAP))
                .putString("pin_hash", hash).apply();
            show("PIN په بریالیتوب جوړ شو. 🛡️");
        } catch (Exception e) {
            show("د PIN جوړولو پر مهال ستونزه رامنځته شوه.");
        }
    }


    void showPinForm() {
        EditText first=new EditText(this);
        first.setHint("نوی PIN (۴ تر ۸ عددونه)");
        first.setInputType(2);
        EditText confirm=new EditText(this);
        confirm.setHint("PIN بیا ولیکه");
        confirm.setInputType(2);
        LinearLayout box=new LinearLayout(this);
        box.setOrientation(1);
        box.setPadding(24,8,24,8);
        box.addView(first);
        box.addView(confirm);
        new AlertDialog.Builder(this).setTitle("🔐 د PIN جوړول")
        .setView(box).setPositiveButton("ثبتول",(d,w)->{
            String a=first.getText().toString();
            String c=confirm.getText().toString();
            if(!a.matches("[0-9]{4,8}")) show("PIN باید له ۴ تر ۸ عددونو وي.");
            else if(!a.equals(c)) show("دواړه PINونه سره برابر نه دي.");
            else savePin(a);
        }).setNegativeButton("لغوه",null).show();
    }

    boolean verifyPin(String pin) {
        try {
            String saved = getPreferences(0).getString("pin_hash", "");
            String saltText = getPreferences(0).getString("pin_salt", "");
            if (saved.isEmpty() || saltText.isEmpty()) return false;
            byte[] salt = android.util.Base64.decode(saltText, android.util.Base64.NO_WRAP);
            byte[] expected = android.util.Base64.decode(saved, android.util.Base64.NO_WRAP);
            byte[] actual = android.util.Base64.decode(pinHash(pin, salt), android.util.Base64.NO_WRAP);
            return MessageDigest.isEqual(expected, actual);
        } catch (Exception e) {
            return false;
        }
    }

    void requestUnlock() {
        String saved = getPreferences(0).getString("pin_hash", "");
        String saltText = getPreferences(0).getString("pin_salt", "");
        if (saved.isEmpty() || saltText.isEmpty()) return;

        EditText input = new EditText(this);
        input.setHint("خپل PIN ولیکه");
        input.setInputType(2);

        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle("🔐 د حاجي پتنګ ساتنه")
            .setMessage("د اپ خلاصولو لپاره PIN ولیکه.")
            .setView(input)
            .setCancelable(false)
            .setPositiveButton("خلاصول", null)
            .setNegativeButton("وتل", (d,w) -> finish())
            .create();

        dialog.setOnShowListener(v -> dialog.getButton(-1).setOnClickListener(view -> {
            try {
                byte[] salt = android.util.Base64.decode(saltText, android.util.Base64.NO_WRAP);
                byte[] expected = android.util.Base64.decode(saved, android.util.Base64.NO_WRAP);
                byte[] actual = android.util.Base64.decode(
                    pinHash(input.getText().toString(), salt), android.util.Base64.NO_WRAP);
                if (MessageDigest.isEqual(expected, actual)) {
                    dialog.dismiss();
                } else {
                    input.setText("");
                    input.setError("PIN ناسم دی");
                }
            } catch (Exception e) {
                input.setError("تایید ممکن نه شو");
            }
        }));
        dialog.show();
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
        Button official=button("🛡️ شرکت ته رسمي شکایت");
        Button otherNumber=button("📱 بل نمبر په WhatsApp کې خلاصول");
        Button unban=button("🔓 زما بند شوی WhatsApp حساب خلاص کړئ");
        Button channel=button("📢 زموږ چینل");

        layout.addView(pin);
        layout.addView(country);
        layout.addView(report);
        layout.addView(records);
        layout.addView(official);
        layout.addView(otherNumber);
        layout.addView(unban);
        layout.addView(channel);

        pin.setOnClickListener(v->{
            String saved = getPreferences(0).getString("pin_hash", "");
            if (!saved.isEmpty()) {
                EditText oldPin = new EditText(this);
                oldPin.setHint("اوسنی PIN ولیکه");
                oldPin.setInputType(2);
                new AlertDialog.Builder(this).setTitle("🔐 د اوسني PIN تایید")
                .setView(oldPin)
                .setPositiveButton("تایید",(d,w)->{
                    if (verifyPin(oldPin.getText().toString())) {
                        showPinForm();
                    } else {
                        show("اوسنی PIN ناسم دی. PIN بدل نه شو.");
                    }
                }).setNegativeButton("لغوه",null).show();
            } else {
                showPinForm();
            }
        });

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
                    SharedPreferences prefs = getPreferences(0);
                    String oldReports = prefs.getString("reports", "");
                    if (oldReports.isEmpty()) {
                        oldReports = prefs.getString("report", "");
                    }
                    String entry = n+" | "+r+" | "+new Date().toString();
                    String allReports = oldReports.isEmpty() ? entry : oldReports+"\n\n"+entry;
                    prefs.edit().putString("reports", allReports).remove("report").apply();
                    show("راپور په بریالیتوب ثبت شو. ټول پخواني راپورونه هم خوندي دي. WhatsApp ته نه دی لېږل شوی.");
                }
            }).setNegativeButton("لغوه",null).show();
        });

        records.setOnClickListener(v->{
            SharedPreferences prefs = getPreferences(0);
            String r = prefs.getString("reports", "");
            if (r.isEmpty()) r = prefs.getString("report", "");
            show(r.isEmpty()?"تر اوسه راپور نشته.":r);
        });

        official.setOnClickListener(v->{
            Intent i=new Intent(Intent.ACTION_VIEW,
            android.net.Uri.parse("https://www.whatsapp.com/contact/?subject=messenger"));
            startActivity(i);
        });

        otherNumber.setOnClickListener(v->{
            EditText input=new EditText(this);
            input.setHint("د هېواد کوډ سره نمبر، لکه 937XXXXXXXX");
            input.setInputType(3);
            new AlertDialog.Builder(this).setTitle("بل نمبر خلاصول")
            .setView(input).setPositiveButton("WhatsApp خلاص کړه",(d,w)->{
                String n=input.getText().toString().replaceAll("[^0-9]","");
                if(n.length()<8 || n.length()>15 || n.startsWith("0")){
                    show("سم نړیوال نمبر ولیکه، د هېواد کوډ هم ورسره شامل کړه.");
                    return;
                }
                Intent i=new Intent(Intent.ACTION_VIEW,
                android.net.Uri.parse("https://wa.me/"+n));
                startActivity(i);
            }).setNegativeButton("لغوه",null).show();
        });

        unban.setOnClickListener(v->{
            EditText input=new EditText(this);
            input.setHint("نړیوال نمبر، لکه 937XXXXXXXX");
            input.setInputType(3);
            new AlertDialog.Builder(this).setTitle("د بند شوي حساب بیاکتنه")
            .setMessage("خپل بند شوی WhatsApp نمبر ولیکه.")
            .setView(input).setPositiveButton("اعتراض چمتو کړه",(d,w)->{
                String n=input.getText().toString().replaceAll("[^0-9]","");
                if(n.length()<8 || n.length()>15 || n.startsWith("0")){
                    show("سم نړیوال نمبر ولیکه، د هېواد کوډ هم ورسره شامل کړه.");
                    return;
                }
                String message="Dear WhatsApp Support Team,\\n\\n"+
                "My WhatsApp account associated with +"+n+
                " has been blocked. I kindly request a review of this decision. "+
                "If this block was made by mistake, please restore my account. "+
                "I will follow WhatsApp's Terms of Service.\\n\\n"+
                "Thank you.";
                Intent i=new Intent(Intent.ACTION_VIEW,
                android.net.Uri.parse("https://www.whatsapp.com/contact/?subject=messenger"));
                i.putExtra(Intent.EXTRA_TEXT,message);
                try {
                    startActivity(i);
                } catch (Exception e) {
                    show("د WhatsApp رسمي ملاتړ پاڼه نه شوه پرانیستل کېدای.");
                }
            }).setNegativeButton("لغوه",null).show();
        });

        channel.setOnClickListener(v->{
            Intent i=new Intent(Intent.ACTION_VIEW,
            android.net.Uri.parse("https://whatsapp.com/channel/0029Vb9y2ekHltY8v0ah1s10"));
            startActivity(i);
        });

        layout.addView(text("جوړوونکی: مجتبي امینی",14,Color.LTGRAY));
        scroll.addView(layout);
        setContentView(scroll);
        requestUnlock();
    }
}

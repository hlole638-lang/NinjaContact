package com.nabil.ninjacontact;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import java.util.Locale;

public class MainActivity extends Activity {
    private String rawNumber = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        handleIncomingNumber(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIncomingNumber(intent);
    }

    private void handleIncomingNumber(Intent intent) {
        Uri data = intent == null ? null : intent.getData();
        if (data != null) {
            rawNumber = data.getSchemeSpecificPart();
            if (rawNumber == null) rawNumber = "";
            showChoices();
        } else {
            new AlertDialog.Builder(this)
                .setTitle("Ninja Contact")
                .setMessage("افتح التطبيق من زر الاتصال داخل نينجا لاستقبال الرقم.")
                .setPositiveButton("حسناً", (d, w) -> finish())
                .show();
        }
    }

    private String digitsOnly(String value) {
        return value.replaceAll("[^0-9]", "");
    }

    private String toInternationalNumber(String value) {
        String n = digitsOnly(value);
        // تحويل أرقام الجوال السعودية المحلية إلى الصيغة الدولية.
        if (n.startsWith("05") && n.length() == 10) return "966" + n.substring(1);
        if (n.startsWith("5") && n.length() == 9) return "966" + n;
        if (n.startsWith("00966")) return n.substring(2);
        return n;
    }

    private void showChoices() {
        String display = rawNumber.replace("%20", " ").trim();
        new AlertDialog.Builder(this)
            .setTitle("التواصل مع: " + display)
            .setItems(new String[]{"اتصال هاتفي", "واتساب", "نسخ الرقم"}, (dialog, which) -> {
                if (which == 0) {
                    Intent call = new Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", rawNumber, null));
                    startActivity(call);
                    finish();
                } else if (which == 1) {
                    String number = toInternationalNumber(rawNumber);
                    if (number.isEmpty()) {
                        Toast.makeText(this, "الرقم غير صالح", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String url = "https://wa.me/" + number;
                    Intent wa = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    try {
                        startActivity(wa);
                    } catch (Exception e) {
                        Toast.makeText(this, "تعذر فتح واتساب", Toast.LENGTH_LONG).show();
                    }
                    finish();
                } else if (which == 2) {
                    android.content.ClipboardManager clipboard =
                        (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                    clipboard.setPrimaryClip(android.content.ClipData.newPlainText("phone", rawNumber));
                    Toast.makeText(this, "تم نسخ الرقم", Toast.LENGTH_SHORT).show();
                    finish();
                }
            })
            .setOnCancelListener(d -> finish())
            .show();
    }
}

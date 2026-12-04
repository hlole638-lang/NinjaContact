
package com.nabil.ninjacontact;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.widget.Toast;

public class MainActivity extends Activity {

    private String phone = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        receiveNumber(getIntent());
    }

    private void receiveNumber(Intent intent) {
        Uri data = intent.getData();

        if (data == null) {
            Toast.makeText(this, "افتح التطبيق من نينجا", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        phone = data.getSchemeSpecificPart();
        showOptions();
    }

    private void showOptions() {
        new AlertDialog.Builder(this)
            .setTitle("اختر طريقة التواصل")
            .setItems(new String[]{
                "اتصال هاتفي",
                "واتساب",
                "نسخ الرقم"
            }, (dialog, which) -> {

                if (which == 0) {
                    Intent call = new Intent(
                        Intent.ACTION_DIAL,
                        Uri.parse("tel:" + phone)
                    );
                    startActivity(call);

                } else if (which == 1) {
                    String number = phone.replaceAll("[^0-9]", "");

                    if (number.startsWith("05") && number.length() == 10)
                        number = "966" + number.substring(1);
                    else if (number.startsWith("5") && number.length() == 9)
                        number = "966" + number;

                    Intent wa = new Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://wa.me/" + number)
                    );
                    startActivity(wa);

                } else {
                    ClipboardManager clipboard =
                        (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);

                    clipboard.setPrimaryClip(
                        ClipData.newPlainText("phone", phone)
                    );

                    Toast.makeText(this, "تم نسخ الرقم", Toast.LENGTH_SHORT).show();
                }

                finish();
            })
            .show();
    }
}

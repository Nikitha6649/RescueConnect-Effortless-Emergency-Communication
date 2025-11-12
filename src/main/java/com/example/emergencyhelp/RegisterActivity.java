package com.example.emergencyhelp;

import android.Manifest;
import android.annotation.TargetApi;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.emergencyhelp.Util.CheckInternet;
import com.example.emergencyhelp.Util.Constants;
import com.example.emergencyhelp.Util.PermissionUtils;
import com.example.emergencyhelp.Util.SPHelper;

public class RegisterActivity extends AppCompatActivity {

    private static final int PERMISSION_READ_STORAGE = 100;
    EditText nameEdit, phoneEdit, emailEdit, emergencyEdit;
    String nameString, phoneString, emailString, emergencyString;
    int GPSoff;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //   checkPermission();
        String get_register_data = SPHelper.GetData(RegisterActivity.this, Constants.SP_NAME);
        if (get_register_data == null) {

        } else {
            NavigateToHome();
        }
        setContentView(R.layout.activity_register);
        permissionChecking();
        initialize();
        try {
            GPSoff = Settings.Secure.getInt(getContentResolver(),Settings.Secure.LOCATION_MODE);
        } catch (Settings.SettingNotFoundException e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (GPSoff==0){
            openGps();
        }
    }

    private void initialize() {

        nameEdit = findViewById(R.id.nameEditText);
        phoneEdit = findViewById(R.id.mobileEditText);
        emailEdit = findViewById(R.id.emailEditText);
        emergencyEdit = findViewById(R.id.emergencyEditText);

        nameEdit.setSingleLine(true);
        phoneEdit.setSingleLine(true);
        emailEdit.setSingleLine(true);
        emergencyEdit.setSingleLine(true);

    }

    private boolean getData() {

        nameString = nameEdit.getText().toString();
        phoneString = phoneEdit.getText().toString();
        emailString = emailEdit.getText().toString();
        emergencyString = emergencyEdit.getText().toString();

        if (nameString.length() > 0 && phoneString.length() > 0 && emailString.length() > 0 && emergencyString.length() > 0) {
            return true;
        }

        return false;
    }

    private void openGps() {
        AlertDialog.Builder builder;
        // Get Location Manager and check for GPS & Network location services
        LocationManager lm = (LocationManager) getSystemService(LOCATION_SERVICE);
        if (!lm.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                !lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
            // Build the alert dialog
            builder = new AlertDialog.Builder(this);
            builder.setTitle("Location Services Not Active");
            builder.setCancelable(false);
            builder.setMessage("Please enable Location Services and Internet");
            builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                @TargetApi(Build.VERSION_CODES.KITKAT)
                @RequiresApi(api = Build.VERSION_CODES.KITKAT)
                public void onClick(DialogInterface dialogInterface, int i) {
                    // Show location settings when the user acknowledges the alert dialog
                        Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                        startActivity(intent);
                }
            });
            Dialog alertDialog = builder.create();
            alertDialog.setCanceledOnTouchOutside(false);
            alertDialog.show();
        }
    }

    public void registerImplementation(View view) {
        if (CheckInternet.isNetworkAvailable(RegisterActivity.this)) {

            if (getData()) {
                if (emailString.contains("@")) {
                    SPHelper.SaveData(RegisterActivity.this, Constants.SP_NAME, nameString);
                    SPHelper.SaveData(RegisterActivity.this, Constants.SP_MOBILE, phoneString);
                    SPHelper.SaveData(RegisterActivity.this, Constants.SP_EMAIL, emailString);
                    SPHelper.SaveData(RegisterActivity.this, Constants.SP_EMERGENCY_MESSAGE, emergencyString);

                    Toast.makeText(RegisterActivity.this, "Successfully register", Toast.LENGTH_LONG).show();

                    NavigateToHome();

                } else
                    Toast.makeText(RegisterActivity.this, "Please enter valid email", Toast.LENGTH_LONG).show();

            } else
                Toast.makeText(RegisterActivity.this, "Fields must not be empty", Toast.LENGTH_LONG).show();
        } else {

            CheckInternet.display(RegisterActivity.this);
        }

    }

    public void NavigateToHome() {
        startActivity(new Intent(RegisterActivity.this, HomeActivity.class));

    }

    private void permissionChecking() {
        if (PermissionUtils.requestPermission(this, 3, Manifest.permission.READ_CONTACTS, Manifest.permission.ACCESS_NETWORK_STATE, Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.SEND_SMS, Manifest.permission.CALL_PHONE)) {

        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        finish();
    }

    public void checkPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS) !=
                PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{
                            Manifest.permission.ACCESS_NETWORK_STATE, Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.SEND_SMS, Manifest.permission.CALL_PHONE
                    }, PERMISSION_READ_STORAGE);
        }
    }
}

package com.example.emergencyhelp;

import android.Manifest;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.Settings;
import android.telephony.SmsManager;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.example.emergencyhelp.Contact.ContactModel;
import com.example.emergencyhelp.Contact.ContactsDB;
import com.example.emergencyhelp.LocalStorage.SaveLocalData;
import com.example.emergencyhelp.Util.Constants;
import com.example.emergencyhelp.Util.SPHelper;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.location.LocationListener;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;

import java.util.List;

public class HomeActivity extends AppCompatActivity implements GoogleApiClient.ConnectionCallbacks, GoogleApiClient.OnConnectionFailedListener {

    ListView dialogList;
    // String[] needArray = {"Call", "Message", "Share"};

    String[] needArray = {"Call", "Message"};
    List<ContactModel> contactModelsList;
    ContactsDB contactsDB;
    Location mLastLocation, updatedLocation;
    private GoogleApiClient mGoogleApiClient;
    private LocationRequest mLocationRequest;
    String lat, lon;
    SaveLocalData saveLocalData;
    int GPSoff;
    private static final int VIDEO_CAPTURE = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        contactsDB = new ContactsDB(HomeActivity.this);
        saveLocalData = new SaveLocalData(HomeActivity.this);
        IntentFilter filter = new IntentFilter(Intent.ACTION_SCREEN_ON);
        filter.addAction(Intent.ACTION_SCREEN_OFF);
        MyReceiver mReceiver = new MyReceiver(HomeActivity.this);
        registerReceiver(mReceiver, filter);
        try {
            GPSoff = Settings.Secure.getInt(getContentResolver(), Settings.Secure.LOCATION_MODE);
        } catch (Settings.SettingNotFoundException e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        buildGoogleApiClient();
        if (GPSoff == 0) {
            openGps();
        }
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(HomeActivity.this);
        alertDialog.setCancelable(false);
        alertDialog.setTitle("If you are in danger click on OK to send message");
        alertDialog.setPositiveButton("Ok", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String locationUri = "http://maps.google.com/maps?saddr=" + "" + "" + "" + "&daddr=" + lat + "," + lon;
                contactModelsList = contactsDB.getAllCotacts();
                String message = SPHelper.GetData(HomeActivity.this, Constants.SP_EMERGENCY_MESSAGE);
                if (contactModelsList.size() > 0) {
                    for (int i = 0; i < contactModelsList.size(); i++) {
                        SmsManager manager = SmsManager.getDefault();
                        manager.sendTextMessage(contactModelsList.get(i).getPhone(), null, message + " " + locationUri, null, null);
                        System.out.println("Contact Data: " + contactModelsList.get(i).getPhone() + " " + locationUri);
                    }
                } else {
                    Toast.makeText(HomeActivity.this, "No contacts added", Toast.LENGTH_LONG).show();
                }
            }
        });
        alertDialog.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
     //   alertDialog.show();

    }

    public void helpImplementation(View view) {

        final Dialog dialog = new Dialog(HomeActivity.this);
        dialog.setContentView(R.layout.need_help);
        dialog.setTitle("Select option");
        dialogList = (ListView) dialog.findViewById(R.id.helpList);
        ArrayAdapter<String> arrayAdapter = new ArrayAdapter<String>(HomeActivity.this, android.R.layout.simple_list_item_1, needArray);
        dialogList.setAdapter(arrayAdapter);
        dialogList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                String locationUri = "http://maps.google.com/maps?saddr=" + "" + "" + "" + "&daddr=" + lat + "," + lon;

                contactModelsList = contactsDB.getAllCotacts();

                if (position == 0) {
                    if (contactModelsList.size() > 0) {
                        for (int i = 0; i < contactModelsList.size(); i++) {

                            Intent intent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + contactModelsList.get(i).getPhone()));
                            if (ActivityCompat.checkSelfPermission(HomeActivity.this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
                                // TODO: Consider calling
                                //    ActivityCompat#requestPermissions
                                // here to request the missing permissions, and then overriding
                                //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                //                                          int[] grantResults)
                                // to handle the case where the user grants the permission. See the documentation
                                // for ActivityCompat#requestPermissions for more details.
                                return;
                            }
                            startActivity(intent);
                        }
                    }
                } else if (position == 1) {

                    String message = SPHelper.GetData(HomeActivity.this, Constants.SP_EMERGENCY_MESSAGE);

                    if (contactModelsList.size() > 0) {
                        for (int i = 0; i < contactModelsList.size(); i++) {
                            SmsManager manager = SmsManager.getDefault();
                            manager.sendTextMessage(contactModelsList.get(i).getPhone(), null, message + " " + locationUri, null, null);
                            System.out.println("Contact Data: " + contactModelsList.get(i).getPhone() + " " + locationUri);
                        }
                    } else {
                        Toast.makeText(HomeActivity.this, "No contacts added", Toast.LENGTH_LONG).show();
                    }

                } /*else if (position == 2) {
                    Intent sharingIntent = new Intent(android.content.Intent.ACTION_SEND);
                    sharingIntent.setType("text/plain");
                    String shareBody = "Im in this location"+locationUri;
                    sharingIntent.putExtra(android.content.Intent.EXTRA_SUBJECT, "Im in danger");
                    sharingIntent.putExtra(android.content.Intent.EXTRA_TEXT, shareBody);
                    startActivity(Intent.createChooser(sharingIntent, "Share via"));
                }*/

                dialog.dismiss();
            }
        });

        dialog.show();
    }

    public void addcontactImplementation(View view) {

        startActivity(new Intent(HomeActivity.this, AddContactsActivity.class));
    }

    public void viewImplementation(View view) {
        startActivity(new Intent(HomeActivity.this, ViewContactsActivity.class));
    }

    @Override
    public void onConnected(Bundle bundle) {
        try {
            mLocationRequest = LocationRequest.create();
            mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
            mLocationRequest.setInterval(500); // Update location every second

            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                // TODO: Consider calling
                //    ActivityCompat#requestPermissions
                // here to request the missing permissions, and then overriding
                //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                //                                          int[] grantResults)
                // to handle the case where the user grants the permission. See the documentation
                // for ActivityCompat#requestPermissions for more details.
                return;
            }
            LocationServices.FusedLocationApi.requestLocationUpdates(mGoogleApiClient, mLocationRequest, new LocationListener() {
                @Override
                public void onLocationChanged(Location location) {
                    updatedLocation = location;

                }
            });

            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                // TODO: Consider calling
                //    ActivityCompat#requestPermissions
                // here to request the missing permissions, and then overriding
                //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                //                                          int[] grantResults)
                // to handle the case where the user grants the permission. See the documentation
                // for ActivityCompat#requestPermissions for more details.
                return;
            }
            mLastLocation = LocationServices.FusedLocationApi.getLastLocation(
                    mGoogleApiClient);
            if (mLastLocation != null) {
                lat = String.valueOf(mLastLocation.getLatitude());
                lon = String.valueOf(mLastLocation.getLongitude());
                saveLocalData.saveValue("LATITUDE", lat);
                saveLocalData.saveValue("LOGITUDE", lon);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onConnectionSuspended(int i) {

    }

    @Override
    public void onConnectionFailed(ConnectionResult connectionResult) {
        buildGoogleApiClient();
        mGoogleApiClient.connect();
    }

    synchronized void buildGoogleApiClient() {
        mGoogleApiClient = new GoogleApiClient.Builder(this)
                .addConnectionCallbacks(this)
                .addOnConnectionFailedListener(this)
                .addApi(LocationServices.API)
                .build();

        mGoogleApiClient.connect();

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
            builder.setMessage("Please enable Location Services and GPS");
            builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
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

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        getMenuInflater().inflate(R.menu.need_help_menu, menu);

        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.settings) {
            startActivity(new Intent(HomeActivity.this, SettingsActivity.class));
        }else if(item.getItemId() == R.id.help) {
            startActivity(new Intent(HomeActivity.this, HelpActivity.class));
        }
        return super.onOptionsItemSelected(item);
    }
}

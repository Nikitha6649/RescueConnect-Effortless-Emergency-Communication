package com.example.emergencyhelp;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.telephony.SmsManager;
import android.widget.Toast;

import com.example.emergencyhelp.Contact.ContactModel;
import com.example.emergencyhelp.Contact.ContactsDB;
import com.example.emergencyhelp.LocalStorage.SaveLocalData;
import com.example.emergencyhelp.Util.Constants;
import com.example.emergencyhelp.Util.SPHelper;

import java.util.List;

public class MyReceiver extends BroadcastReceiver {
    SaveLocalData saveLocalData;
    int clickCount;
    List<ContactModel> contactModelsList;
    ContactsDB contactsDB;

    private Activity activity = null;
    public MyReceiver(Activity activity) {
        this.activity = activity;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        // TODO: This method is called when the BroadcastReceiver is receiving
        // an Intent broadcast.
        saveLocalData = new SaveLocalData(context);
        contactsDB = new ContactsDB(context);
        String locationUri = "http://maps.google.com/maps?saddr=" + "" + "" + "" + "&daddr=" + saveLocalData.getValue("LATITUDE") + "," + saveLocalData.getValue("LOGITUDE");
        clickCount++;
        if (clickCount==3){
            String message = SPHelper.GetData(context, Constants.SP_EMERGENCY_MESSAGE);
            contactModelsList = contactsDB.getAllCotacts();
            if (contactModelsList.size() > 0) {
                for (int i = 0; i < contactModelsList.size(); i++) {
                    SmsManager manager = SmsManager.getDefault();
                    manager.sendTextMessage(contactModelsList.get(i).getPhone(), null, message + " " + locationUri, null, null);
                    System.out.println("Contact Data: " + contactModelsList.get(i).getPhone() + " " + locationUri);
                }
            } else {
                Toast.makeText(context, "No contacts added", Toast.LENGTH_LONG).show();
            }
            clickCount=0;
        }
    }
}

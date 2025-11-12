package com.example.emergencyhelp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.emergencyhelp.Contact.ContactsDB;

public class AddContactsActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_PICK_CONTACTS = 1;
    private static final int PICK_CONTACT = 100;
    private Uri uriContact;
    private String contactID;

    ContactsDB contactsDB;

    String contactNameString = null, contactNumberString = null, mobilenumberString = null;

    EditText contactEdit, mobilenumberEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_contacts);

        contactsDB = new ContactsDB(AddContactsActivity.this);

        contactEdit = findViewById(R.id.contactEdit);
        mobilenumberEdit = findViewById(R.id.mobileEdit);
    }

    public void contactGettingImplementation(View view) {
        // startActivityForResult(new Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI), REQUEST_CODE_PICK_CONTACTS);
        try {
            Uri uri = Uri.parse("content://contacts");
            Intent intent = new Intent(Intent.ACTION_PICK, uri);
            intent.setType(ContactsContract.CommonDataKinds.Phone.CONTENT_TYPE);
            startActivityForResult(intent, PICK_CONTACT);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void submitImplementation(View view) {
        if (contactNameString != null && contactNumberString != null) {
            contactsDB.insertContact(contactNameString, contactNumberString);
            contactEdit.setText("");

            contactNumberString = null;
            contactNumberString = null;

            Toast.makeText(AddContactsActivity.this, "Successfully contact added", Toast.LENGTH_LONG).show();
        }

        mobilenumberString = mobilenumberEdit.getText().toString();

        if (mobilenumberString.length() > 0) {
            contactsDB.insertContact("Unknown", mobilenumberString);
            mobilenumberEdit.setText("");

            mobilenumberString = null;

            Toast.makeText(AddContactsActivity.this, "Successfully contact added", Toast.LENGTH_LONG).show();
        }


    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            switch (requestCode) {
                case PICK_CONTACT:
                    Uri contactData = data.getData();
                    Cursor cursor = managedQuery(contactData, null, null, null, null);
                    cursor.moveToFirst();
                    String number = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER));
                    @SuppressLint("Range") String contactName = cursor.getString(cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME));
                    contactEdit.setText(contactName);
                    contactNameString=contactName;
                    contactNumberString = number;
                    break;
            }
        }
    }
   /* @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE_PICK_CONTACTS && resultCode == RESULT_OK) {
            Log.d("", "Response: " + data.toString());
            uriContact = data.getData();

            contactNameString = retrieveContactName();
            contactNumberString = retrieveContactNumber();
//            retrieveContactPhoto();

            contactEdit.setText(contactNameString);
        }
    }*/

    @SuppressLint("Range")
    private String retrieveContactNumber() {

        String contactNumber = null;

        // getting contacts ID
        Cursor cursorID = getContentResolver().query(uriContact,
                new String[]{ContactsContract.Contacts._ID},
                null, null, null);

        if (cursorID.moveToFirst()) {

            contactID = cursorID.getString(cursorID.getColumnIndex(ContactsContract.Contacts._ID));
        }

        cursorID.close();

        Log.d("", "Contact ID: " + contactID);

        // Using the contact ID now we will get contact phone number
        Cursor cursorPhone = getContentResolver().query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                new String[]{ContactsContract.CommonDataKinds.Phone.NUMBER},

                ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = ? AND " +
                        ContactsContract.CommonDataKinds.Phone.TYPE + " = " +
                        ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE,

                new String[]{contactID},
                null);

        if (cursorPhone.moveToFirst()) {
            contactNumber = cursorPhone.getString(cursorPhone.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER));
        }

        cursorPhone.close();

        Log.d("", "Contact Phone Number: " + contactNumber);

        return contactNumber;
    }

    @SuppressLint("Range")
    private String retrieveContactName() {

        String contactName = null;

        // querying contact data store
        Cursor cursor = getContentResolver().query(uriContact, null, null, null, null);

        if (cursor.moveToFirst()) {

            // DISPLAY_NAME = The display name for the contact.
            // HAS_PHONE_NUMBER =   An indicator of whether this contact has at least one phone number.

            contactName = cursor.getString(cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME));
        }

        cursor.close();

        Log.d("", "Contact Name: " + contactName);

        return contactName;
    }
}

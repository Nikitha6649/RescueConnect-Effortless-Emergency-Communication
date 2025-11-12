package com.example.emergencyhelp;

import android.os.Bundle;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.emergencyhelp.Contact.ContactAdapter;
import com.example.emergencyhelp.Contact.ContactModel;
import com.example.emergencyhelp.Contact.ContactsDB;

import java.util.ArrayList;
import java.util.List;

public class ViewContactsActivity extends AppCompatActivity {

    ListView contactListView;

    ContactsDB contactsDB;

    List<ContactModel> contactModelList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_contacts);

        contactsDB=new ContactsDB(ViewContactsActivity.this);

        contactModelList=new ArrayList<>();

        contactListView= (ListView) findViewById(R.id.contactList);

        contactModelList=contactsDB.getAllCotacts();

        ContactAdapter contactAdapter=new ContactAdapter(ViewContactsActivity.this,contactModelList);

        contactListView.setAdapter(contactAdapter);
    }

}

package com.example.emergencyhelp.Contact;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import android.widget.Toast;

import com.example.emergencyhelp.R;

import java.util.List;

/**
 * Created by Soulstice on 5/7/2017.
 */
public class ContactAdapter extends BaseAdapter {

    Context context;
    List<ContactModel> contactModelList;

    String contactId;

    public ContactAdapter(Context context, List<ContactModel> contactModelList) {
        this.context = context;
        this.contactModelList = contactModelList;
    }

    @Override
    public int getCount() {
        return contactModelList.size();
    }

    @Override
    public Object getItem(int i) {
        return null;
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {

        LayoutInflater layoutInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        view = layoutInflater.inflate(R.layout.contact, null);

        TextView contactnameText = (TextView) view.findViewById(R.id.contactName);
        contactnameText.setText(contactModelList.get(i).getName());

        view.setTag(contactModelList.get(i).getId());
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View view) {

                contactId = view.getTag().toString();

                AlertDialog.Builder alertBuilder = new AlertDialog.Builder(context);
                alertBuilder.setMessage("Do you want to delete contact?");
                alertBuilder.setNegativeButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {

                        int id = Integer.parseInt(contactId);

                        ContactsDB contactsDB = new ContactsDB(context);
                        contactsDB.deleteContact(id);

                        Toast.makeText(context, "Contact deleted sucessfully", Toast.LENGTH_LONG).show();


                    }
                });
                alertBuilder.setPositiveButton("No", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {

                    }
                });

                alertBuilder.show();
            }
        });

        return view;
    }
}

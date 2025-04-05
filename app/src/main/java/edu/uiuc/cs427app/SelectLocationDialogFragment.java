package edu.uiuc.cs427app;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.fragment.app.DialogFragment;


import java.util.ArrayList;
import java.util.HashMap;

import android.util.Log;

public class SelectLocationDialogFragment extends DialogFragment {

    // Interface for activity listener response when user clicks on confirm/cancel dialog buttons
    public interface SelectLocationDialogListener {
        void onSelectLocationDialogPositiveClick(DialogFragment dialog, String cityName);
        void onSelectLocationDialogNegativeClick(DialogFragment dialog);
    }

    private SelectLocationDialogFragment.SelectLocationDialogListener listener;
    private Integer selectedIdx = 0;

    private SharedPreferences LatitudeLongitudePreferences;

    private HashMap<String, String> CityLocation;

    // Creates dialog that allows user to select specific location from top matches
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());

        Bundle args = getArguments();
        if(args == null){
            return builder.create();
        }

        ArrayList<String> cityMatches = getArguments().getStringArrayList("cityMatches");
        if(cityMatches == null){
            return builder.create();
        }

        builder.setTitle("Select City")
                .setSingleChoiceItems(cityMatches.toArray(new CharSequence[0]), -1, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int id) {
                        selectedIdx = id;
                    }
                })
                .setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int id) {
                        listener.onSelectLocationDialogPositiveClick(SelectLocationDialogFragment.this, cityMatches.get(selectedIdx));
                    }
                })
                .setNegativeButton("Cancel", new DialogInterface.OnClickListener(){
                    public void onClick(DialogInterface dialog, int id){
                        listener.onSelectLocationDialogNegativeClick(SelectLocationDialogFragment.this);
                    }
                });

        return builder.create();

    }



    // Attaches activity listener to SelectLocationDialogFragment
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        // Verify that MainActivity implements the callback interface.
        try {
            // Create RemoveLocationDialogListener to send new city name to MainActivity
            listener = (SelectLocationDialogFragment.SelectLocationDialogListener) context;
        } catch (ClassCastException e) {
            // Throw exception because MainActivity doesn't implement the interface
            throw new ClassCastException(getActivity()//activity.toString()
                    + " must implement SelectLocationDialogListener");
        }
    }

}

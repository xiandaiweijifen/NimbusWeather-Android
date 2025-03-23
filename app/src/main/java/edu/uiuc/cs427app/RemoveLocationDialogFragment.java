package edu.uiuc.cs427app;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.content.Context;
import android.app.Dialog;

import java.util.ArrayList;

import androidx.fragment.app.DialogFragment;

public class RemoveLocationDialogFragment extends DialogFragment {

    public interface RemoveLocationDialogListener {
        void onRemoveLocationDialogPositiveClick(DialogFragment dialog, ArrayList<String> removed_locations);
        void onRemoveLocationDialogNegativeClick(DialogFragment dialog);
    }

    private RemoveLocationDialogListener listener;


    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {

        ArrayList<Integer> removedLocationsIndices = new ArrayList<>();  // Locations to remove from locations list
        Bundle args = getArguments();
        ArrayList<String> savedLocations = getArguments().getStringArrayList("saved_locations");


        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle("Select Locations to Remove")
                .setMultiChoiceItems(savedLocations.toArray(new CharSequence[0]), null, new DialogInterface.OnMultiChoiceClickListener(){
                    @Override
                    public void onClick(DialogInterface dialog, int which, boolean isChecked){
                        if (isChecked) {
                            removedLocationsIndices.add(which);
                        }
                        else if (removedLocationsIndices.contains(which)) {
                            removedLocationsIndices.remove(which);
                        }
                    }
                })
                .setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int id) {
                        ArrayList<String> removedLocations = new ArrayList<>();
                        for(int i = 0; i < removedLocationsIndices.size(); i++){
                            removedLocations.add(savedLocations.get(i));
                        }

                        listener.onRemoveLocationDialogPositiveClick(RemoveLocationDialogFragment.this, removedLocations);
                    }
                })
                .setNegativeButton("Cancel", new DialogInterface.OnClickListener(){
                    public void onClick(DialogInterface dialog, int id){
                        listener.onRemoveLocationDialogNegativeClick(RemoveLocationDialogFragment.this);
                    }
                });

        return builder.create();



    }



    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        // Verify that MainActivity implements the callback interface.
        try {
            // Create RemoveLocationDialogListener to send new city name to MainActivity
            listener = (RemoveLocationDialogFragment.RemoveLocationDialogListener) context;
        } catch (ClassCastException e) {
            // Throw exception because NewActivity doesn't implement the interface
            throw new ClassCastException(getActivity()//activity.toString()
                    + " must implement RemoveLocationDialogListener");
        }
    }


}



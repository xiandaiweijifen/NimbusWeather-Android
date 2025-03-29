package edu.uiuc.cs427app;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.content.Context;
import android.app.Dialog;

import java.util.ArrayList;

import androidx.fragment.app.DialogFragment;

public class RemoveLocationDialogFragment extends DialogFragment {

    // Interface for activity listener response when user clicks on confirm/cancel dialog buttons
    public interface RemoveLocationDialogListener {
        void onRemoveLocationDialogPositiveClick(DialogFragment dialog, ArrayList<String> removed_locations);
        void onRemoveLocationDialogNegativeClick(DialogFragment dialog);
    }

    private RemoveLocationDialogListener listener;


    // Creates dialog that allows user to select locations to remove from stored list of locations
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());

        ArrayList<Integer> removedLocationsIndices = new ArrayList<>();  // Locations to remove from locations list
        Bundle args = getArguments();
        if(args == null){
            return builder.create();
        }
        ArrayList<String> savedLocations = getArguments().getStringArrayList("saved_locations");
        if(savedLocations == null){
            return builder.create();
        }

        builder.setTitle("Select Locations to Remove")
                .setMultiChoiceItems(savedLocations.toArray(new CharSequence[0]), null, new DialogInterface.OnMultiChoiceClickListener(){
                    @Override
                    public void onClick(DialogInterface dialog, int which, boolean isChecked){
                        if (isChecked) {
                            removedLocationsIndices.add(which);
                        }
                        else if (removedLocationsIndices.contains(which)) {
                            removedLocationsIndices.remove(Integer.valueOf(which));
                        }
                    }
                })
                .setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int id) {
                        ArrayList<String> removedLocations = new ArrayList<>();
                        for(int i = 0; i < removedLocationsIndices.size(); i++){
                            removedLocations.add(savedLocations.get(removedLocationsIndices.get(i)));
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


    // Attaches activity listener to RemoveLocationDialogFragment
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        // Verify that MainActivity implements the callback interface.
        try {
            // Create RemoveLocationDialogListener to send new city name to MainActivity
            listener = (RemoveLocationDialogFragment.RemoveLocationDialogListener) context;
        } catch (ClassCastException e) {
            // Throw exception because MainActivity doesn't implement the interface
            throw new ClassCastException(getActivity()//activity.toString()
                    + " must implement RemoveLocationDialogListener");
        }
    }


}



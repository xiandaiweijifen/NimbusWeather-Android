package edu.uiuc.cs427app;

import android.app.AlertDialog;
import android.os.Bundle;
import android.content.Context;
import android.app.Dialog;
import android.content.DialogInterface;
import android.widget.EditText;
import android.view.View;
import android.view.LayoutInflater;

import androidx.fragment.app.DialogFragment;


public class NewCityDialogFragment extends DialogFragment {

    public interface NewCityDialogListener {
        void onNewCityDialogPositiveClick(DialogFragment dialog, String city);
        void onNewCityDialogNegativeClick(DialogFragment dialog);
    }

    private NewCityDialogListener listener;
    private EditText editTextCity;


    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_cities, null);
        editTextCity = view.findViewById(R.id.editTextCity);

        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setView(view)
                .setPositiveButton("Confirm", new DialogInterface.OnClickListener(){
                    public void onClick(DialogInterface dialog, int id) {
                        String cityName = editTextCity.getText().toString().trim();
                        listener.onNewCityDialogPositiveClick(NewCityDialogFragment.this, cityName);
                    }
                })
                .setNegativeButton("Cancel", new DialogInterface.OnClickListener(){
                    public void onClick(DialogInterface dialog, int id){
                        listener.onNewCityDialogNegativeClick(NewCityDialogFragment.this);
                    }
                });
        return builder.create();

    }


    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        // Verify that MainActivity implements the callback interface.
        try {
            // Create NewCityDialogListener to send new city name to MainActivity
            listener = (NewCityDialogListener) context;
        } catch (ClassCastException e) {
            // Throw exception because NewActivity doesn't implement the interface
            throw new ClassCastException(getActivity()//activity.toString()
                    + " must implement NewCityDialogListener");
        }
    }




}

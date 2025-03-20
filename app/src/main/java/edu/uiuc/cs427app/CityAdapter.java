package edu.uiuc.cs427app;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import edu.uiuc.cs427app.R;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CityAdapter extends RecyclerView.Adapter<CityAdapter.CityViewHolder> {
    private List<String> cityList;
    private Context context;
    private MainActivity mainActivity;

    public CityAdapter(List<String> cityList, MainActivity mainActivity) {
        this.cityList = cityList;
        this.mainActivity = mainActivity;
    }

    @NonNull
    @Override
    public CityViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.city_item, parent, false);
        return new CityViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CityViewHolder holder, int position) {
        String cityName = cityList.get(position);
        holder.cityName.setText(cityName);

        holder.removeButton.setOnClickListener(v -> {
            mainActivity.removeCity(cityName);
        });
    }

    @Override
    public int getItemCount() {
        return cityList.size();
    }

    public static class CityViewHolder extends RecyclerView.ViewHolder {
        TextView cityName;
        Button removeButton;

        public CityViewHolder(View itemView) {
            super(itemView);
            cityName = itemView.findViewById(R.id.cityName);
            removeButton = itemView.findViewById(R.id.removeButton);
        }
    }
}

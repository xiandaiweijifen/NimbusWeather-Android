package edu.uiuc.cs427app;

import android.content.ContentValues;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import edu.uiuc.cs427app.UserContentProvider;
import edu.uiuc.cs427app.CityAdapter;
import java.util.ArrayList;
import java.util.List;
import edu.uiuc.cs427app.R;

public class MainActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private CityAdapter cityAdapter;
    private List<String> cityList = new ArrayList<>();
    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        cityAdapter = new CityAdapter(cityList, this);
        recyclerView.setAdapter(cityAdapter);

        preferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        loadCities();
    }

    private void loadCities() {
        Cursor cursor = getContentResolver().query(UserContentProvider.CONTENT_URI,
                null, null, null, null);
        if (cursor != null) {
            cityList.clear();
            while (cursor.moveToNext()) {
                int columnIndex = cursor.getColumnIndex("city_name");
                if (columnIndex != -1) {
                    cityList.add(cursor.getString(columnIndex));
                }

            }
            cursor.close();
        }
        cityAdapter.notifyDataSetChanged();
    }

    public void addCity(View view) {
        EditText cityInput = findViewById(R.id.cityInput);
        String cityName = cityInput.getText().toString().trim();
        if (!cityName.isEmpty() && !cityList.contains(cityName)) {
            ContentValues values = new ContentValues();
            values.put("city_name", cityName);
            getContentResolver().insert(UserContentProvider.CONTENT_URI, values);
            loadCities();
            cityInput.setText("");
        }
    }

    public void removeCity(String cityName) {
        getContentResolver().delete(UserContentProvider.CONTENT_URI, "city_name=?", new String[]{cityName});
        loadCities();
    }
}

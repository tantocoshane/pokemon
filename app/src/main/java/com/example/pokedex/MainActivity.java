package com.example.pokedex;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    EditText etPokemon;
    Button btnSearch, btnClear;
    TextView tvName, tvId, tvType;
    TextView tvHp, tvAttack, tvDefense, tvSpAttack, tvSpDefense, tvSpeed;
    ImageView ivPokemon;
    RequestQueue queue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etPokemon = findViewById(R.id.etPokemon);
        btnSearch = findViewById(R.id.btnSearch);
        btnClear = findViewById(R.id.btnClear);
        tvName = findViewById(R.id.tvName);
        tvId = findViewById(R.id.tvId);
        tvType = findViewById(R.id.tvType);
        tvHp = findViewById(R.id.tvHp);
        tvAttack = findViewById(R.id.tvAttack);
        tvDefense = findViewById(R.id.tvDefense);
        tvSpAttack = findViewById(R.id.tvSpAttack);
        tvSpDefense = findViewById(R.id.tvSpDefense);
        tvSpeed = findViewById(R.id.tvSpeed);
        ivPokemon = findViewById(R.id.ivPokemon);

        queue = Volley.newRequestQueue(MainActivity.this);

        btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                getPokemon();
            }
        });
        btnClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                clearData();
            }
        });
    }
    private void getPokemon() {
        String pokemonName = etPokemon.getText().toString().trim().toLowerCase();

        if (pokemonName.equals("")) {
            Toast.makeText(MainActivity.this, "Please enter the Pokemon name", Toast.LENGTH_SHORT).show();
            return;
        }
        String url = "https://pokeapi.co/api/v2/pokemon/" + pokemonName;
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET, url, null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            String name = response.getString("name");
                            int id = response.getInt("id");

                            tvName.setText("Name: " + name.toUpperCase());
                            tvId.setText("Pokedex ID: " + id);

                            JSONArray types = response.getJSONArray("types");
                            JSONObject firstType = types.getJSONObject(0);
                            JSONObject typeInfo = firstType.getJSONObject("type");
                            String typeName = typeInfo.getString("name");
                            tvType.setText("Type: " + typeName);

                            JSONArray stats = response.getJSONArray("stats");
                            tvHp.setText("HP: " + stats.getJSONObject(0).getInt("base_stat"));
                            tvAttack.setText("Attack: " + stats.getJSONObject(1).getInt("base_stat"));
                            tvDefense.setText("Defense: " + stats.getJSONObject(2).getInt("base_stat"));
                            tvSpAttack.setText("Special Attack: " + stats.getJSONObject(3).getInt("base_stat"));
                            tvSpDefense.setText("Special Defense: " + stats.getJSONObject(4).getInt("base_stat"));
                            tvSpeed.setText("Speed: " + stats.getJSONObject(5).getInt("base_stat"));

                            JSONObject sprites = response.getJSONObject("sprites");
                            String imageUrl = sprites.getString("front_default");
                            Glide.with(MainActivity.this)
                                    .load(imageUrl)
                                    .into(ivPokemon);

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(MainActivity.this, "Error parsing data", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(MainActivity.this, "No Pokemon found", Toast.LENGTH_SHORT).show();
                    }
                }
        );
        queue.add(request);
    }
    private void clearData() {
        etPokemon.setText("");
        tvName.setText("Name:");
        tvId.setText("Pokedex ID:");
        tvType.setText("Type:");
        tvHp.setText("HP:");
        tvAttack.setText("Attack:");
        tvDefense.setText("Defense:");
        tvSpAttack.setText("Special Attack:");
        tvSpDefense.setText("Special Defense:");
        tvSpeed.setText("Speed:");
        ivPokemon.setImageResource(R.drawable.pokeball);
    }
}
package com.example.ticketmarket;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    FirebaseFirestore db;
    String uid;
    ArrayList<TicketMarket> ticketMarkets = new ArrayList<>();
    TicketMarketAdapter adapter;
    EditText etArtist, etLocation, etPrice, etDate;
    TextView tvStatus, tvSum;
    ListView lvTickets;
    double sum = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();
        uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        etArtist = findViewById(R.id.etArtist);
        etLocation = findViewById(R.id.etLocation);
        etPrice = findViewById(R.id.etPrice);
        etDate = findViewById(R.id.etDate);
        tvStatus = findViewById(R.id.tvStatus);
        lvTickets = findViewById(R.id.lvTickets);
        tvSum = findViewById(R.id.tvSum);

        adapter = new TicketMarketAdapter(this, ticketMarkets);
        lvTickets.setAdapter(adapter);

        Button btnAdd = findViewById(R.id.btnAdd);
        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addTicket();
            }
        });

        lvTickets.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                TicketMarket ticketMarket = ticketMarkets.get(position);
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("מחיקת משימה")
                        .setMessage("למחוק את \"" + ticketMarket.getArtist() + "\"?")
                        .setPositiveButton("מחיקה", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                deleteTicket(ticketMarket);
                            }
                        })
                        .setNegativeButton("ביטול", null)
                        .show();
                return true;
            }
        });

        Button btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FirebaseAuth.getInstance().signOut();
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        LoadTickets();
    }

    void addTicket() {
        String artist = etArtist.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String priceText = etPrice.getText().toString();
        String date = etDate.getText().toString().trim();


        if (artist.isEmpty()) {
            etArtist.setError("חובה למלא אומן");
            return;
        }
        if (location.isEmpty()) {
            etLocation.setError("חובה למלא מיקום");
            return;
        }

        if (priceText.isEmpty()) {
            etPrice.setError("חובה למלא מחיר");
            return;
        }
        double price = Double.valueOf(priceText);
        if (price < 0) {
            etPrice.setError("מחיר לא הגיוני");
            return;
        }

        if (date.isEmpty()) {
            etArtist.setError("חובה למלא תאריך");
            return;
        }
        Map<String, Object> data = new HashMap<>();
        data.put("artist", artist);
        data.put("location", location);
        data.put("price", price);
        data.put("date", date);

        tvStatus.setText("מוסיף...");
        db.collection("users").document(uid).collection("tickets").add(data)
                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference ref) {
                        etArtist.setText("");
                        etLocation.setText("");
                        etPrice.setText("");
                        etDate.setText("");
                        LoadTickets();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        tvStatus.setText("ההוספה נכשלה: " + e.getMessage());
                    }
                });
    }

    void LoadTickets() {
        tvStatus.setText("טוען...");
        db.collection("users").document(uid).collection("tickets").get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot result) {
                        ticketMarkets.clear();
                        List<DocumentSnapshot> docs = result.getDocuments();
                        for (int i = 0; i < docs.size(); i++) {
                            DocumentSnapshot doc = docs.get(i);
                            String artist = doc.getString("artist");
                            String location = doc.getString("location");
                            Double priceDouble = doc.getDouble("price");
                            String date = doc.getString("date");
                            double price = 0;
                            if (priceDouble != null) {
                                price = priceDouble;
                                sum += priceDouble;
                            }
                            TicketMarket ticketMarket = new TicketMarket(artist, location, price, date);
                            ticketMarket.setId(doc.getId());
                            ticketMarkets.add(ticketMarket);
                        }
                        adapter.notifyDataSetChanged();
                        tvStatus.setText("הופעות: " + ticketMarkets.size());
                        tvSum.setText("סכום כל ההזמנות: " + sum);
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        tvStatus.setText("הטעינה נכשלה: " + e.getMessage());
                    }
                });
    }

    void deleteTicket(TicketMarket ticketMarket) {
        db.collection("users").document(uid).collection("tickets").document(ticketMarket.getId()).delete()
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        Toast.makeText(MainActivity.this, "נמחק", Toast.LENGTH_SHORT).show();
                        LoadTickets();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        tvStatus.setText("המחיקה נכשלה: " + e.getMessage());
                    }
                });
    }
}
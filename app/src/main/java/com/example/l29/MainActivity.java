package com.example.l29;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    EditText nameInput, quantityInput;
    Button addButton, clearButton;
    RecyclerView recyclerView;

    DatabaseHelper db;
    ProductAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        nameInput = findViewById(R.id.productNameInput);
        quantityInput = findViewById(R.id.productQuantityInput);
        addButton = findViewById(R.id.addProductButton);
        clearButton = findViewById(R.id.clearListButton);
        recyclerView = findViewById(R.id.recyclerView);

        db = new DatabaseHelper(this);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProductAdapter(db.getAllProducts());
        recyclerView.setAdapter(adapter);

        addButton.setOnClickListener(v -> addProduct());
        clearButton.setOnClickListener(v -> showDialog());
    }

    private void addProduct() {
        String name = nameInput.getText().toString().trim();
        String qtyStr = quantityInput.getText().toString();

        if (name.isEmpty()) {
            Toast.makeText(this, R.string.error_name, Toast.LENGTH_SHORT).show();
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(qtyStr);
            if (quantity <= 0) throw new Exception();
        } catch (Exception e) {
            Toast.makeText(this, R.string.error_quantity, Toast.LENGTH_SHORT).show();
            return;
        }

        db.addProduct(name, quantity);
        adapter.updateList(db.getAllProducts());

        nameInput.setText("");
        quantityInput.setText("");
    }

    private void showDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_title)
                .setMessage(R.string.dialog_message)
                .setPositiveButton(R.string.yes, (d, w) -> {
                    db.clearAll();
                    adapter.updateList(db.getAllProducts());
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
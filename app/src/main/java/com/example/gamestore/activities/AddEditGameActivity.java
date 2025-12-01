package com.example.gamestore.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.gamestore.R;
import com.example.gamestore.database.DBHelper;
import com.example.gamestore.model.Game;

public class AddEditGameActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;

    private EditText etTitle, etDescription, etPrice, etCategory, etImageUrl;
    private Button btnSave, btnSelectImage;
    private ImageView ivGameImage;

    private DBHelper dbHelper;
    private String currentImagePath = "";
    private String mode;
    private int gameId;
    private Game currentGame;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_game);

        dbHelper = new DBHelper(this);

        mode = getIntent().getStringExtra("mode");
        gameId = getIntent().getIntExtra("game_id", -1);

        initViews();
        setupMode();
    }

    private void initViews() {
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etPrice = findViewById(R.id.etPrice);
        etCategory = findViewById(R.id.etCategory);
        etImageUrl = findViewById(R.id.etImageUrl);

        btnSave = findViewById(R.id.btnSave);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        ivGameImage = findViewById(R.id.ivGameImage);

        etImageUrl.setVisibility(View.GONE);

        btnSelectImage.setOnClickListener(v -> showImageOptions());
        btnSave.setOnClickListener(v -> saveGame());
    }

    // ===========================
    // FIX TERPENTING‼️
    // Load data saat EDIT
    // ===========================
    private void setupMode() {

        if ("edit".equals(mode) && gameId != -1) {

            currentGame = dbHelper.getGameById(gameId);

            if (currentGame != null) {

                etTitle.setText(currentGame.getTitle());
                etDescription.setText(currentGame.getDescription());
                etPrice.setText(String.valueOf(currentGame.getPrice()));
                etCategory.setText(currentGame.getCategory());

                currentImagePath = currentGame.getImagePath();

                if (currentImagePath != null && !currentImagePath.isEmpty()) {
                    try {
                        ivGameImage.setImageURI(Uri.parse(currentImagePath));
                    } catch (Exception e) {
                        ivGameImage.setImageResource(R.drawable.ic_baseline_image_24);
                    }
                }
            }
        }
    }

    private void showImageOptions() {
        String[] options = {"Use Image URL", "Select from Gallery", "Cancel"};

        androidx.appcompat.app.AlertDialog.Builder builder =
                new androidx.appcompat.app.AlertDialog.Builder(this);

        builder.setTitle("Choose Image Source");
        builder.setItems(options, (dialog, which) -> {
            switch (which) {
                case 0:
                    etImageUrl.setVisibility(View.VISIBLE);
                    break;

                case 1:
                    etImageUrl.setVisibility(View.GONE);
                    selectImageFromGallery();
                    break;

                case 2:
                    dialog.dismiss();
                    break;
            }
        });

        builder.show();
    }

    private void selectImageFromGallery() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");

        try {
            startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_IMAGE_REQUEST);
        } catch (Exception e) {
            Toast.makeText(this, "No gallery app found", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {

            Uri imageUri = data.getData();
            if (imageUri == null) {
                Toast.makeText(this, "Failed to get image", Toast.LENGTH_SHORT).show();
                return;
            }

            ivGameImage.setImageURI(imageUri);
            currentImagePath = imageUri.toString();

            try {
                getContentResolver().takePersistableUriPermission(
                        imageUri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                );
            } catch (Exception ignored) {}

            Toast.makeText(this, "Image selected!", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveGame() {

        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String category = etCategory.getText().toString().trim();
        String imageUrl = etImageUrl.getText().toString().trim();

        if (title.isEmpty() || description.isEmpty() || priceStr.isEmpty() || category.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter a valid price", Toast.LENGTH_SHORT).show();
            return;
        }

        // URL atau path gallery
        String finalImagePath = !imageUrl.isEmpty() ? imageUrl : currentImagePath;

        // ========================= ADD =========================
        if ("add".equals(mode)) {

            Game game = new Game(title, description, price, category, finalImagePath);
            long result = dbHelper.addGame(game);

            if (result != -1) {
                Toast.makeText(this, "Game added!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to add game", Toast.LENGTH_SHORT).show();
            }

        }

        // ========================= EDIT =========================
        else if ("edit".equals(mode)) {

            if (currentGame == null) {
                Toast.makeText(this, "Error: game not loaded", Toast.LENGTH_SHORT).show();
                return;
            }

            currentGame.setTitle(title);
            currentGame.setDescription(description);
            currentGame.setPrice(price);
            currentGame.setCategory(category);
            currentGame.setImagePath(finalImagePath);

            int result = dbHelper.updateGame(currentGame);

            if (result > 0) {
                Toast.makeText(this, "Game updated!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to update game", Toast.LENGTH_SHORT).show();
            }
        }
    }
}

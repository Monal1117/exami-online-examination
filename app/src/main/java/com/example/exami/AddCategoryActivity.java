package com.example.exami;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.exami.Database.DatabaseHelper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class AddCategoryActivity extends AppCompatActivity {

    private EditText editTextCategoryName;
    private ImageView imageViewCategory;
    private Button buttonAddCategory;

    private Uri imageUri = null;

    private DatabaseHelper dbHelper;

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri selectedUri = result.getData().getData();
                    if (selectedUri != null) {
                        try {
                            InputStream inputStream = getContentResolver().openInputStream(selectedUri);
                            File imageDir = new File(getFilesDir(), "category_images");
                            if (!imageDir.exists()) imageDir.mkdirs();

                            String fileName = "img_" + System.currentTimeMillis() + ".jpg";
                            File outFile = new File(imageDir, fileName);

                            OutputStream outputStream = new FileOutputStream(outFile);
                            byte[] buffer = new byte[1024];
                            int length;
                            while ((length = inputStream.read(buffer)) > 0) {
                                outputStream.write(buffer, 0, length);
                            }
                            inputStream.close();
                            outputStream.close();

                            imageUri = Uri.fromFile(outFile);
                            imageViewCategory.setImageURI(imageUri);
                            Log.d("ImageCopy", "Image copied to: " + imageUri.toString());

                            // ✅ OPTIONAL: decode bitmap (only if you need it)
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                ImageDecoder.Source source = ImageDecoder.createSource(getContentResolver(), selectedUri);
                                Bitmap bitmap = ImageDecoder.decodeBitmap(source);
                                // Do something with the bitmap if needed (like resize, compress, etc.)
                            }

                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(this, "Image selection failed", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_category);

        editTextCategoryName = findViewById(R.id.editTextCategoryName);
        imageViewCategory = findViewById(R.id.imageViewCategory);
        buttonAddCategory = findViewById(R.id.buttonAddCategory);

        dbHelper = new DatabaseHelper(this);

        imageViewCategory.setOnClickListener(v -> openImageChooser());

        buttonAddCategory.setOnClickListener(v -> {
            String name = editTextCategoryName.getText().toString().trim();

            if (name.isEmpty() || imageUri == null) {
                Toast.makeText(this, "Please enter a category name and select an image", Toast.LENGTH_SHORT).show();
                return;
            }

            String imagePath = imageUri.toString();
            Log.d("AddCategoryActivity", "Inserting category: Name = " + name + ", URI = " + imagePath);

            boolean isInserted = dbHelper.insertCategory(name, imagePath);

            if (isInserted) {
                Toast.makeText(this, "Category Added Successfully", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(AddCategoryActivity.this, SelectCategoryActivity.class);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Failed to add category", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openImageChooser() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        imagePickerLauncher.launch(intent);
    }
}

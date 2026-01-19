package com.example.exami;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.exami.Database.DatabaseHelper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;

public class AddQuestionActivity extends AppCompatActivity {

    private EditText edtQuestion, edtOption1, edtOption2, edtOption3, edtOption4, edtAnswerIndex;
    private ImageView imagePreview;
    private Spinner spinnerCategory;
    private Button btnSelectImage, btnSave;
    private Uri selectedImageUri;
    private DatabaseHelper dbHelper;

    private ActivityResultLauncher<Intent> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_question);

        dbHelper = new DatabaseHelper(this);

        edtQuestion = findViewById(R.id.edtQuestion);
        edtOption1 = findViewById(R.id.edtOption1);
        edtOption2 = findViewById(R.id.edtOption2);
        edtOption3 = findViewById(R.id.edtOption3);
        edtOption4 = findViewById(R.id.edtOption4);
        edtAnswerIndex = findViewById(R.id.edtAnswerIndex);
        imagePreview = findViewById(R.id.imagePreview);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        btnSave = findViewById(R.id.btnSave);

        loadCategoriesIntoSpinner();

        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        selectedImageUri = result.getData().getData();
                        if (selectedImageUri != null) {
                            try {
                                Bitmap bitmap;
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                    ImageDecoder.Source source = ImageDecoder.createSource(getContentResolver(), selectedImageUri);
                                    bitmap = ImageDecoder.decodeBitmap(source);
                                } else {
                                    bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), selectedImageUri);
                                }
                                imagePreview.setImageBitmap(bitmap);
                                imagePreview.setVisibility(View.VISIBLE);
                            } catch (Exception e) {
                                e.printStackTrace();
                                Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                });

        btnSelectImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

        btnSave.setOnClickListener(v -> saveQuestionToDatabase());
    }

    private void loadCategoriesIntoSpinner() {
        ArrayList<String> categoryNames = dbHelper.getAllCategoryNames();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categoryNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    private void saveQuestionToDatabase() {
        String questionText = edtQuestion.getText().toString().trim();
        String option1 = edtOption1.getText().toString().trim();
        String option2 = edtOption2.getText().toString().trim();
        String option3 = edtOption3.getText().toString().trim();
        String option4 = edtOption4.getText().toString().trim();
        String correctIndexStr = edtAnswerIndex.getText().toString().trim();
        String selectedCategory = spinnerCategory.getSelectedItem().toString();

        if (questionText.isEmpty() || option1.isEmpty() || option2.isEmpty() || option3.isEmpty()
                || option4.isEmpty() || correctIndexStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int correctIndex = Integer.parseInt(correctIndexStr);
        if (correctIndex < 1 || correctIndex > 4) {
            Toast.makeText(this, "Correct answer index must be between 1 and 4", Toast.LENGTH_SHORT).show();
            return;
        }

        // Convert index to A/B/C/D
        String correctAnswer = "";
        switch (correctIndex) {
            case 1: correctAnswer = "A"; break;
            case 2: correctAnswer = "B"; break;
            case 3: correctAnswer = "C"; break;
            case 4: correctAnswer = "D"; break;
        }

        int categoryId = dbHelper.getCategoryIdByName(selectedCategory);

        String imagePath = null;
        if (selectedImageUri != null) {
            imagePath = saveImageToInternalStorage(selectedImageUri);
            if (imagePath == null) {
                Toast.makeText(this, "Image saving failed", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        boolean isInserted = dbHelper.insertQuestion(
                questionText, option1, option2, option3, option4,
                correctAnswer, imagePath, categoryId
        );

        if (isInserted) {
            Toast.makeText(this, "Question saved!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error saving question", Toast.LENGTH_SHORT).show();
        }
    }

    private String saveImageToInternalStorage(Uri imageUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            File imageFile = new File(getFilesDir(), "question_" + System.currentTimeMillis() + ".jpg");
            FileOutputStream outputStream = new FileOutputStream(imageFile);
            byte[] buffer = new byte[1024];
            int length;

            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }

            outputStream.close();
            inputStream.close();
            return imageFile.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}

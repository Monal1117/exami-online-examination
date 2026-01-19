package com.example.exami;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.exami.Model.Question;
import com.example.exami.Database.QuestionDAO;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class AdminActivity extends AppCompatActivity {

    EditText edtCategory, edtQuestion, edtOption1, edtOption2, edtOption3, edtOption4, edtAnswerIndex;
    Button btnSave, btnSelectImage;
    ImageView imgPreview;
    QuestionDAO questionDAO;
    Uri selectedImageUri = null;

    ActivityResultLauncher<Intent> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        edtCategory = findViewById(R.id.edtCategory);
        edtQuestion = findViewById(R.id.edtQuestion);
        edtOption1 = findViewById(R.id.edtOption1);
        edtOption2 = findViewById(R.id.edtOption2);
        edtOption3 = findViewById(R.id.edtOption3);
        edtOption4 = findViewById(R.id.edtOption4);
        edtAnswerIndex = findViewById(R.id.edtAnswerIndex);
        btnSave = findViewById(R.id.btnSave);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        imgPreview = findViewById(R.id.imagePreview);

        questionDAO = new QuestionDAO(this);

        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        selectedImageUri = result.getData().getData();
                        imgPreview.setImageURI(selectedImageUri);
                    }
                }
        );

        btnSelectImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

        btnSave.setOnClickListener(v -> {
            String category = edtCategory.getText().toString().trim();
            String questionText = edtQuestion.getText().toString().trim();
            String option1 = edtOption1.getText().toString().trim();
            String option2 = edtOption2.getText().toString().trim();
            String option3 = edtOption3.getText().toString().trim();
            String option4 = edtOption4.getText().toString().trim();

            int answerIndex;
            try {
                answerIndex = Integer.parseInt(edtAnswerIndex.getText().toString().trim());
                if (answerIndex < 1 || answerIndex > 4) {
                    Toast.makeText(this, "Answer index must be between 1 and 4", Toast.LENGTH_SHORT).show();
                    return;
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Please enter a valid answer index", Toast.LENGTH_SHORT).show();
                return;
            }

            int categoryId = questionDAO.getCategoryIdByName(category);
            if (categoryId == -1) {
                Toast.makeText(this, "Category not found", Toast.LENGTH_SHORT).show();
                return;
            }

            String correctAnswer = "";
            switch (answerIndex) {
                case 1:
                    correctAnswer = "A";
                    break;
                case 2:
                    correctAnswer = "B";
                    break;
                case 3:
                    correctAnswer = "C";
                    break;
                case 4:
                    correctAnswer = "D";
                    break;
            }


            // Save image to internal storage and get path
            String imagePath = "";
            if (selectedImageUri != null) {
                try {
                    Bitmap bitmap;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        ImageDecoder.Source source = ImageDecoder.createSource(getContentResolver(), selectedImageUri);
                        bitmap = ImageDecoder.decodeBitmap(source);
                    } else {
                        bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), selectedImageUri);
                    }

                    File imageFile = new File(getFilesDir(), System.currentTimeMillis() + "_question.jpg");
                    FileOutputStream fos = new FileOutputStream(imageFile);
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
                    fos.close();
                    imagePath = imageFile.getAbsolutePath();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            Question newQuestion = new Question(
                    0,
                    questionText,
                    option1,
                    option2,
                    option3,
                    option4,
                    correctAnswer,
                    categoryId,
                    imagePath
            );

            questionDAO.insertQuestion(newQuestion);
            Toast.makeText(this, "Question Saved!", Toast.LENGTH_SHORT).show();
            clearFields();
        });
    }

    private void clearFields() {
        edtCategory.setText("");
        edtQuestion.setText("");
        edtOption1.setText("");
        edtOption2.setText("");
        edtOption3.setText("");
        edtOption4.setText("");
        edtAnswerIndex.setText("");
        imgPreview.setImageResource(0);
        selectedImageUri = null;
    }
}

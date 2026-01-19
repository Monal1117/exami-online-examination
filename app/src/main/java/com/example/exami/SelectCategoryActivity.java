package com.example.exami;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.GridView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.exami.Adapter.CategoryAdapter;
import com.example.exami.Database.DatabaseHelper;
import com.example.exami.Model.Category;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class SelectCategoryActivity extends AppCompatActivity {

    private GridView gridViewCategories;
    private DatabaseHelper dbHelper;
    private CategoryAdapter adapter;
    private ArrayList<Category> categoryList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_category);

        gridViewCategories = findViewById(R.id.categoryGridView);
        dbHelper = new DatabaseHelper(this);

        categoryList = dbHelper.getAllCategories();
        if (categoryList == null) {
            categoryList = new ArrayList<>();
        }

        adapter = new CategoryAdapter(this, categoryList);
        gridViewCategories.setAdapter(adapter);

        // ✅ Move the FAB logic INSIDE onCreate()
        FloatingActionButton profileButton = findViewById(R.id.btnAddCategory);
        profileButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SelectCategoryActivity.this, ProfileActivity.class);
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        ArrayList<Category> updatedCategoryList = dbHelper.getAllCategories();
        if (updatedCategoryList != null) {
            categoryList.clear();
            categoryList.addAll(updatedCategoryList);
            adapter.notifyDataSetChanged();
        }
    }
}

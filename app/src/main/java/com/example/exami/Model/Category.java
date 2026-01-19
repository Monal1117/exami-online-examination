package com.example.exami.Model;

import android.graphics.Bitmap;

public class Category {
    private int id;
    private String name;
    private String imageUri; // string path to image
    private Bitmap iconBitmap;

    // Constructor with image URI
    public Category(int id, String name, String imageUri) {
        this.id = id;
        this.name = name;
        this.imageUri = imageUri;
    }

    // Constructor with Bitmap
    public Category(int id, String name, Bitmap iconBitmap) {
        this.id = id;
        this.name = name;
        this.iconBitmap = iconBitmap;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getImageUri() {
        return imageUri;
    }

    public Bitmap getIconBitmap() {
        return iconBitmap;
    }
}

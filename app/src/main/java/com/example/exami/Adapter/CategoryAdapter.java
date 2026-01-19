package com.example.exami.Adapter;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.exami.Model.Category;
import com.example.exami.R;
import com.example.exami.StartExamActivity;

import java.io.File;
import java.util.List;

public class CategoryAdapter extends BaseAdapter {

    private final Context context;
    private final List<Category> categoryList;

    public CategoryAdapter(Context context, List<Category> categoryList) {
        this.context = context;
        this.categoryList = categoryList;
    }

    @Override
    public int getCount() {
        return categoryList.size();
    }

    @Override
    public Object getItem(int position) {
        return categoryList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return categoryList.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.category_item, parent, false);
            holder = new ViewHolder();
            holder.titleTextView = convertView.findViewById(R.id.categoryName);
            holder.iconImageView = convertView.findViewById(R.id.categoryImage);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        final Category category = categoryList.get(position);
        holder.titleTextView.setText(category.getName());

        // Load image from file path
        String imagePath = category.getImageUri();
        if (imagePath != null && imagePath.startsWith("file://")) {
            File imageFile = new File(Uri.parse(imagePath).getPath());
            if (imageFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(imageFile.getAbsolutePath());
                holder.iconImageView.setImageBitmap(bitmap);
            } else {
                holder.iconImageView.setImageResource(R.drawable.defaul_profile);
            }
        } else {
            holder.iconImageView.setImageResource(R.drawable.defaul_profile);
        }

        convertView.setOnClickListener(v -> {
            Intent intent = new Intent(context, StartExamActivity.class);
            intent.putExtra("categoryId", category.getId());
            intent.putExtra("categoryName", category.getName());
            context.startActivity(intent);
        });

        return convertView;
    }

    static class ViewHolder {
        TextView titleTextView;
        ImageView iconImageView;
    }
}

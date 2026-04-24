package com.anzhuo.licai.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.anzhuo.licai.R;
import com.anzhuo.licai.data.model.Category;

import java.util.ArrayList;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    private Context context;
    private List<Category> categories;
    private OnItemClickListener onItemClickListener;
    private int selectedPosition = 0;

    public interface OnItemClickListener {
        void onItemClick(Category category, int position);
    }

    public CategoryAdapter(Context context) {
        this.context = context;
        this.categories = new ArrayList<>();
    }

    public void setCategories(List<Category> categories) {
        this.categories = categories;
        notifyDataSetChanged();
    }

    public void setSelectedPosition(int position) {
        this.selectedPosition = position;
        notifyDataSetChanged();
    }

    public int getSelectedPosition() {
        return selectedPosition;
    }

    public Category getSelectedCategory() {
        if (selectedPosition >= 0 && selectedPosition < categories.size()) {
            return categories.get(selectedPosition);
        }
        return null;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Category category = categories.get(position);
        holder.bind(category, position == selectedPosition);
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        View vCategory;
        ImageView ivCategoryIcon;
        TextView tvCategoryName;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            vCategory = itemView.findViewById(R.id.v_category);
            ivCategoryIcon = itemView.findViewById(R.id.iv_category_icon);
            tvCategoryName = itemView.findViewById(R.id.tv_category_name);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && onItemClickListener != null) {
                    onItemClickListener.onItemClick(categories.get(position), position);
                }
            });
        }

        void bind(Category category, boolean isSelected) {
            tvCategoryName.setText(category.getName());
            ivCategoryIcon.setColorFilter(category.getColor());

            if (isSelected) {
                vCategory.setBackgroundResource(R.drawable.bg_category_selected);
                vCategory.setBackgroundTintList(android.content.res.ColorStateList.valueOf(category.getColor()));
            } else {
                vCategory.setBackgroundResource(R.drawable.bg_category);
            }
        }
    }
}

package com.anzhuo.licai.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.anzhuo.licai.R;
import com.anzhuo.licai.data.model.StatisticsData;
import com.anzhuo.licai.util.MoneyUtil;

import java.util.ArrayList;
import java.util.List;

public class StatisticsAdapter extends RecyclerView.Adapter<StatisticsAdapter.ViewHolder> {

    private Context context;
    private List<StatisticsData> dataList;
    private double totalAmount;

    public StatisticsAdapter(Context context) {
        this.context = context;
        this.dataList = new ArrayList<>();
    }

    public void setData(List<StatisticsData> dataList, double totalAmount) {
        this.dataList = dataList;
        this.totalAmount = totalAmount;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_statistics, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StatisticsData data = dataList.get(position);
        holder.bind(data);
    }

    @Override
    public int getItemCount() {
        return dataList.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        View vIndicator;
        TextView tvCategory;
        TextView tvAmount;
        TextView tvPercent;
        ProgressBar progressBar;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            vIndicator = itemView.findViewById(R.id.v_indicator);
            tvCategory = itemView.findViewById(R.id.tv_category);
            tvAmount = itemView.findViewById(R.id.tv_amount);
            tvPercent = itemView.findViewById(R.id.tv_percent);
            progressBar = itemView.findViewById(R.id.progress_bar);
        }

        void bind(StatisticsData data) {
            tvCategory.setText(data.getLabel());
            tvAmount.setText(MoneyUtil.formatWithSymbol(data.getValue()));
            
            double percent = totalAmount > 0 ? (data.getValue() / totalAmount) * 100 : 0;
            tvPercent.setText(MoneyUtil.formatPercent(percent));
            
            progressBar.setProgress((int) Math.min(percent, 100));
            vIndicator.setBackgroundColor(data.getColor());
            progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(data.getColor()));
        }
    }
}

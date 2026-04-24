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
import com.anzhuo.licai.data.db.DatabaseHelper;
import com.anzhuo.licai.data.model.Transaction;
import com.anzhuo.licai.util.DateUtil;
import com.anzhuo.licai.util.MoneyUtil;

import java.util.ArrayList;
import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    private Context context;
    private List<Transaction> transactions;
    private OnItemClickListener onItemClickListener;

    public interface OnItemClickListener {
        void onItemClick(Transaction transaction);
        void onItemLongClick(Transaction transaction);
    }

    public TransactionAdapter(Context context) {
        this.context = context;
        this.transactions = new ArrayList<>();
    }

    public void setTransactions(List<Transaction> transactions) {
        this.transactions = transactions;
        notifyDataSetChanged();
    }

    public void addTransaction(Transaction transaction) {
        this.transactions.add(0, transaction);
        notifyItemInserted(0);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaction transaction = transactions.get(position);
        holder.bind(transaction);
    }

    @Override
    public int getItemCount() {
        return transactions.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCategoryIcon;
        TextView tvCategoryName;
        TextView tvAccountName;
        TextView tvDate;
        TextView tvAmount;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCategoryIcon = itemView.findViewById(R.id.iv_category_icon);
            tvCategoryName = itemView.findViewById(R.id.tv_category_name);
            tvAccountName = itemView.findViewById(R.id.tv_account_name);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvAmount = itemView.findViewById(R.id.tv_amount);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && onItemClickListener != null) {
                    onItemClickListener.onItemClick(transactions.get(position));
                }
            });

            itemView.setOnLongClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && onItemClickListener != null) {
                    onItemClickListener.onItemLongClick(transactions.get(position));
                    return true;
                }
                return false;
            });
        }

        void bind(Transaction transaction) {
            if (transaction.getCategory() != null) {
                tvCategoryName.setText(transaction.getCategory().getName());
            } else if (transaction.getType() == DatabaseHelper.TYPE_TRANSFER) {
                tvCategoryName.setText("转账");
            }

            if (transaction.getAccount() != null) {
                tvAccountName.setText(transaction.getAccount().getName());
            }

            tvDate.setText(DateUtil.formatDateTime(transaction.getDate()));

            tvAmount.setText(transaction.getAmountText());
            if (transaction.getType() == DatabaseHelper.TYPE_INCOME) {
                tvAmount.setTextColor(context.getColor(R.color.income_color));
            } else if (transaction.getType() == DatabaseHelper.TYPE_EXPENSE) {
                tvAmount.setTextColor(context.getColor(R.color.expense_color));
            } else {
                tvAmount.setTextColor(context.getColor(R.color.transfer_color));
            }
        }
    }
}

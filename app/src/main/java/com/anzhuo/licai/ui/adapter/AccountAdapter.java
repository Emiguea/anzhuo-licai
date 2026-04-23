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
import com.anzhuo.licai.data.model.Account;
import com.anzhuo.licai.util.MoneyUtil;

import java.util.ArrayList;
import java.util.List;

public class AccountAdapter extends RecyclerView.Adapter<AccountAdapter.ViewHolder> {

    private Context context;
    private List<Account> accounts;
    private OnItemClickListener onItemClickListener;
    private int selectedPosition = -1;

    public interface OnItemClickListener {
        void onItemClick(Account account, int position);
        void onItemLongClick(Account account);
    }

    public AccountAdapter(Context context) {
        this.context = context;
        this.accounts = new ArrayList<>();
    }

    public void setAccounts(List<Account> accounts) {
        this.accounts = accounts;
        notifyDataSetChanged();
    }

    public void setSelectedPosition(int position) {
        this.selectedPosition = position;
        notifyDataSetChanged();
    }

    public int getSelectedPosition() {
        return selectedPosition;
    }

    public Account getSelectedAccount() {
        if (selectedPosition >= 0 && selectedPosition < accounts.size()) {
            return accounts.get(selectedPosition);
        }
        return null;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_account, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Account account = accounts.get(position);
        holder.bind(account, position == selectedPosition);
    }

    @Override
    public int getItemCount() {
        return accounts.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        View vCard;
        ImageView ivAccountIcon;
        TextView tvAccountName;
        TextView tvAccountType;
        TextView tvBalance;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            vCard = itemView.findViewById(R.id.v_card);
            ivAccountIcon = itemView.findViewById(R.id.iv_account_icon);
            tvAccountName = itemView.findViewById(R.id.tv_account_name);
            tvAccountType = itemView.findViewById(R.id.tv_account_type);
            tvBalance = itemView.findViewById(R.id.tv_balance);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && onItemClickListener != null) {
                    onItemClickListener.onItemClick(accounts.get(position), position);
                }
            });

            itemView.setOnLongClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && onItemClickListener != null) {
                    onItemClickListener.onItemLongClick(accounts.get(position));
                    return true;
                }
                return false;
            });
        }

        void bind(Account account, boolean isSelected) {
            tvAccountName.setText(account.getName());
            tvAccountType.setText(account.getTypeText());
            tvBalance.setText(MoneyUtil.formatWithSymbol(account.getBalance()));

            if (isSelected) {
                vCard.setBackgroundResource(R.drawable.bg_account_selected);
            } else {
                vCard.setBackgroundResource(R.drawable.bg_account);
            }
        }
    }
}

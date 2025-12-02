package com.vantiv.sampleapp.adapters;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import com.vantiv.sampleapp.R;
import com.vantiv.sampleapp.ScrollLineItem;

import java.util.List;

/**
 * Adapter for displaying scrolling line items in a RecyclerView.
 * This adapter binds ScrollLineItem data to the views in the RecyclerView.
 */
public class ScrollAdapter extends RecyclerView.Adapter<ScrollAdapter.LineViewHolder> {
    private final List<ScrollLineItem> lineItems;

    public ScrollAdapter(List<ScrollLineItem> lineItems) {
        this.lineItems = lineItems;
    }

    @NonNull
    @Override
    public LineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_scroll_line, parent, false);
        return new LineViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LineViewHolder holder, int position) {
        ScrollLineItem item = lineItems.get(position);
        holder.textName.setText(item.getItemName());

        holder.textAmount.setText(item.getItemAmount());
    }

    @Override
    public int getItemCount() {
        return lineItems.size();
    }

    public static class LineViewHolder extends RecyclerView.ViewHolder {
        TextView textName, textAmount;
        public LineViewHolder(View view) {
            super(view);
            textName = view.findViewById(R.id.textItemName);
            textAmount = view.findViewById(R.id.textItemAmount);
        }
    }
}



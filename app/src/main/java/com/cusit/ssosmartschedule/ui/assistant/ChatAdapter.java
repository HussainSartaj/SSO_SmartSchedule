package com.cusit.ssosmartschedule.ui.assistant;

import android.graphics.Color;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cusit.ssosmartschedule.R;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ViewHolder> {

    public static class ChatMessage {
        public final String text;
        public final boolean isUser;

        public ChatMessage(String text, boolean isUser) {
            this.text = text;
            this.isUser = isUser;
        }
    }

    private final List<ChatMessage> messages = new ArrayList<>();

    public void addMessage(ChatMessage message) {
        messages.add(message);
        notifyItemInserted(messages.size() - 1);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chat_message, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ChatMessage msg = messages.get(position);
        holder.textBody.setText(msg.text);

        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) holder.cardBubble.getLayoutParams();
        if (msg.isUser) {
            holder.container.setGravity(Gravity.END);
            holder.cardBubble.setCardBackgroundColor(Color.parseColor("#1B365D"));
            holder.textBody.setTextColor(Color.WHITE);
        } else {
            holder.container.setGravity(Gravity.START);
            holder.cardBubble.setCardBackgroundColor(Color.parseColor("#EAEAEA"));
            holder.textBody.setTextColor(Color.parseColor("#1B365D"));
        }
        holder.cardBubble.setLayoutParams(params);
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final LinearLayout container;
        final MaterialCardView cardBubble;
        final TextView textBody;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            container = itemView.findViewById(R.id.layoutMessageContainer);
            cardBubble = itemView.findViewById(R.id.cardMessageBubble);
            textBody = itemView.findViewById(R.id.textMessageBody);
        }
    }
}

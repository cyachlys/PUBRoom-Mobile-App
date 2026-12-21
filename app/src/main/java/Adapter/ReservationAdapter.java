package com.example.pubroom.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pubroom.R;

import java.util.ArrayList;

public class ReservationAdapter extends RecyclerView.Adapter<ReservationAdapter.ReservationViewHolder> {

    private final Context context;
    private final ArrayList<ReservationItem> reservationList;
    private final OnReservationClickListener listener;

    public interface OnReservationClickListener {
        void onReservationClick(ReservationItem reservation);
    }

    public ReservationAdapter(
            Context context,
            ArrayList<ReservationItem> reservationList,
            OnReservationClickListener listener) {

        this.context = context;
        this.reservationList = reservationList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ReservationViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(context)
                .inflate(R.layout.reservation_card, parent, false);

        return new ReservationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ReservationViewHolder holder, int position) {

        ReservationItem item = reservationList.get(position);

        holder.tvRoom.setText(item.room);
        holder.tvDate.setText("Date: " + item.date);
        holder.tvTime.setText("Time: " + item.time);
        holder.tvPurpose.setText("Purpose: " + item.purpose);
        holder.tvStatus.setText("Status: " + item.status);

        if ("Upcoming".equalsIgnoreCase(item.status)) {
            holder.tvStatus.setTextColor(Color.rgb(239, 143, 0));
        } else if ("Ongoing".equalsIgnoreCase(item.status)) {
            holder.tvStatus.setTextColor(Color.rgb(46, 125, 50));
        } else if ("Completed".equalsIgnoreCase(item.status)) {
            holder.tvStatus.setTextColor(Color.rgb(33, 150, 243));
        } else if ("Rejected".equalsIgnoreCase(item.status)) {
            holder.tvStatus.setTextColor(Color.rgb(211, 47, 47));
        } else if ("Cancelled".equalsIgnoreCase(item.status)) {
            holder.tvStatus.setTextColor(Color.GRAY);
        } else {
            holder.tvStatus.setTextColor(Color.DKGRAY);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onReservationClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return reservationList.size();
    }

    public static class ReservationViewHolder extends RecyclerView.ViewHolder {

        TextView tvRoom, tvDate, tvTime, tvPurpose, tvStatus;

        public ReservationViewHolder(@NonNull View itemView) {
            super(itemView);

            tvRoom = itemView.findViewById(R.id.tvReservationRoom);
            tvDate = itemView.findViewById(R.id.tvReservationDate);
            tvTime = itemView.findViewById(R.id.tvReservationTime);
            tvPurpose = itemView.findViewById(R.id.tvReservationPurpose);
            tvStatus = itemView.findViewById(R.id.tvReservationStatus);
        }
    }

    public static class ReservationItem {
        public String reservationId;
        public String room;
        public String date;
        public String time;
        public String purpose;
        public String status;
        public String participants;

        public ReservationItem(
                String reservationId,
                String room,
                String date,
                String time,
                String purpose,
                String status,
                String participants) {

            this.reservationId = reservationId;
            this.room = room;
            this.date = date;
            this.time = time;
            this.purpose = purpose;
            this.status = status;
            this.participants = participants;
        }
    }
}
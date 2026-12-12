package com.example.ticketmarket;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.ArrayList;

public class TicketMarketAdapter extends ArrayAdapter<TicketMarket> {

    public TicketMarketAdapter(Context context, ArrayList<TicketMarket> ticketMarkets) {
        super(context, 0, ticketMarkets);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.row_ticket_market, parent, false);
        }

        TicketMarket ticketMarket = getItem(position);

        TextView tvRowTitle = convertView.findViewById(R.id.tvRowTitle);
        TextView tvRowCategory = convertView.findViewById(R.id.tvRowCategory);
        TextView tvRowMinutes = convertView.findViewById(R.id.tvRowMinutes);

        tvRowTitle.setText(ticketMarket.getTitle());
        tvRowCategory.setText(ticketMarket.getCategory());
        tvRowMinutes.setText(ticketMarket.getMinutes() + " דק'");

        return convertView;
    }
}
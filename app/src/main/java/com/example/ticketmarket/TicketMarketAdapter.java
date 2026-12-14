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

        TextView tvRowArtist = convertView.findViewById(R.id.tvRowArtist);
        TextView tvRowLocation = convertView.findViewById(R.id.tvRowLocation);
        TextView tvRowPrice = convertView.findViewById(R.id.tvRowPrice);
        TextView tvRowDate = convertView.findViewById(R.id.tvRowDate);

        tvRowArtist.setText(ticketMarket.getArtist());
        tvRowLocation.setText(ticketMarket.getLocation());
        tvRowPrice.setText(ticketMarket.getPrice() + " שח'");
        tvRowDate.setText(ticketMarket.getDate());


        return convertView;
    }
}
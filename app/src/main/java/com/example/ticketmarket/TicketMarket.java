package com.example.ticketmarket;
public class TicketMarket {
    private String id;
    private String artist;
    private String location;
    private String date;
    private double price;

    public TicketMarket(String artist, String location, double price, String date) {
        this.artist = artist;
        this.location = location;
        this.price = price;
        this.date = date;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getArtist() {
        return artist;
    }

    public String getLocation() {
        return location;
    }

    public double getPrice() {
        return price;
    }

    public String getDate() {
        return date;
    }


}

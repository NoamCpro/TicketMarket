package com.example.ticketmarket;
public class TicketMarket {
    private String id;
    private String artist;
    private String location;
    private double price;

    public TicketMarket(String artist, String location, double price) {
        this.artist = artist;
        this.location = location;
        this.price = price;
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
}

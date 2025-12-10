package com.example.gamestore.model;

public class GameImage {
    private int id;
    private int gameId;
    private String imagePath;

    public GameImage() {}

    public GameImage(int id, int gameId, String imagePath) {
        this.id = id;
        this.gameId = gameId;
        this.imagePath = imagePath;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getGameId() { return gameId; }
    public void setGameId(int gameId) { this.gameId = gameId; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}
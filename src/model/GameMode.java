package model;

public enum GameMode {

    PLAYER_VS_PLAYER("Player vs Player"),

    PLAYER_VS_AI("Player vs AI");

    private final String displayName;

    GameMode(String displayName) {

        this.displayName = displayName;
    }

    @Override
    public String toString() {

        return displayName;
    }
}
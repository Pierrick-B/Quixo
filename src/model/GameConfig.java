package model;

public class GameConfig {
    public enum GameMode {
        PVP,
        PLAYER_VS_EASY,
        PLAYER_VS_HARD,
        BOT_VS_BOT
    }
    
    private GameMode gameMode;
    private String player1Name;
    private String player2Name;
    private boolean isConfigured;
    
    public GameConfig() {
        this.gameMode = null;
        this.player1Name = "";
        this.player2Name = "";
        this.isConfigured = false;
    }
    
    public void setGameMode(GameMode gameMode) {
        this.gameMode = gameMode;
    }
    
    public GameMode getGameMode() {
        return gameMode;
    }
    
    public void setPlayer1Name(String name) {
        this.player1Name = name != null && !name.trim().isEmpty() ? name.trim() : "Player 1";
    }
    
    public void setPlayer2Name(String name) {
        this.player2Name = name != null && !name.trim().isEmpty() ? name.trim() : "Player 2";
    }
    
    public String getPlayer1Name() {
        return player1Name;
    }
    
    public String getPlayer2Name() {
        return player2Name;
    }
    
    public void setConfigured(boolean configured) {
        this.isConfigured = configured;
    }
    
    public boolean isConfigured() {
        return isConfigured && gameMode != null;
    }
    
    public boolean requiresPlayer1Name() {
        return gameMode == GameMode.PVP || gameMode == GameMode.PLAYER_VS_EASY || gameMode == GameMode.PLAYER_VS_HARD;
    }
    
    public boolean requiresPlayer2Name() {
        return gameMode == GameMode.PVP;
    }
    
    public boolean isPlayerVsBot() {
        return gameMode == GameMode.PLAYER_VS_EASY || gameMode == GameMode.PLAYER_VS_HARD;
    }
    
    public boolean isBotVsBot() {
        return gameMode == GameMode.BOT_VS_BOT;
    }
    
    public boolean isHardBot() {
        return gameMode == GameMode.PLAYER_VS_HARD || gameMode == GameMode.BOT_VS_BOT;
    }
    
    @Override
    public String toString() {
        return "GameConfig{" +
                "gameMode=" + gameMode +
                ", player1Name='" + player1Name + '\'' +
                ", player2Name='" + player2Name + '\'' +
                ", isConfigured=" + isConfigured +
                '}';
    }
}

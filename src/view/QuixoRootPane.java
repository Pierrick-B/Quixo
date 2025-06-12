package view;

import boardifier.view.RootPane;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

public class QuixoRootPane extends RootPane {
    private Button pvpButton;
    private Button playerVsEasyButton;
    private Button playerVsHardButton;
    private Button easyVsHardButton;
    private Button startGameButton;
    
    // Player name input fields
    private Label player1Label;
    private TextField player1Field;
    private Label player2Label;
    private TextField player2Field;

    public QuixoRootPane() {
        super();    }    @Override
    public void createDefaultGroup() {
        Rectangle frame = new Rectangle(600, 600, Color.web("#f4f4f4"));
        Text text = new Text("Quixo");
        text.setFont(new Font("Arial Black", 36));
        text.setFill(Color.DARKBLUE);
        text.setX(250);
        text.setY(50);

        // Game mode selection buttons in column
        pvpButton = new Button("Player vs Player");
        pvpButton.setPrefWidth(220);
        pvpButton.setLayoutX(190);
        pvpButton.setLayoutY(80);
        pvpButton.setStyle("-fx-font-size: 14px; -fx-font-family: 'Arial'; -fx-background-color: #E3F2FD; -fx-border-color: #2196F3; -fx-border-width: 2px;");

        playerVsEasyButton = new Button("Player vs Easy Bot");
        playerVsEasyButton.setPrefWidth(220);
        playerVsEasyButton.setLayoutX(190);
        playerVsEasyButton.setLayoutY(130);
        playerVsEasyButton.setStyle("-fx-font-size: 14px; -fx-font-family: 'Arial'; -fx-background-color: #E8F5E8; -fx-border-color: #4CAF50; -fx-border-width: 2px;");

        playerVsHardButton = new Button("Player vs Hard Bot");
        playerVsHardButton.setPrefWidth(220);
        playerVsHardButton.setLayoutX(190);
        playerVsHardButton.setLayoutY(180);
        playerVsHardButton.setStyle("-fx-font-size: 14px; -fx-font-family: 'Arial'; -fx-background-color: #FFF3E0; -fx-border-color: #FF9800; -fx-border-width: 2px;");

        easyVsHardButton = new Button("Easy vs Hard (Bot vs Bot)");
        easyVsHardButton.setPrefWidth(220);
        easyVsHardButton.setLayoutX(190);
        easyVsHardButton.setLayoutY(230);
        easyVsHardButton.setStyle("-fx-font-size: 14px; -fx-font-family: 'Arial'; -fx-background-color: #FCE4EC; -fx-border-color: #E91E63; -fx-border-width: 2px;");

        // Player name input fields
        player1Label = new Label("Player 1 Name:");
        player1Label.setFont(new Font("Arial", 14));
        player1Label.setLayoutX(190);
        player1Label.setLayoutY(290);
        player1Label.setVisible(false);

        player1Field = new TextField();
        player1Field.setPromptText("Enter player name");
        player1Field.setPrefWidth(220);
        player1Field.setLayoutX(190);
        player1Field.setLayoutY(315);
        player1Field.setVisible(false);        player2Label = new Label("Player 2 Name:");
        player2Label.setFont(new Font("Arial", 14));
        player2Label.setLayoutX(190);
        player2Label.setLayoutY(360);
        player2Label.setVisible(false);

        player2Field = new TextField();
        player2Field.setPromptText("Enter player name");
        player2Field.setPrefWidth(220);
        player2Field.setLayoutX(190);
        player2Field.setLayoutY(385);
        player2Field.setVisible(false);        // Start game button
        startGameButton = new Button("Start Game");
        startGameButton.setPrefWidth(180);
        startGameButton.setLayoutX(210);
        startGameButton.setLayoutY(450);
        startGameButton.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-font-family: 'Arial Black'; -fx-background-color: #4CAF50; -fx-text-fill: white; -fx-border-radius: 10px; -fx-background-radius: 10px;");        // put shapes in the group
        group.getChildren().clear();
        group.getChildren().addAll(frame, text, pvpButton, playerVsEasyButton, 
                                 playerVsHardButton, easyVsHardButton, 
                                 player1Label, player1Field, player2Label, player2Field, startGameButton);    }

    // Methods to control UI state from controller
    public void updateButtonStyles(String selectedGameMode) {
        // Reset all buttons to default style
        pvpButton.setStyle("-fx-font-size: 14px; -fx-font-family: 'Arial'; -fx-background-color: #E3F2FD; -fx-border-color: #2196F3; -fx-border-width: 2px;");
        playerVsEasyButton.setStyle("-fx-font-size: 14px; -fx-font-family: 'Arial'; -fx-background-color: #E8F5E8; -fx-border-color: #4CAF50; -fx-border-width: 2px;");
        playerVsHardButton.setStyle("-fx-font-size: 14px; -fx-font-family: 'Arial'; -fx-background-color: #FFF3E0; -fx-border-color: #FF9800; -fx-border-width: 2px;");
        easyVsHardButton.setStyle("-fx-font-size: 14px; -fx-font-family: 'Arial'; -fx-background-color: #FCE4EC; -fx-border-color: #E91E63; -fx-border-width: 2px;");        // Highlight selected button (only if a valid mode is provided)
        String selectedStyle = "-fx-font-size: 14px; -fx-font-family: 'Arial'; -fx-background-color: #FFEB3B; -fx-border-color: #FF5722; -fx-border-width: 3px; -fx-font-weight: bold;";
        
        switch (selectedGameMode) {
            case "PVP":
                pvpButton.setStyle(selectedStyle);
                break;
            case "PLAYER_VS_EASY":
                playerVsEasyButton.setStyle(selectedStyle);
                break;
            case "PLAYER_VS_HARD":
                playerVsHardButton.setStyle(selectedStyle);
                break;
            case "BOT_VS_BOT":
                easyVsHardButton.setStyle(selectedStyle);
                break;
            default:
                // For empty string or unknown modes, keep all buttons at default style
                break;
        }
    }

    public void showPlayerFields(boolean showPlayer1, boolean showPlayer2) {
        player1Label.setVisible(showPlayer1);
        player1Field.setVisible(showPlayer1);
        player2Label.setVisible(showPlayer2);
        player2Field.setVisible(showPlayer2);

        if (showPlayer1 && !showPlayer2) {
            player1Label.setText("Player Name:");
        } else if (showPlayer1 && showPlayer2) {
            player1Label.setText("Player 1 Name:");
        }
    }    
    
    /**
     * Reset the display to show the main menu without recreating the buttons
     * This preserves event handlers while restoring the main menu appearance
     */
    public void returnToMainMenu() {
        // Call resetToDefault to restore the main menu display
        resetToDefault();
        
        // Clear any previous player names
        player1Field.clear();
        player2Field.clear();
        
        // Hide all player input fields initially
        showPlayerFields(false, false);
        
        // Reset all button styles to default (no selection)
        updateButtonStyles("");
    }

    // Getters for the buttons
    public Button getPvpButton() {
        return pvpButton;
    }

    public Button getPlayerVsEasyButton() {
        return playerVsEasyButton;
    }

    public Button getPlayerVsHardButton() {
        return playerVsHardButton;
    }

    public Button getEasyVsHardButton() {
        return easyVsHardButton;
    }    public Button getStartGameButton() {
        return startGameButton;
    }

    // Getters for player input fields
    public TextField getPlayer1Field() {
        return player1Field;
    }    public TextField getPlayer2Field() {
        return player2Field;
    }

    public String getPlayer1Name() {
        return player1Field.getText().trim().isEmpty() ? "Player 1" : player1Field.getText().trim();
    }

    public String getPlayer2Name() {
        return player2Field.getText().trim().isEmpty() ? "Player 2" : player2Field.getText().trim();
    }
}


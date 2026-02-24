// Controller.java
package project;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.util.Scanner;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class Controller {

    private int betAmount;

    enum GameState {
        READY_TO_START,
        PLAYER_TURN,
        DEALER_TURN,
        GAME_OVER
    }

    private GameState currentState = GameState.READY_TO_START;

    @FXML private TextField betAmountField;
    @FXML private Label currencyLabel;
    @FXML private Label dealerValueLabel;
    @FXML private Label playerValueLabel;
    @FXML private VBox dealerSection;
    @FXML private VBox playerSection;
    @FXML private HBox playerCardsDisplay;
    @FXML private HBox dealerCardsDisplay;
    @FXML private Label playerScoreLabel;
    @FXML private Label dealerScoreLabel;
    @FXML private Label gameStatusLabel;
    @FXML private Button playButton;
    @FXML private Button hitButton;
    @FXML private Button standButton;
    @FXML private ImageView blackjackLogoImageView;
    @FXML private Label betLabel;

    private Deck deck = new Deck();
    private Player player = new Player();
    private Player dealer = new Player();

    private static final int STARTING_CURRENCY = 1000;

    @FXML
    public void initialize() {
        loadWinCounts();

        String imagePath = "file:/C:/Users/pengo/Downloads/Project2Blackjack/bj_logo.png";
        blackjackLogoImageView.setImage(new Image(imagePath));

        // Start screen
        hitButton.setVisible(false);
        standButton.setVisible(false);

        playButton.setVisible(true);
        playButton.setManaged(true);
        playButton.setDisable(false);
        playButton.setText("Play");

        // Bet label update (kept since you have it in UI)
        betLabel.setText("Bet: $0");
        betAmountField.textProperty().addListener((obs, oldText, newText) -> {
            String clean = newText.replaceAll("\\D", "");
            if (!clean.equals(newText)) {
                betAmountField.setText(clean);
                return;
            }

            if (clean.isEmpty()) {
                betAmount = 0;
                betLabel.setText("Bet: $0");
            } else {
                betAmount = Integer.parseInt(clean);
                betLabel.setText("Bet: $" + betAmount);
            }
        });

        updateCurrencyLabel();
        gameStatusLabel.setText("Enter a bet, then press Play.");
        currentState = GameState.READY_TO_START;
    }

    private void updateCurrencyLabel() {
        currencyLabel.setText("Currency: $" + player.getCurrency());
    }

    @FXML
    private void handlePlayAction() {
        // If broke, Play button becomes "Play Again"
        if (player.getCurrency() <= 0) {
            startNewGame();
            return;
        }

        // Only start a round if we are waiting for a bet
        if (currentState != GameState.READY_TO_START) return;

        if (betAmount <= 0) {
            gameStatusLabel.setText("Please enter a valid bet amount.");
            return;
        }
        if (player.getCurrency() < betAmount) {
            gameStatusLabel.setText("You don't have enough currency to bet that amount.");
            return;
        }

        currentState = GameState.PLAYER_TURN;
        startRound();
    }

    private void startNewGame() {
        player.setCurrency(STARTING_CURRENCY);
        player.setWins(0);
        dealer.setWins(0);

        betAmount = 0;
        betLabel.setText("Bet: $0");
        betAmountField.clear();

        deck.reset();
        player.clearHand();
        dealer.clearHand();
        playerCardsDisplay.getChildren().clear();
        dealerCardsDisplay.getChildren().clear();

        playerValueLabel.setText("0");
        dealerValueLabel.setText("0");

        hitButton.setVisible(false);
        standButton.setVisible(false);

        playButton.setVisible(true);
        playButton.setManaged(true);
        playButton.setDisable(false);
        playButton.setText("Play");

        updateCurrencyLabel();
        updateWinCounts();

        gameStatusLabel.setText("New game! Enter a bet, then press Play.");
        currentState = GameState.READY_TO_START;
    }

    private void startRound() {
        deck.reset();
        player.clearHand();
        dealer.clearHand();

        betAmountField.setDisable(true);

        // deal 2 cards each
        player.hit(deck.dealCard());
        dealer.hit(deck.dealCard());
        player.hit(deck.dealCard());
        dealer.hit(deck.dealCard());

        updateHandDisplay();
        updateScores();

        // Hide Play while round is active
        playButton.setVisible(false);
        playButton.setManaged(false);

        hitButton.setVisible(true);
        standButton.setVisible(true);

        gameStatusLabel.setText("");
    }

    @FXML
    private void handleHitAction() {
        if (currentState != GameState.PLAYER_TURN) return;

        player.hit(deck.dealCard());
        updateHandDisplay();
        updateScores();

        if (player.hasBusted()) {
            determineWinner();
        }
    }

    @FXML
    private void handleStandAction() {
        if (currentState != GameState.PLAYER_TURN) return;

        currentState = GameState.DEALER_TURN;
        dealerPlay();
        updateScores();
        determineWinner();
    }

    private void dealerPlay() {
        while (dealer.valueOfHand() < 17) {
            dealer.hit(deck.dealCard());
        }
        updateHandDisplay();
    }

    private void determineWinner() {
        if (player.hasBusted()) {
            gameStatusLabel.setText("Bust! Dealer Wins!");
            dealer.incrementWins();
            player.deductCurrency(betAmount);

        } else if (dealer.hasBusted() || player.valueOfHand() > dealer.valueOfHand()) {
            gameStatusLabel.setText("Player Wins!");
            player.incrementWins();
            player.addCurrency(betAmount);

        } else if (player.valueOfHand() < dealer.valueOfHand()) {
            gameStatusLabel.setText("Dealer Wins!");
            dealer.incrementWins();
            player.deductCurrency(betAmount);

        } else {
            gameStatusLabel.setText("Push! No one wins.");
        }

        updateWinCounts();
        saveWinCounts();

        endRoundUI();
    }

    private void endRoundUI() {
        hitButton.setVisible(false);
        standButton.setVisible(false);

        updateCurrencyLabel();
        
        betAmountField.setDisable(false);
        betAmountField.clear();

        playButton.setManaged(true);
        playButton.setVisible(true);
        playButton.setDisable(false);

        if (player.getCurrency() <= 0) {
            playButton.setText("Play Again");
            // keep the winner text visible, but add game over info
            gameStatusLabel.setText(gameStatusLabel.getText() + " You've run out of currency. Game over!");
            currentState = GameState.GAME_OVER;
        } else {
            playButton.setText("Play");
            // do NOT overwrite winner text
            currentState = GameState.READY_TO_START;
        }
    }

    private void updateWinCounts() {
        playerScoreLabel.setText("Player Wins: " + player.getWins());
        dealerScoreLabel.setText("Dealer Wins: " + dealer.getWins());
    }

    private void saveWinCounts() {
        try {
            PrintWriter writer = new PrintWriter("win_counts.txt", "UTF-8");
            writer.println(player.getWins());
            writer.println(dealer.getWins());
            writer.close();
        } catch (FileNotFoundException | UnsupportedEncodingException e) {
            e.printStackTrace();
        }
    }

    private void loadWinCounts() {
        File file = new File("win_counts.txt");
        if (file.exists()) {
            try (Scanner scanner = new Scanner(file)) {
                if (scanner.hasNextInt()) {
                    player.setWins(scanner.nextInt());
                }
                if (scanner.hasNextInt()) {
                    dealer.setWins(scanner.nextInt());
                }
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            }
        }
    }

    private void updateScores() {
        playerValueLabel.setText(String.valueOf(player.valueOfHand()));
        dealerValueLabel.setText(String.valueOf(dealer.valueOfHand()));
    }

    private void updateHandDisplay() {
        playerCardsDisplay.getChildren().clear();
        dealerCardsDisplay.getChildren().clear();

        double cardFitHeight = 80;
        double cardFitWidth = 56;

        for (Card card : player.getHand()) {
            ImageView cardView = new ImageView(card.getImage());
            cardView.setFitHeight(cardFitHeight);
            cardView.setFitWidth(cardFitWidth);
            cardView.setPreserveRatio(true);
            playerCardsDisplay.getChildren().add(cardView);
        }

        for (Card card : dealer.getHand()) {
            ImageView cardView = new ImageView(card.getImage());
            cardView.setFitHeight(cardFitHeight);
            cardView.setFitWidth(cardFitWidth);
            cardView.setPreserveRatio(true);
            dealerCardsDisplay.getChildren().add(cardView);
        }
    }
}
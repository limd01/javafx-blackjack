package project;

import java.util.ArrayList;
import java.util.Random;

public class Player {
	private int currency = 1000;
	private static Deck deck = new Deck();
	private ArrayList<Card> hand = new ArrayList<>();
	private int wins = 0;
	
public Player() {
	this.hand = new ArrayList<>();
	this.wins = 0;
}

public static Deck getDeck() {
	return deck;
}

public ArrayList<Card> getHand(){
	return new ArrayList<>(hand);
}

public int valueOfHand() {
	int value = 0;
	int aces = 0;
	for (Card card: hand) {
		if(card.getFace().equals("A")) {
			aces++;
			value += 11;
		} else {
			value += card.valueOf();
		}
	}
	while (value > 21 && aces > 0) {
		value-= 10;
		aces--;
	}
	return value;
}

public void clearHand() {
	hand.clear();
}

public boolean stand(int otherPlayerValue) {
	int currentValue = valueOfHand();
	if(currentValue > otherPlayerValue) {
	return true;
	} else if (currentValue == otherPlayerValue) {
		return currentValue >= 16 && new Random().nextBoolean();
	}
	return false;
}

public boolean hasBusted(){
	return valueOfHand() > 21;
}

public void incrementWins() {
    wins++;
}

public void setWins(int wins) {
    this.wins = wins;
}

public int getWins() {
    return wins;
}

public void hit(Card card) {
    if (card != null) {
        hand.add(card);
    }
}

public int getCurrency() {
    return currency;
}

public void deductCurrency(int amount) {
    currency -= amount;
}

public void addCurrency(int amount) {
    currency += amount;
}

public void setCurrency(int amount) {
    this.currency = amount;
}
}

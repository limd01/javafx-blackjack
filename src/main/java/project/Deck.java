package project;

import java.util.ArrayList;
import java.util.Collections;

public class Deck {
	private ArrayList<Card> cards = new ArrayList<>();
	public Deck() {
		reset();
	}
public void reset(){
	cards.clear();
	for(String face: Card.Faces) {
		for(int i = 0; i < 4; i++) {
			cards.add(new Card(face));
		}
	}
	Collections.shuffle(cards);
}

public Card dealCard(){
	if(!cards.isEmpty()) {
		return cards.remove(0);
	}
	return null;
}

public void shuffle() {
    Collections.shuffle(cards);
}

}

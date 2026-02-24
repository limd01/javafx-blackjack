package project;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class Card extends ImageView{
	private String face;
	private static final int Height = 130;
	public static final String [] Faces = {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};
	

	public Card(String face) {
		this.face = face;
		setImage(new Image(getClass().getResourceAsStream("/cards/" + face + ".png")));
		setFitHeight(Height);
		setPreserveRatio(true);
	}

	public String getFace(){
		return face;
	}
	
	public int valueOf() {
		if(face.equals("A")) return 11;
		if(face.equals("J") || face.equals("Q") || face.equals("K")) return 10;
		return Integer.parseInt(face);
	}
}

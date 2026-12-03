//javafx imports
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

//java util imports
import java.util.ArrayList;
import java.util.Collections;


public class Uno extends Application 
{
    //card class 
    static abstract class Card 
    {
        private final String color;

        public Card(String color) 
        {this.color = color;}

        public String getColor() 
        {return color;}

        public abstract String getLabel();

        public abstract boolean canPlayOn(Card topCard, String activeColor);

        @Override
        public String toString() 
        {return color + " " + getLabel();}
    }

    static class NumberCard extends Card 
    {
        private final int number;

        public NumberCard(String color, int number) 
        {
            super(color);
            this.number = number;
        }

        public int getNumber() 
        {return number;}

        @Override
        public String getLabel() 
        {return String.valueOf(number);}

        @Override
        public boolean canPlayOn(Card topCard, String activeColor) 
        {
            if (getColor().equals(activeColor)) 
            {return true;}

            if (topCard instanceof NumberCard) 
            {
                NumberCard other = (NumberCard) topCard;
                return this.number == other.number;
            }
            return false;
        }
    }

    static class SpecialCard extends Card 
    {
        private final String action; // SKIP, REVERSE, DRAW_TWO, WILD, WILD_DRAW_FOUR

        public SpecialCard(String color, String action) 
        {
            super(isWildAction(action) ? "WILD" : color);
            this.action = action;
        }

        public String getAction() 
        {return action;}

        public static boolean isWildAction(String action) 
        {return "WILD".equals(action) || "WILD_DRAW_FOUR".equals(action);}

        @Override
        public String getLabel() 
        {return action;}

        @Override
        public boolean canPlayOn(Card topCard, String activeColor) 
        {
            if (isWildAction(action) || getColor().equals(activeColor)) 
            {return true;}

            if (topCard instanceof SpecialCard) 
            {
                SpecialCard other = (SpecialCard) topCard;
                return this.action.equals(other.action);
            }
            return false;
        }
    }


    @Override 
    public void start(Stage primaryStage) 
    {
        //game title and labels
        Label titleLabel = new Label("UNO");
        Label statusLabel = new Label("Welcome! Click Start to begin.");
        Button rulesButton = new Button("Game Rules");
        Button startButton = new Button("Start Game");

        rulesButton.setOnAction(e -> statusLabel.setText("Here are the game rules..."));
        startButton.setOnAction(e -> statusLabel.setText("Game started!"));

        //game window layout
        VBox root = new VBox(15);
        root.getChildren().addAll(titleLabel, statusLabel, rulesButton, startButton);

        Scene scene = new Scene(root, 500, 350);
        scene.setFill(Color.LIGHTGREEN);

        primaryStage.setTitle("UNO");
        primaryStage.setScene(scene);
        primaryStage.show();



    }

    public static void main(String[] args)
    {launch(args);}
 
}

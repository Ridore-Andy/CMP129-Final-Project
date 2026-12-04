//javafx imports
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.TextAlignment;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.effect.DropShadow;


//java util imports
import java.util.ArrayList;
import java.util.Collections;
import java.io.File;



public class Uno extends Application 
{

    private final ArrayList<Card> deck = new ArrayList<>();
    private final ArrayList<Card> playerHand = new ArrayList<>();
    private final ArrayList<Card> computerHand = new ArrayList<>();


    private String activeColor = "RED";

    private Card topCard;

    //card deck
    private void buildDeck() 
    {
        deck.clear();
        String[] colors = {"RED", "YELLOW", "GREEN", "BLUE"};
        String[] actions = {"SKIP", "REVERSE", "DRAW TWO"};

        for (String color : colors) 
        {
            deck.add(new NumberCard(color, 0));
            for (int n = 1; n <= 9; n++) 
            {
                deck.add(new NumberCard(color, n));
                deck.add(new NumberCard(color, n));
            }
            for (String action : actions) 
            {
                deck.add(new SpecialCard(color, action));
                deck.add(new SpecialCard(color, action));
            }
        }

        for (int i = 0; i < 4; i++) 
        {
            deck.add(new SpecialCard("WILD", "WILD"));
            deck.add(new SpecialCard("WILD", "DRAW FOUR"));
        }

        Collections.shuffle(deck);
    }

    //dealing cards to player and computer
    private void dealCards() 
    {
        playerHand.clear();
        for (int i = 0; i < 7; i++) 
        {playerHand.add(deck.remove(deck.size() - 1));}

        computerHand.clear();
        for (int i = 0; i < 7; i++) 
        {computerHand.add(deck.remove(deck.size() - 1));}
    }

    //drawing cards from the deck
    private void drawCard(ArrayList<Card> hand) 
    {
        if (!deck.isEmpty()) 
        {hand.add(deck.remove(deck.size() - 1));}

        else if (deck.isEmpty()) 
        {System.out.println("Deck is empty. Cannot draw a card.");}
    }

    //refill deck from discard pile
    private void refillDeck()
    {

    }

    //setting the top card
    private void setTopCard(Card card) 
    {
        topCard = card;
        activeColor = card.getColor();
    }

    //computer actions
    private void computerTurn()
    {
        
    }

    //player's turn
    private void playerTurn()
    {
        
    }


    //creating the cards for ui
    private StackPane createCardSlot(double width, double height, String labelText) 
    {
        DropShadow shadow = new DropShadow();
        shadow.setOffsetY(4);

        Rectangle box = new Rectangle(width, height);
        box.setFill(Color.WHITE);
        box.setStroke(Color.BLACK);
        box.setStrokeWidth(2);
        box.setEffect(shadow);

        StackPane slot = new StackPane();
        slot.getChildren().add(box);
        
        return slot;
    }

    //game stage
    @Override 
    public void start(Stage primaryStage) 
    {
       
        /*//sound and sound button
        File soundFile = new File("src/sound/uno_sound.mp3");
        Media sound = new Media(soundFile.toURI().toString());
        MediaPlayer soundPlayer = new MediaPlayer(sound);*/

        Button soundButton = new Button("Sound");
        HBox soundButtonBox = new HBox(soundButton);
        soundButtonBox.setAlignment(Pos.TOP_RIGHT);

        //computer card slots
        Label computerLabel = new Label("Computer");
        HBox computerHand = new HBox(8);
        computerHand.setAlignment(Pos.CENTER);
        for (int i = 0; i < 7; i++) 
        {
            computerHand.getChildren().add(createCardSlot(55, 90, ""));
        }

        VBox topSection = new VBox(8, soundButtonBox, computerLabel, computerHand);
        topSection.setAlignment(Pos.CENTER);

        //table box with draw card, turn text, New Game, and top card
        StackPane drawCardSlot = createCardSlot(95, 155, "Draw\nCard");
        StackPane topCardSlot = createCardSlot(95, 155, "Top\nCard");

        Label turnInfoLabel = new Label("Turn info");
        turnInfoLabel.setTextAlignment(TextAlignment.CENTER);
        turnInfoLabel.setAlignment(Pos.CENTER);

        Button newGameButton = new Button("New Game");
        newGameButton.setOnAction(e -> //event actions for button
        {
            buildDeck();
            dealCards();
            setTopCard(deck.remove(deck.size() - 1));
            turnInfoLabel.setText("New game started.\nYour turn.");
        });

        Button rulesButton = new Button("Rules");
        rulesButton.setOnAction(e -> //event actions for button
        {
            turnInfoLabel.setText("UNO Rules:\n1. Match the top card by color or number.\n2. Special cards have unique actions.\n3. First to empty hand wins.");
        });

        VBox middleColumn = new VBox(22, turnInfoLabel, newGameButton, rulesButton);
        middleColumn.setAlignment(Pos.CENTER);

        HBox centerBox = new HBox(24, drawCardSlot, middleColumn, topCardSlot);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setPadding(new Insets(14));
        centerBox.setMaxWidth(500);
        centerBox.setMaxHeight(200);
        centerBox.setStyle("-fx-border-color: black; -fx-border-width: 2.5; -fx-background-color: lightgray;");

        //player card slots
        HBox playerHand = new HBox(8);
        playerHand.setAlignment(Pos.CENTER);
        for (int i = 0; i < 7; i++) 
        {
            playerHand.getChildren().add(createCardSlot(74, 122, ""));
        }

        Label playerLabel = new Label("Player");

        VBox bottomSection = new VBox(8, playerHand, playerLabel);
        bottomSection.setAlignment(Pos.CENTER);

        //base layout
        BorderPane root = new BorderPane();

        root.setPadding(new Insets(16, 24, 16, 24));
        root.setStyle("-fx-background-color: tomato;");
        root.setTop(topSection);
        root.setCenter(centerBox);
        root.setBottom(bottomSection);

        Scene scene = new Scene(root, 720, 620);
        primaryStage.setTitle("UNO");
        primaryStage.setScene(scene);
        primaryStage.show();
        
    }

    public static void main(String[] args)
    {launch(args);}

}

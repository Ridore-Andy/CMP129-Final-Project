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


public class Uno extends Application 
{
    //instance variables
    private final ArrayList<Card> deck = new ArrayList<>();
    private final ArrayList<Card> playerHand = new ArrayList<>();
    private final ArrayList<Card> computerHand = new ArrayList<>();
    private final ArrayList<Card> discardPile = new ArrayList<>();

    private String activeColor = "RED";
    private Card topCard;
    private boolean playerTurnActive = true;
    private boolean gameOver = false;

    private HBox computerHandBox;
    private HBox playerHandBox;
    private StackPane drawCardSlot;
    private StackPane topCardSlot;
    private Label turnInfoLabel;
    private Label playerLabel;
    private Label computerLabel;

    //game mechanics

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
        {drawCard(playerHand);}

        computerHand.clear();
        for (int i = 0; i < 7; i++) 
        {drawCard(computerHand);}
    }

    //drawing cards from the deck
    private Card drawCard(ArrayList<Card> hand) 
    {
        if (!deck.isEmpty()) 
        {
            Card card = deck.remove(deck.size() - 1);
            hand.add(card);
            return card;
        }
        return null;
    }

    //setting the top card
    private void setTopCard(Card card) 
    {
        topCard = card;
        discardPile.add(card);
        if ("WILD".equals(card.getColor())) 
        {activeColor = "RED";} 
        else 
        {activeColor = card.getColor();}
    }

    //picking card color
    private String pickColor(ArrayList<Card> hand) 
    {
        String[] colors = {"RED", "YELLOW", "GREEN", "BLUE"};
        int[] counts = new int[4];
        for (int i = 0; i < hand.size(); i++) 
        {
            String cardColor = hand.get(i).getColor();
            for (int j = 0; j < colors.length; j++) 
            {
                if (colors[j].equals(cardColor)) 
                {counts[j]++;}
            }
        }
        int bestIdx = 0;
        for (int i = 1; i < counts.length; i++) 
        {
            if (counts[i] > counts[bestIdx]) 
            {bestIdx = i;}
        }

        return colors[bestIdx];
    }

    //choosing wild card color
    private String chooseWildColor(boolean playedByPlayer)
    {
        if (playedByPlayer)
        {return pickColor(playerHand);}
        else
        {return pickColor(computerHand);}
    }

    //special card actions
    private boolean applyCardEffect(Card playedCard, boolean playedByPlayer) 
    {
        boolean grantsExtraTurn = false;

        if (playedCard instanceof SpecialCard) 
        {
            ArrayList<Card> opponentHand;
            String opponentName;
            String actorName;

            if (playedByPlayer)
            {
                opponentHand = computerHand;
                opponentName = "Computer";
                actorName = "Player";
            }
            else
            {
                opponentHand = playerHand;
                opponentName = "Player";
                actorName = "Computer";
            }

            if (playedCard instanceof SpecialCard)
            {
                SpecialCard special = (SpecialCard) playedCard;
                String action = special.getAction();

                if ("WILD".equals(action))
                {
                    activeColor = chooseWildColor(playedByPlayer);
                    turnInfoLabel.setText(actorName + " played WILD (" + activeColor + ").");
                }
                else if ("DRAW FOUR".equals(action))
                {
                    activeColor = chooseWildColor(playedByPlayer);
                    for (int i = 0; i < 4; i++)
                    {drawCard(opponentHand);}
                    grantsExtraTurn = true;
                    turnInfoLabel.setText(actorName + " played +4 (" + activeColor + ")! " + opponentName + " draws 4.");
                }
                else if ("SKIP".equals(action) || "REVERSE".equals(action))
                {
                    grantsExtraTurn = true;
                    turnInfoLabel.setText(actorName + " played " + action + "! " + opponentName + " is skipped.");
                }
                else if ("DRAW TWO".equals(action))
                {
                    drawCard(opponentHand);
                    drawCard(opponentHand);
                    grantsExtraTurn = true;
                    turnInfoLabel.setText(actorName + " played DRAW TWO! " + opponentName + " draws 2.");
                }
            }
            else
            {turnInfoLabel.setText(actorName + " played " + playedCard + ".");}
        }
        return grantsExtraTurn;
    }

    //computer actions
    private void computerTurn()
    {
        if (gameOver || playerTurnActive)
        {return;}

        Card chosen = null;
        for (int i = 0; i < computerHand.size(); i++)
        {
            if (chosen == null && computerHand.get(i).canPlayOn(topCard, activeColor))
            {chosen = computerHand.get(i);}
        }

        if (chosen != null)
        {
            computerHand.remove(chosen);
            setTopCard(chosen);

            if (checkWinCondition())
            {return;}

            boolean extraTurn = applyCardEffect(chosen, false);
            playerTurnActive = !extraTurn;
            refreshUI();

            if (!gameOver && !playerTurnActive)
            {computerTurn();}
        }
        else
        {
            drawCard(computerHand);
            turnInfoLabel.setText("Computer drew a card. Your turn.");
            playerTurnActive = true;
            refreshUI();
        }
    }

    //player's turn
    private void playerTurn(Card selectedCard)
    {
        if (gameOver || !playerTurnActive || selectedCard == null) 
        {return;}

        if (!selectedCard.canPlayOn(topCard, activeColor)) 
        {
            turnInfoLabel.setText("Cannot play " + selectedCard + " on " + topCard + " (" + activeColor + ").");
            return;
        }

        playerHand.remove(selectedCard);
        setTopCard(selectedCard);

        if (checkWinCondition()) 
        {return;}

        boolean extraTurn = applyCardEffect(selectedCard, true);
        playerTurnActive = extraTurn;
        refreshUI();

        if (!gameOver && !playerTurnActive) 
        {computerTurn();}
    }

    private void playerDrawAction() 
    {
        if (gameOver || !playerTurnActive) 
        {return;}

        Card drawn = drawCard(playerHand);
        playerTurnActive = false;
        if (drawn != null) 
        {turnInfoLabel.setText("Player drew " + drawn + ". Computer's turn.");} 
        else 
        {turnInfoLabel.setText("No cards left to draw. Computer's turn.");}
        refreshUI();

        if (!gameOver) 
        {computerTurn();}
    }
    

    private boolean checkWinCondition() 
    {
        if (playerHand.isEmpty()) 
        {
            gameOver = true;
            turnInfoLabel.setText("Player wins! Click New Game to play again.");
            refreshUI();
            return true;
        }
        if (computerHand.isEmpty()) 
        {
            gameOver = true;
            turnInfoLabel.setText("Computer wins! Click New Game to play again.");
            refreshUI();
            return true;
        }
        return false;
    }

    //game visuals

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

    //card view
    private StackPane createCardView(Card card, boolean faceDown, double width, double height, String fallbackText) 
    {
        DropShadow shadow = new DropShadow();
        shadow.setOffsetY(4);

        Rectangle box = new Rectangle(width, height);
        box.setStroke(Color.BLACK);
        box.setStrokeWidth(2);
        box.setEffect(shadow);

        Label text = new Label();
        text.setWrapText(true);
        text.setTextAlignment(TextAlignment.CENTER);
        text.setAlignment(Pos.CENTER);

        if (faceDown) 
        {
            box.setFill(Color.DARKSLATEGRAY);
            text.setText("UNO");
            text.setTextFill(Color.GOLD);
        } 
        else if (card != null) 
        {
            box.setFill(setCardColor(card.getColor()));
            text.setText(card.getLabel());
            text.setTextFill("YELLOW".equals(card.getColor()) ? Color.BLACK : Color.WHITE);
        } 
        else 
        {
            box.setFill(Color.WHITE);
            text.setText(fallbackText);
            text.setTextFill(Color.BLACK);
        }

        StackPane slot = new StackPane();
        slot.getChildren().addAll(box, text);
        return slot;
    }


    //setting the color of the cards
    private Color setCardColor(String colorName) 
    {
        if ("RED".equals(colorName)) return Color.CRIMSON;
        if ("YELLOW".equals(colorName)) return Color.GOLD;
        if ("GREEN".equals(colorName)) return Color.FORESTGREEN;
        if ("BLUE".equals(colorName)) return Color.DODGERBLUE;
        return Color.DARKSLATEGRAY;
    }

    //refreshing the ui
    private void refreshUI() 
    {
        computerLabel.setText("Computer (" + computerHand.size() + ")");
        playerLabel.setText("Player (" + playerHand.size() + ") | Color: " + activeColor);

        computerHandBox.getChildren().clear();
        for (int i = 0; i < computerHand.size(); i++)
        {
            computerHandBox.getChildren().add(createCardView(null, true, 55, 90, ""));
        }

        drawCardSlot.getChildren().setAll(createCardView(null, true, 95, 155, "Draw\nCard").getChildren());
        topCardSlot.getChildren().setAll(createCardView(topCard, false, 95, 155, "Top\nCard").getChildren());

        playerHandBox.getChildren().clear();
        for (int i = 0; i < playerHand.size(); i++)
        {
            Card card = playerHand.get(i);
            StackPane cardNode = createCardView(card, false, 74, 122, "");

            if (!gameOver && playerTurnActive && card.canPlayOn(topCard, activeColor))
            {
                cardNode.setOpacity(1.0);
                cardNode.setOnMouseClicked(e -> playerTurn(card));
            }
            else
            {cardNode.setOpacity(0.5);}

            playerHandBox.getChildren().add(cardNode);
        }
    }


    //game stage
    @Override
    public void start(Stage primaryStage) 
    {
        //computer card slots
        computerLabel = new Label("Computer");
        computerHandBox = new HBox(8);
        computerHandBox.setAlignment(Pos.CENTER);
        for (int i = 0; i < 7; i++) 
        {
            computerHandBox.getChildren().add(createCardSlot(55, 90, ""));
        }

        VBox topSection = new VBox(8, computerLabel, computerHandBox);
        topSection.setAlignment(Pos.CENTER);

        //table box with draw card, turn text, New Game, and top card
        drawCardSlot = createCardSlot(95, 155, "Draw\nCard");
        drawCardSlot.setOnMouseClicked(e -> playerDrawAction());

        topCardSlot = createCardSlot(95, 155, "Top\nCard");

        turnInfoLabel = new Label("Turn info");
        turnInfoLabel.setTextAlignment(TextAlignment.CENTER);
        turnInfoLabel.setAlignment(Pos.CENTER);

        Button newGameButton = new Button("New Game");
        newGameButton.setOnAction(e -> {
            buildDeck();
            dealCards();
            Card starter = drawCard(new ArrayList<>());
            while (starter != null && starter instanceof SpecialCard) 
            {
                deck.add(0, starter);
                starter = drawCard(new ArrayList<>());
            }
            if (starter == null) 
            {starter = new NumberCard("RED", 0);}

            setTopCard(starter);
            playerTurnActive = true;
            gameOver = false;
            turnInfoLabel.setText("New game started.\nYour turn.");
            refreshUI();
        });

        Button rulesButton = new Button("Rules");
        rulesButton.setOnAction(e ->
                turnInfoLabel.setText("UNO Rules:\n1. Match the top card by color or number.\n2. Special cards have unique actions.\n3. First to empty hand wins.")
        );

        VBox middleColumn = new VBox(22, turnInfoLabel, newGameButton, rulesButton);
        middleColumn.setAlignment(Pos.CENTER);

        HBox centerBox = new HBox(24, drawCardSlot, middleColumn, topCardSlot);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setPadding(new Insets(14));
        centerBox.setMaxWidth(600);
        centerBox.setMaxHeight(200);
        centerBox.setStyle("-fx-border-color: black; -fx-border-width: 2.5; -fx-background-color: lightgray;");

        //player card slots
        playerHandBox = new HBox(8);
        playerHandBox.setAlignment(Pos.CENTER);
        for (int i = 0; i < 7; i++) 
        {
            playerHandBox.getChildren().add(createCardSlot(74, 122, ""));
        }

        playerLabel = new Label("Player");

        VBox bottomSection = new VBox(8, playerHandBox, playerLabel);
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

//javafx imports
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class Uno extends Application 
{
    @Override 
    public void start(Stage primaryStage) 
    {
        Label titleLabel = new Label("UNO");
        Label statusLabel = new Label("Welcome! Click Start to begin.");
        Button rulesButton = new Button("Game Rules");
        Button startButton = new Button("Start Game");

        rulesButton.setOnAction(e -> statusLabel.setText("Here are the game rules..."));
        startButton.setOnAction(e -> statusLabel.setText("Game started!"));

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

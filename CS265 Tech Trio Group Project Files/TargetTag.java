// The Tech Trio

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.layout.BorderPane;
import static javafx.application.Application.launch;
import javafx.scene.input.*;
import javafx.application.Application;
import javafx.event.EventHandler;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.paint.Color;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.scene.control.Label;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import javafx.scene.control.Button;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.animation.KeyValue;
import javafx.beans.property.IntegerProperty;
import javafx.scene.image.Image;
import javafx.scene.paint.ImagePattern;
import javafx.scene.media.AudioClip;
 

public class TargetTag extends Application {
    
  @Override // Override the start method in the Application class
  public void start(Stage primaryStage) {
    // Create the main menu
    menuPane menuPane = new menuPane();
    menuPane.setStyle("-fx-border-color: red");
    
    BorderPane mpane = new BorderPane();
    mpane.setCenter(menuPane);
    
    // Create the difficulty selector
    selectDifficulty sd = new selectDifficulty();
    
    // Create the gamePane
    gamePane gamePane = new gamePane();
    
    // Add functionality to the buttons
    menuPane.singlePlayer.setOnAction(e -> {
            gamePane.setMultiPlayer(false);
            displayDifficulty(primaryStage, sd);
        });
    
    menuPane.multiPlayer.setOnAction(e -> {
            gamePane.setMultiPlayer(true);
            displayDifficulty(primaryStage, sd);
        });
    
    menuPane.multNoComp.setOnAction(e -> {
            gamePane.setMultiPlayer(true);
            gamePane.wComputer = false;
            displayDifficulty(primaryStage, sd);
        });
    
    menuPane.graphics.setOnAction(e -> {
            gamePane.graphics = true;
            menuPane.turnOnBackground();
            sd.turnOnBackground();
        });
    
    // Add functionality to the difficulty selector buttons
    sd.easy.setOnAction(e -> {
            Ship.setSpeed(1.5);
            gamePane.setRate(20);
            displayGame(primaryStage, gamePane);
        });
    
    sd.medium.setOnAction(e -> {
            Ship.setSpeed(1.5);
            gamePane.setRate(15);
            displayGame(primaryStage, gamePane);
        });
    
    sd.hard.setOnAction(e -> {
            Ship.setSpeed(1.3);
            gamePane.setRate(10);
            displayGame(primaryStage, gamePane);
        });

 

 

 

    // Create a scene and place the pane in the stage
    Scene menuScene = new Scene(mpane, 600, 600);
    primaryStage.setTitle("Target Tag"); // Set the stage title
    primaryStage.setScene(menuScene); // Place the scene in the stage
    primaryStage.show(); // Display the 
      
  }
  
  public void displayDifficulty(Stage primaryStage, selectDifficulty sd) {
    // Call the pane object
    sd.setStyle("-fx-border-color: red");
    
    BorderPane pane = new BorderPane();
    pane.setCenter(sd);

 

 

 

    // Create a scene and place the pane in the stage
    Scene scene = new Scene(pane, 600, 600);
    primaryStage.setScene(scene); // Place the scene in the stage
  }
  
  public void displayGame(Stage primaryStage, gamePane gamePane) {
    // Call the pane object
    gamePane.setStyle("-fx-border-color: red");
    
    BorderPane pane = new BorderPane();
    pane.setCenter(gamePane);

 

 

 

    // Create a scene and place the pane in the stage
    Scene scene = new Scene(pane, 600, 600);
    primaryStage.setScene(scene); // Place the scene in the stage
    
    // Event handler to handle user input when key is pressed
    scene.setOnKeyPressed(new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent event) {
                switch (event.getCode()) {
                    case UP:  gamePane.up = true;  ; break;
                    case DOWN: gamePane.down = true; ; break;
                    case LEFT: gamePane.left = true; ; break;
                    case RIGHT: gamePane.right = true; ;break;
                    case M: start(primaryStage); 
                            gamePane.animation.stop(); ;break;
                    // if multiplayer is selected
                    case W: gamePane.p2Up = true; break;  // Justin: Edit ease of play
                    case S: gamePane.p2Down = true; break; // Justin: Edit ease of play
                    case A: gamePane.p2Left = true; break; // Justin: Edit ease of play
                    case D: gamePane.p2Right = true; break; // Justin: Edit ease of play
                    
                    // Button to start the game
                    case ENTER: 
                        if (gamePane.isPlaying == false) {
                            gamePane.startTimer();
                        }
                    case P: // Press P to toggle pause
                        if (gamePane.isPlaying == true) {
                        gamePane.togglePause();
                        }
                        break;
                }
            }
    });
    
    // Event handler to detect when key is released
    scene.setOnKeyReleased(new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent event) {
                switch (event.getCode()) {
                    case UP:  gamePane.up = false;  ; break;
                    case DOWN: gamePane.down = false; ; break;
                    case LEFT: gamePane.left = false; ; break;
                    case RIGHT: gamePane.right = false; ;break;
                    // If multiplayer is selected
                    case W: gamePane.p2Up = false; break; // Justin: Edit ease of play
                    case S: gamePane.p2Down = false; break; // Justin: Edit ease of play
                    case A: gamePane.p2Left = false; break; // Justin: Edit ease of play
                    case D: gamePane.p2Right = false; break; // Justin: Edit ease of play
                }
            }
    });
    
    // Create the game board with the correct settings
    gamePane.createGameBoard();
  }

 

 

 

  private class gamePane extends Pane {
    boolean up;
    boolean down;
    boolean left;
    boolean right;
    Ship ship;
    Opponent opponent;
    Ship p2;
    Target target;
    Boolean isPlaying = false; // variable to detect if game is in progress
    Integer playerScore = 0;
    Integer opponentScore = 0;
    Integer p2Score = 0;
    Label label;
    Label statusLbl;
    Label startLbl;
    Font font;
    Timeline animation = new Timeline();
    boolean multiPlayer;
    boolean p2Up;
    boolean p2Down;
    boolean p2Left;
    boolean p2Right;
    private static final Integer STARTTIME = 3;
    private Timeline timeline;
    private IntegerProperty timeSeconds = new SimpleIntegerProperty(STARTTIME);
    Label timer;
    boolean graphics = false;
    boolean wComputer = true;
    boolean paused = false;  //Variable to track the pause state
    AudioClip ping;
    double rate = 10;

 
    public gamePane() {


    }
    
    private void createGameBoard() {
    // Create the player's ship
    ship = new Ship(100,500,20,Color.RED);
    getChildren().add(ship);
    
    // Create the opponents ship
    opponent = new Opponent(500,500,20,Color.BLUE);
    if (wComputer == true) {
        getChildren().add(opponent);
    }
    
    // Create the 2nd player ship if mutliplayer is selected
    if (multiPlayer == true) {
        p2 = new Ship(300, 500, 20, Color.GREEN);
        getChildren().add(p2);
        if (wComputer == false) {
           p2.setCenterX(500);
           p2.setCenterY(500);
        }
    }
        
    // Create the targets
    target = new Target(40,40,Color.ORANGE);
    target.setX(300);
    target.setY(250);
    getChildren().add(target);
    
    // Create the score board
    font = new Font(20);
    label = new Label();
    label.setFont(font);
    label.setLayoutX(75);
    label.setLayoutY(0);
    if (multiPlayer == true && wComputer == true) {
        label.setText("Player1 Score: " + playerScore + " | Player2 Score: " + p2Score + " | Opponent Score: " + opponentScore);
    }
    else if (multiPlayer == true && wComputer == false) {
        label.setText("Player1 Score: " + playerScore + " | Player2 Score: " + p2Score);
    }
    else {
        label.setText("Your Score: " + playerScore + " | Opponents Score: " + opponentScore);
    }
    getChildren().add(label);
    
    // Create the status label
    statusLbl = new Label();
    statusLbl.setFont(Font.font("Verdana", FontWeight.BOLD, 20));
    //statusLbl.setStyle("-fx-font-size: 2em;");
    statusLbl.setTextFill(Color.ORANGE);
    statusLbl.setLayoutX(25);
    statusLbl.setLayoutY(150);
    statusLbl.setText("");
    getChildren().add(statusLbl);
    
    // Create the start label to say how to start the game
    startLbl = new Label();
    startLbl.setFont(font);
    startLbl.setStyle("-fx-font-size: 3em;");
    startLbl.setTextFill(Color.FIREBRICK);
    startLbl.setLayoutX(110);
    startLbl.setLayoutY(200);
    startLbl.setText("Press ENTER to start");
    getChildren().add(startLbl);
    
    // Add graphics to the game objects
    if (graphics == true) {
        turnOnGraphics();
    }
    
    // Create the game loop
    this.animation = new Timeline(
            new KeyFrame(Duration.millis(rate), e -> game()));
          animation.setCycleCount(Timeline.INDEFINITE);
    
    }
    
    private void startGame() {
        // Reset the game
        ship.setCenterX(100);
        ship.setCenterY(500);
        
        if (wComputer == false) {
            opponent.setCenterX(650); // if the comuter is not playing
            opponent.setCenterY(650); // place the ship off of the gamePane
        }
        else {
            opponent.setCenterX(500);
            opponent.setCenterY(500);
        }
        
        if (multiPlayer == true) {
            if (wComputer == false) {
                p2.setCenterX(500);
                p2.setCenterY(500);
            }
            else {
                p2.setCenterX(300);
                p2.setCenterY(500);
            }
        }
        
        target.setX(300);
        target.setY(250);
        
        playerScore = 0;
        opponentScore = 0;
        p2Score = 0;
        
        // State that the game is in progress
        isPlaying = true;
        
        // Start the game loop
          animation.play(); // Start animation
          
        // Clear the status lbl
        statusLbl.setText("");
        startLbl.setText("");
    }
  
    
    private void game() {    
        // Move player ship
        moveShip();
        
        // Move the opponent ship
        if (wComputer == true) {
            moveOpponent();
        }
        // Move player2's ship if multiplayer was selected
        if (multiPlayer == true) {
            moveP2();
        }
        // Check for intersections between objects and update score and move the target if one happens
        if (intersects(ship,target)) {
                updatePlayerScore();
                target.moveTarget();
                if (graphics) {
                    ping.play();
                }
            }
        else if (compIntersects(opponent, target)) {
            updateOpponentScore();
            target.moveTarget();
            if (graphics) {
                ping.play();
            }
        }
        else if (multiPlayer==true && intersects(p2, target)) {
            updateP2Score();
            target.moveTarget();
            if (graphics) {
                ping.play();
            }
        }
        
        // Check score and output results
        if (playerScore == 20) {
            isPlaying = false;
            
            // Stop the game loop
            animation.stop();
            
            // Declare the winnre
            if (multiPlayer == true) {
               statusLbl.setText("Player 1 Wins!"); 
            }
            else {
            statusLbl.setText("Congratulations!  You Won!");
            }
            
            startLbl.setText("Press ENTER to play again");
        }
        else if (opponentScore == 20) {
            isPlaying = false;
            
            // Stop the game loop
            animation.stop();
            
            // Declare the winner
            statusLbl.setText("You Lost. The Computer Won the Race This Time.");
            startLbl.setText("Press ENTER to play again");
        }
        else if (p2Score == 20) {
            isPlaying = false;
            
            // Stop the game loop
            animation.stop();
            
            // Declare the winner
            statusLbl.setText("Player 2 Wins!");
            startLbl.setText("Press ENTER to play again");
        }
    }
    
    public void moveShip() {
        // Function to detect when to move the player object
       if (isPlaying == true) {
        if (up == true) {
            ship.moveShipUp(this);
            timer.setText("");
        }
        if (down == true) {
            ship.moveShipDown(this);
            timer.setText("");
        }
        if (left == true) {
            ship.moveShipLeft(this);
            timer.setText("");
        }
        if (right == true) {
            ship.moveShipRight(this);
            timer.setText("");
        }
    }
    }
    
        public void togglePause() {
            paused = !paused;
            if (paused) {
                animation.pause();
                statusLbl.setText("Paused");
            } else {
                animation.play();
                statusLbl.setText("");
            }
        }
    
    // Method to update score after event occurs
    public void updatePlayerScore() {
        playerScore++;
        if (multiPlayer == true && wComputer == true) {
            label.setText("Player1 Score: " + playerScore + " | Player2 Score: " + p2Score + " | Opponent Score: " + opponentScore);
        }
        else if (multiPlayer == true && wComputer == false) {
            label.setText("Player1 Score: " + playerScore + " | Player2 Score: " + p2Score);
        }
        else {
            label.setText("Your Score: " + playerScore + " | Opponents Score: " + opponentScore);
        }
    }
    
    // Method to update opponent score
    public void updateOpponentScore() {
        opponentScore++;
        if (multiPlayer == true) {
            label.setText("Player1 Score: " + playerScore + " | Player2 Score: " + p2Score + " | Opponent Score: " + opponentScore);
        }
        else {
            label.setText("Your Score: " + playerScore + " | Opponents Score: " + opponentScore);
        }
    }
    
    // Method to update player2's score
    public void updateP2Score() {
        p2Score++;
        if (multiPlayer == true && wComputer == false) {
            label.setText("Player1 Score: " + playerScore + " | Player2 Score: " + p2Score);
        }
        else {
            label.setText("Player1 Score: " + playerScore + " | Player2 Score: " + p2Score + " | Opponent Score: " + opponentScore);
        }
    }
    
    // Method to test if the player intersects the target
    public boolean intersects(Ship rect1, Target rect2) {
  return rect1.getBoundsInParent().intersects(rect2.getBoundsInParent());
    }
    
    // Method to test if the opponent intersects with the target
    public boolean compIntersects(Opponent rect1, Target rect2) {
  return rect1.getBoundsInParent().intersects(rect2.getBoundsInParent());
    }
    
    // Method to move opponent ship
    public void moveOpponent() {
        if (opponent.getCenterY() > target.getY()) {
            opponent.moveShipUp(this);
        }
        else if (opponent.getCenterY() < target.getY()) {
            opponent.moveShipDown(this);
        }
        
        if (opponent.getCenterX() > target.getX()) {
            opponent.moveShipLeft(this);
        }
        else if (opponent.getCenterX() < target.getX()) {
            opponent.moveShipRight(this);
        }
    }
    
    public void setRate(double rate) {
        this.rate = rate;
    }
    
    public void setMultiPlayer(boolean multiPlayer) {
        this.multiPlayer = multiPlayer;
    }
    
        public void moveP2() {
        // Function to detect when to move the player object
       if (isPlaying == true) {
        if (p2Up == true) {
            p2.moveShipUp(this);
        }
        if (p2Down == true) {
            p2.moveShipDown(this);
        }
        if (p2Left == true) {
            p2.moveShipLeft(this);
        }
        if (p2Right == true) {
            p2.moveShipRight(this);
        }
    }
    }
        
        private void startTimer() {
        timer = new Label();
        timer.setLayoutX(275);
        timer.setLayoutY(350);
        getChildren().add(timer);
        // Bind the timerLabel text property to the timeSeconds property
        timer.textProperty().bind(timeSeconds.asString());
        timer.setTextFill(Color.RED);
        timer.setStyle("-fx-font-size: 4em;");

 

 

 

                if (timeline != null) {
                    timeline.stop();
                }
                timeSeconds.set(STARTTIME);
                timeline = new Timeline();
                timeline.getKeyFrames().add(
                        new KeyFrame(Duration.seconds(STARTTIME-1),
                        new KeyValue(timeSeconds, 1)));
                timeline.playFromStart();
                timeline.setOnFinished(e -> {
                    timer.textProperty().unbind();
                    timer.setText("GO!");
                    startGame();
                });
    }
        
        public void turnOnGraphics() {
            // Add the ship image to the player1 object
            Image iShip = new Image("images/ship.png");
            ship.setFill(new ImagePattern(iShip,0,0,1,1,true));
            
            // Add the ship image to the opponent object
            Image iOShip = new Image("images/ship2.png");
            opponent.setFill(new ImagePattern(iOShip,0,0,1,1,true));
            
            // Add a target image to the target object
            Image iTarget = new Image("images/target.png");
            target.setFill(new ImagePattern(iTarget,0,0,1,1,true));
            
            // If multiplayer is selected add graphics to the p2 object
            if (multiPlayer == true) {
            Image iP2Ship = new Image("images/ship3.png");
            p2.setFill(new ImagePattern(iP2Ship,0,0,1,1,true));
            }
            
            // Add a background to the gamePane
            Image sky = new Image("images/sky2.png");
            Rectangle gameBack = new Rectangle(600, 600);
            gameBack.setFill(new ImagePattern(sky, 0, 0, 1, 1, true));
            getChildren().add(0, gameBack);
            
            // Create an audio clip that plays when the ship hits a target
            ping = new AudioClip(this.getClass().getResource("/images/ping-82822.mp3").toExternalForm());
            
        }

 

 

 

  }
  
  private class menuPane extends Pane {
      Label title;
      Button singlePlayer;
      Button multiPlayer;
      Button multNoComp;
      Button graphics;
      
      public menuPane() {
        // Create the start label
        title = new Label();
        //title.setFont(font);
        title.setLayoutX(50);
        title.setLayoutY(180);
        title.setText("Welcome to Target Tag. The goal of the game is to collect the targets before your opponents, "
                + "but watch out! Targets move after each hit.  To play select your mode.  In single player mode, "
                + "use the keypads to move your ship. In multiplayer mode player two uses the W,A,S, and D keys "
                + "in the shape of the keypad.  Good luck catching those targets! Press 'P' to pause the game. "
                + "Press the 'M' key to return to this menu.");
        title.setWrapText(true);
        title.setPrefWidth(500);
        getChildren().add(title);
        
        // Create the graphics label
        Label graphicsLbl = new Label();
        graphicsLbl.setLayoutX(50);
        graphicsLbl.setLayoutY(475);
        graphicsLbl.setWrapText(true);
        graphicsLbl.setPrefWidth(500);
        graphicsLbl.setText("If your computer has the correct paths for each image file, select the 'Turn On Graphics' button"
                + " to play this game with graphics.");
        getChildren().add(graphicsLbl);
        
        // Create the button
        singlePlayer = new Button();
        singlePlayer.setLayoutX(65);
        singlePlayer.setLayoutY(350);
        singlePlayer.setText("Single Player");
        getChildren().add(singlePlayer);
        
        // Create the multiplayer button
        multiPlayer = new Button();
        multiPlayer.setLayoutX(455);
        multiPlayer.setLayoutY(345);
        multiPlayer.setText("MultiPlayer");
        getChildren().add(multiPlayer);
        
        // Create the 2 player button
        multNoComp = new Button();
        multNoComp.setLayoutX(275);
        multNoComp.setLayoutY(350);
        multNoComp.setText("2 Players");
        getChildren().add(multNoComp);
        
        // Create the botton to turn on graphics
        graphics = new Button();
        graphics.setLayoutX(240);
        graphics.setLayoutY(555);
        graphics.setText("Turn On Graphics");
        getChildren().add(graphics);
        
      }
      
      public void turnOnBackground() {
          // Add a background to the menuPane
            Image start = new Image("images/mainMenu3.png");
            Rectangle menuBack = new Rectangle(600, 600);
            menuBack.setFill(new ImagePattern(start, 0, 0, 1, 1, true));
            getChildren().add(0, menuBack);
      }
  }
  
  private class selectDifficulty extends Pane {
      Label message;
      Button easy;
      Button medium;
      Button hard;
      
      selectDifficulty() {
        // Create the graphics label
        message = new Label();
        message.setLayoutX(100);
        message.setLayoutY(200);
        message.setTextFill(Color.BLUE);
        message.setStyle("-fx-font-size: 4em;");
        message.setText("Select your difficulty");
        getChildren().add(message);
          
          // Create the button
        easy = new Button();
        easy.setLayoutX(65);
        easy.setLayoutY(350);
        easy.setText("Easy");
        getChildren().add(easy);
        
        // Create the multiplayer button
        medium = new Button();
        medium.setLayoutX(260);
        medium.setLayoutY(345);
        medium.setText("Medium");
        getChildren().add(medium);
        
        // Create the botton to turn on graphics
        hard = new Button();
        hard.setLayoutX(455);
        hard.setLayoutY(350);
        hard.setText("Hard");
        getChildren().add(hard);
      }
      
      public void turnOnBackground() {
       // Add a background to the menuPane
        Image start = new Image("images/mainMenu4.png");
        Rectangle menuBack = new Rectangle(600, 600);
        menuBack.setFill(new ImagePattern(start, 0, 0, 1, 1, true));
        getChildren().add(0, menuBack);
      }
  }

 

 

 

  class Ship extends Circle {
      public static double speed;

 

 

 

    Ship(double x, double y, double radius, Color color) {
      super(x, y, radius);
      setFill(color); // Set ball color
    }
    
    public void moveShipUp(Pane pane) {
        // Check boundries and move ship up
        if (this.getCenterY() < 0) {
            this.setCenterY(this.getCenterY() + 10);
        }
        else {
            this.setCenterY(this.getCenterY() - speed);
        }
    }
    
    public void moveShipDown(Pane pane) {
        // Check boundries and move ship down
        if (this.getCenterY() > pane.getHeight()) {
            this.setCenterY(this.getCenterY() - 10);
        }
        else {
            this.setCenterY(this.getCenterY() + speed);
        }
    }
    
    public void moveShipRight(Pane pane) {
        // Check boundries and move ship right
        if (this.getCenterX() > pane.getWidth()) {
            this.setCenterX(this.getCenterX() - 10);
        }
        else {
            this.setCenterX(this.getCenterX() + speed);
        }
    }
    
    public void moveShipLeft(Pane pane) {
        // Check boundries and move ship left
        if (this.getCenterX() < 0) {
            this.setCenterX(this.getCenterX() + 10);
        }
        else {
            this.setCenterX(this.getCenterX() - speed);
        }
    }
    
    public static void setSpeed(double speed) {
        Ship.speed = speed;
    }
  }
  
  
  
  class Target extends Rectangle {
      int xPoint;
      int yPoint;

 

 

 

    Target(double x, double y, Color color) {
      super(x, y);
      setFill(color); // Set target color
    }
    
    public void moveTarget() {
        // Place the target at a random point in the pane
        xPoint = (int)(Math.random()*560);
        yPoint = (int)(Math.random()*560);
        this.setX(xPoint);
        this.setY(yPoint);
    }
  }
  
  class Opponent extends Circle {

 

 

 

    Opponent(double x, double y, double radius, Color color) {
      super(x, y, radius);
      setFill(color); // Set ball color
    }
    
    public void moveShipUp(Pane pane) {
        // Check boundries and move ship up
        if (this.getCenterY() < 0) {
            this.setCenterY(this.getCenterY() + 10);
        }
        else {
            this.setCenterY(this.getCenterY() - 1);
        }
    }
    
    public void moveShipDown(Pane pane) {
        // Check boundries and move ship down
        if (this.getCenterY() > pane.getHeight()) {
            this.setCenterY(this.getCenterY() - 10);
        }
        else {
            this.setCenterY(this.getCenterY() + 1);
        }
    }
    
    public void moveShipRight(Pane pane) {
        // Check boundries and move ship right
        if (this.getCenterX() > pane.getWidth()) {
            this.setCenterX(this.getCenterX() - 10);
        }
        else {
            this.setCenterX(this.getCenterX() + 1);
        }
    }
    
    public void moveShipLeft(Pane pane) {
        // Check boundries and move ship left
        if (this.getCenterX() < 0) {
            this.setCenterX(this.getCenterX() + 10);
        }
        else {
            this.setCenterX(this.getCenterX() - 1);
        }
    }
  }
  
  /**
   * The main method is only needed for the IDE with limited
   * JavaFX support. Not needed for running from the command line.
   */
  public static void main(String[] args) {
    launch(args);
  }
}
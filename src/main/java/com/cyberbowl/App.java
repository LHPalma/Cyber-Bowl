package com.cyberbowl;

import com.cyberbowl.view.LoginView;
import com.cyberbowl.view.MainView;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.stage.Screen;
import javafx.stage.Stage;

public class App extends Application {

    public enum Theme { ARCADE, STRIKE, HOLOGRAM }

    private static App INSTANCE;
    public static App get() { return INSTANCE; }

    private Stage primaryStage;
    private Scene scene;
    private StackPane root;
    private Theme currentTheme = Theme.ARCADE;

    @Override
    public void start(Stage stage) {
        INSTANCE = this;
        this.primaryStage = stage;

        root = new StackPane();
        root.setStyle("-fx-background-color: #04050d;");

        Rectangle2D screen = Screen.getPrimary().getVisualBounds();

        scene = new Scene(root, screen.getWidth(), screen.getHeight());
        scene.getStylesheets().add(getClass().getResource("/com/cyberbowl/styles/app.css").toExternalForm());

        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.F11)
                stage.setFullScreen(!stage.isFullScreen());
        });

        showLogin();

        stage.setTitle("Cyber Bowl · Sistema Operacional");
        var iconUrl = getClass().getResource("/com/cyberbowl/icon/icon.png");
        if (iconUrl != null) stage.getIcons().add(circularIcon(new Image(iconUrl.toExternalForm()), 64));
        stage.setScene(scene);
        stage.setMinWidth(screen.getWidth() * 0.6);
        stage.setMinHeight(screen.getHeight() * 0.6);
        stage.setMaximized(true);
        stage.show();
    }

    public void showLogin() {
        root.getChildren().setAll(new LoginView(this::showMain));
    }

    public void showMain() {
        root.getChildren().setAll(new MainView());
    }

    public StackPane rootPane() { return root; }
    public Scene scene() { return scene; }
    public Stage stage() { return primaryStage; }

    public Theme getCurrentTheme() { return currentTheme; }
    public void setTheme(Theme t) {
        currentTheme = t;
        root.getStyleClass().removeAll("theme-arcade", "theme-strike", "theme-hologram");
        if (t == Theme.STRIKE)   root.getStyleClass().add("theme-strike");
        if (t == Theme.HOLOGRAM) root.getStyleClass().add("theme-hologram");
    }

    private Image circularIcon(Image src, double size) {
        int iSize = (int) size;
        WritableImage result = new WritableImage(iSize, iSize);
        PixelReader reader = src.getPixelReader();
        PixelWriter writer = result.getPixelWriter();
        double cx = size / 2.0, cy = size / 2.0, r = size / 2.0;
        double scaleX = src.getWidth() / size;
        double scaleY = src.getHeight() / size;
        for (int y = 0; y < iSize; y++) {
            for (int x = 0; x < iSize; x++) {
                double dx = x + 0.5 - cx, dy = y + 0.5 - cy;
                if (dx * dx + dy * dy <= r * r) {
                    int sx = (int) Math.min((x + 0.5) * scaleX, src.getWidth() - 1);
                    int sy = (int) Math.min((y + 0.5) * scaleY, src.getHeight() - 1);
                    writer.setColor(x, y, reader.getColor(sx, sy));
                }
            }
        }
        return result;
    }

    public static void main(String[] args) { launch(args); }
}

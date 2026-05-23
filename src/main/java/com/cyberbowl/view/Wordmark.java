package com.cyberbowl.view;

import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.effect.DropShadow;

/** "CYBER BOWL" wordmark — small SVG-like glyph + text. */
public class Wordmark extends HBox {

    public Wordmark(double size) {
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(10);

        Group glyph = buildGlyph(size);

        Text cyber = new Text("CYBER");
        cyber.setFont(Font.font("Chakra Petch", FontWeight.BOLD, size * 0.62));
        cyber.setFill(Color.web("#e8f2ff"));
        cyber.setEffect(UI.dropShadow(Color.web("#00c8e8")));

        Text bowl = new Text("BOWL");
        bowl.setFont(Font.font("Chakra Petch", FontWeight.BOLD, size * 0.62));
        bowl.setFill(Color.web("#e8245a"));
        bowl.setEffect(UI.dropShadow(Color.web("#e8245a")));

        HBox text = new HBox(6, cyber, bowl);
        text.setAlignment(Pos.CENTER_LEFT);

        getChildren().addAll(glyph, text);
    }

    private Group buildGlyph(double size) {
        // Hexagon frame
        Polygon hex = new Polygon(
            18, 2,  32, 10,  32, 26,  18, 34,  4, 26,  4, 10
        );
        hex.setFill(Color.TRANSPARENT);
        hex.setStroke(Color.web("#00c8e8"));
        hex.setStrokeWidth(1.5);
        hex.setEffect(UI.dropShadow(Color.web("#00c8e8")));

        // Inner pin shape
        Path pin = new Path();
        pin.getElements().addAll(
            new MoveTo(18, 8),
            new CubicCurveTo(21, 11, 21, 14, 19, 16),
            new CubicCurveTo(22, 18, 22, 22, 18, 26),
            new CubicCurveTo(14, 22, 14, 18, 17, 16),
            new CubicCurveTo(15, 14, 15, 11, 18, 8),
            new ClosePath()
        );
        pin.setFill(Color.web("#00e0ff").interpolate(Color.web("#ff2864"), 0.4));
        pin.setStroke(Color.TRANSPARENT);
        pin.setOpacity(0.9);

        // Ball
        Circle ball = new Circle(10, 22, 2.5, Color.web("#ff2864"));
        ball.setOpacity(0.85);

        Group g = new Group(hex, pin, ball);
        double scale = size / 36.0;
        g.setScaleX(scale); g.setScaleY(scale);
        // Wrap in a region so layout knows the actual size
        StackPane wrap = new StackPane(g);
        wrap.setMinSize(size, size);
        wrap.setPrefSize(size, size);
        wrap.setMaxSize(size, size);
        return new Group(wrap);
    }
}

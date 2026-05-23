package com.cyberbowl.view;

import com.cyberbowl.model.Lane;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.paint.CycleMethod;

/** Top-down stylized bowling lane — gutters, pin triangle, ball. */
public class LaneArt extends Canvas {
    private final Lane lane;

    public LaneArt(Lane lane, double width, double height) {
        super(width, height);
        this.lane = lane;
        draw();
        // Redraw when status / frame changes
        lane.statusProperty().addListener((o, a, b) -> draw());
        lane.frameProperty().addListener((o, a, b) -> draw());
    }

    private void draw() {
        GraphicsContext g = getGraphicsContext2D();
        double W = getWidth(), H = getHeight();
        g.clearRect(0, 0, W, H);

        boolean isActive = lane.getStatus() == Lane.Status.ACTIVE;
        Color accent = colorFor(lane.getStatus());

        // gutters
        g.setFill(Color.web("#131a36"));
        g.fillRect(0, H * 0.04, W, H * 0.10);
        g.fillRect(0, H * 0.86, W, H * 0.10);

        // lane surface gradient
        LinearGradient lg = new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
            new Stop(0.0, Color.web("#04050d")),
            new Stop(0.5, isActive ? Color.web("#0d2018") : Color.web("#080b1a")),
            new Stop(1.0, Color.web("#04050d")));
        g.setFill(lg);
        g.fillRect(0, H * 0.14, W, H * 0.72);

        // arrows
        g.setFill(accent.deriveColor(0, 1, 1, 0.25));
        double[] xs = { W * 0.20, W * 0.40, W * 0.60 };
        for (double x : xs) {
            g.fillPolygon(new double[]{x, x - 3, x + 3}, new double[]{H * 0.45, H * 0.55, H * 0.55}, 3);
        }

        // pin triangle (right side)
        double pinX = W * 0.85;
        Color pinColor = isActive ? accent : Color.web("#36405c");
        double opacity = isActive ? 0.9 : 0.45;
        g.setFill(pinColor.deriveColor(0, 1, 1, opacity));
        int[] rowCounts = {1, 2, 3, 4};
        for (int r = 0; r < rowCounts.length; r++) {
            double rowX = pinX + r * 4;
            for (int i = 0; i < rowCounts[r]; i++) {
                double y = H * 0.5 + (i - (rowCounts[r] - 1) / 2.0) * 6;
                g.fillOval(rowX - 1.6, y - 1.6, 3.2, 3.2);
            }
        }

        // ball position based on frame
        if (isActive) {
            double pct = Math.min(0.95, 0.1 + (lane.getFrame() / 10.0) * 0.75);
            double bx = W * pct;
            g.setFill(accent);
            g.fillOval(bx - 3.5, H * 0.5 - 3.5, 7, 7);
        }
    }

    private Color colorFor(Lane.Status s) {
        return switch (s) {
            case ACTIVE -> Color.web("#00ff9d");
            case FREE -> Color.web("#00e0ff");
            case PAUSED -> Color.web("#ffd83d");
            case MAINTENANCE -> Color.web("#ff2864");
        };
    }
}

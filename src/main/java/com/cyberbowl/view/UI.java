package com.cyberbowl.view;

import com.cyberbowl.model.Lane;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

/** Tiny reusable UI bits — status pill, card frame, KPI block, vsep, etc. */
public class UI {

    // ── Glow helpers ─────────────────────────────────────────────────────
    // Fonte única para todos os efeitos de brilho do app.
    // Altere aqui para mudar a intensidade globalmente.

    /** Glow padrão — para scores, highlights principais. */
    public static String glow(String cssColorVar) {
        return "dropshadow(gaussian, " + cssColorVar + ", 6, 0.20, 0, 0)";
    }

    /** Glow sutil — para bordas ativas, marcadores secundários. */
    public static String glowSm(String cssColorVar) {
        return "dropshadow(gaussian, " + cssColorVar + ", 4, 0.15, 0, 0)";
    }

    /** DropShadow programático (Java API) com mesma intensidade do glow padrão. */
    public static DropShadow dropShadow(Color color) {
        return new DropShadow(6, color.deriveColor(0, 1, 1, 0.55));
    }

    public static Circle dot(String cls) {
        Circle c = new Circle(4);
        c.getStyleClass().addAll("dot", cls);
        return c;
    }

    public static Label trackerLabel(String text) {
        Label l = new Label(text.toUpperCase());
        l.getStyleClass().add("tracker");
        return l;
    }

    public static Label kpiValue(String text, String accent) {
        Label l = new Label(text);
        l.getStyleClass().addAll("display", "kpi-value", "kpi-value-" + accent);
        return l;
    }

    public static Region vsep() {
        Region r = new Region();
        r.setMinWidth(1); r.setPrefWidth(1); r.setMaxWidth(1);
        r.setMinHeight(18); r.setMaxHeight(18);
        r.setStyle("-fx-background-color: rgba(120, 200, 255, 0.25);");
        return r;
    }

    public static Region hSpacer() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }

    public static Region vSpacer() {
        Region r = new Region();
        VBox.setVgrow(r, Priority.ALWAYS);
        return r;
    }

    public static HBox statusPill(Lane.Status status) {
        String[] info = statusInfo(status);
        Circle d = dot("dot-" + info[1]);
        Label l = new Label(info[0].toUpperCase());
        l.getStyleClass().add("mono");
        l.setStyle("-fx-font-size: 10px; -fx-font-weight: bold;");
        HBox box = new HBox(6, d, l);
        box.getStyleClass().addAll("badge", "badge-" + info[2]);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    public static String[] statusInfo(Lane.Status status) {
        return switch (status) {
            case ACTIVE -> new String[]{"Em jogo", "green", "green"};
            case FREE -> new String[]{"Livre", "blue", "blue"};
            case PAUSED -> new String[]{"Pausada", "yellow", "yellow"};
            case MAINTENANCE -> new String[]{"Manutenção", "red", "red"};
        };
    }

    public static VBox card(String title, Node... children) {
        VBox card = new VBox();
        card.getStyleClass().add("card");

        if (title != null) {
            HBox hd = new HBox(8);
            hd.getStyleClass().add("card-hd");
            hd.setAlignment(Pos.CENTER_LEFT);
            Circle accent = new Circle(3);
            accent.setFill(Color.web("#00e0ff"));
            accent.setEffect(dropShadow(Color.web("#00c8e8")));
            Label t = new Label(title.toUpperCase());
            t.getStyleClass().add("card-hd-title");
            hd.getChildren().addAll(accent, t);
            card.getChildren().add(hd);
        }

        VBox body = new VBox(12);
        body.setPadding(new Insets(16));
        body.getChildren().addAll(children);
        VBox.setVgrow(body, Priority.ALWAYS);
        card.getChildren().add(body);
        return card;
    }

    /** KPI tile: label + big neon number + optional subtitle */
    public static VBox kpi(String label, String value, String unit, String sub, String accent) {
        Label lbl = trackerLabel(label);

        HBox vBox = new HBox(2);
        vBox.setAlignment(Pos.BASELINE_LEFT);
        Label v = kpiValue(value, accent);
        vBox.getChildren().add(v);
        if (unit != null) {
            Label u = new Label(unit);
            u.setStyle("-fx-font-size: 16px; -fx-text-fill: " +
                "derive(-fg-1, 0%); -fx-opacity: 0.6; -fx-padding: 0 0 6 4;");
            vBox.getChildren().add(u);
        }

        VBox box = new VBox(4, lbl, vBox);
        box.setPadding(new Insets(16, 18, 16, 18));
        box.getStyleClass().add("card");

        if (sub != null) {
            Label s = new Label(sub);
            s.getStyleClass().addAll("mono", "dim");
            s.setStyle("-fx-font-size: 11px; -fx-padding: 6 0 0 0;");
            box.getChildren().add(s);
        }
        return box;
    }

    /** Sparkline-ish vertical bars row */
    public static HBox sparkBars(int[] data, String colorHex, double height) {
        int max = 1;
        for (int v : data) if (v > max) max = v;
        HBox row = new HBox(3);
        row.setMinHeight(height);
        row.setPrefHeight(height);
        row.setAlignment(Pos.BOTTOM_LEFT);
        for (int i = 0; i < data.length; i++) {
            Rectangle bar = new Rectangle();
            bar.setWidth(8);
            bar.setHeight((data[i] / (double) max) * height);
            bar.setFill(Color.web(colorHex).deriveColor(0, 1, 1, 0.4 + (i / (double) data.length) * 0.6));
            row.getChildren().add(bar);
            HBox.setHgrow(bar.getParent() == null ? bar : (javafx.scene.Node) bar, Priority.NEVER);
        }
        return row;
    }
}

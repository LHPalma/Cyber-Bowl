package com.cyberbowl.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

/** Splash + login. Two-column. */
public class LoginView extends HBox {

    public LoginView(Runnable onLogin) {
        setMinHeight(0);
        setPrefHeight(900);

        // ── LEFT: brand panel ─────────────────────────────────────
        StackPane brand = new StackPane();
        brand.setStyle("-fx-background-color: linear-gradient(to bottom right, -bg-1, -bg-0);" +
                       "-fx-border-color: -line; -fx-border-width: 0 1 0 0;");
        HBox.setHgrow(brand, Priority.ALWAYS);
        brand.setPrefWidth(800);

        // Huge faded "CB" backdrop
        Text bgCB = new Text("CB");
        bgCB.setFont(Font.font("Chakra Petch", FontWeight.EXTRA_BOLD, 280));
        bgCB.setFill(Color.TRANSPARENT);
        bgCB.setStroke(Color.web("#1c2748"));
        bgCB.setStrokeWidth(1);
        bgCB.setOpacity(0.55);

        VBox brandContent = new VBox(0);
        brandContent.setPadding(new Insets(48));
        brandContent.setAlignment(Pos.CENTER_LEFT);

        Wordmark wm = new Wordmark(34);
        Label sub = new Label("OPS // INTERNAL CONSOLE · V2.7");
        sub.getStyleClass().addAll("mono", "dim");
        sub.setStyle("-fx-padding: 12 0 0 0; -fx-font-size: 11px;");

        Label tag = new Label("▎ SISTEMA OPERACIONAL DO BOLICHE");
        tag.getStyleClass().add("display");
        tag.setStyle("-fx-font-size: 13px; -fx-text-fill: -primary;" +
                     "-fx-effect: " + UI.glow("-primary") + ";" +
                     "-fx-padding: 80 0 14 0;");

        Text h1 = new Text("Controle suas\n");
        h1.setFont(Font.font("Chakra Petch", FontWeight.BOLD, 56));
        h1.setFill(Color.web("#e8f2ff"));

        Text h1b = new Text("8 pistas");
        h1b.setFont(Font.font("Chakra Petch", FontWeight.BOLD, 56));
        h1b.setFill(Color.web("#00c8e8"));
        h1b.setEffect(UI.dropShadow(Color.web("#00c8e8")));

        Text h1c = new Text(" em tempo\nreal.");
        h1c.setFont(Font.font("Chakra Petch", FontWeight.BOLD, 56));
        h1c.setFill(Color.web("#e8f2ff"));

        TextFlow flow = new TextFlow(h1, h1b, h1c);

        Label paragraph = new Label(
            "Pistas, fila, reservas e caixa em um só painel.\n" +
            "Pensado pro balcão. Otimizado pro Friday Night.");
        paragraph.getStyleClass().add("muted");
        paragraph.setStyle("-fx-font-size: 15px; -fx-padding: 22 0 0 0; -fx-wrap-text: true;");
        paragraph.setMaxWidth(460);

        HBox foot = new HBox();
        foot.setAlignment(Pos.CENTER);
        Label copy = new Label("© 2026 CYBER BOWL · LANE OS");
        copy.getStyleClass().add("mono");
        copy.setStyle("-fx-font-size: 10px; -fx-text-fill: -fg-2;");
        Region spacer = UI.hSpacer();
        HBox status = new HBox(6, UI.dot("dot-green"));
        Label statusL = new Label("SISTEMA ONLINE");
        statusL.getStyleClass().add("mono");
        statusL.setStyle("-fx-font-size: 10px; -fx-text-fill: -fg-2;");
        status.getChildren().add(statusL);
        status.setAlignment(Pos.CENTER_LEFT);
        foot.getChildren().addAll(copy, spacer, status);
        VBox.setVgrow(foot, Priority.NEVER);

        Region growUp = new Region(); VBox.setVgrow(growUp, Priority.ALWAYS);

        brandContent.getChildren().addAll(wm, sub, tag, flow, paragraph, growUp, foot);

        brand.getChildren().addAll(bgCB, brandContent);

        // ── RIGHT: form ───────────────────────────────────────────
        StackPane right = new StackPane();
        right.setPrefWidth(640);
        right.setStyle("-fx-background-color: -bg-0;");

        VBox form = new VBox(16);
        form.setMaxWidth(380);
        form.setAlignment(Pos.TOP_LEFT);

        // tabs
        HBox tabs = new HBox(0);
        Label tab1 = new Label("ACESSAR");
        tab1.setStyle("-fx-font-family: 'Chakra Petch'; -fx-font-size: 11px; -fx-font-weight: bold;" +
                      "-fx-text-fill: -primary; -fx-padding: 10 0 10 0; -fx-min-width: 190;" +
                      "-fx-alignment: center; -fx-border-color: -primary;" +
                      "-fx-border-width: 0 0 2 0;" +
                      "-fx-effect: " + UI.glow("-primary") + ";");
        Label tab2 = new Label("CADASTRAR");
        tab2.setStyle("-fx-font-family: 'Chakra Petch'; -fx-font-size: 11px; -fx-font-weight: bold;" +
                      "-fx-text-fill: -fg-2; -fx-padding: 10 0 10 0; -fx-min-width: 190;" +
                      "-fx-alignment: center; -fx-border-color: -line; -fx-border-width: 0 0 2 0;");
        tabs.getChildren().addAll(tab1, tab2);
        tabs.setPadding(new Insets(0, 0, 12, 0));

        TextField user = new TextField("amoretti");
        user.setPromptText("usuário do funcionário");
        Label userL = field("Usuário");

        PasswordField pass = new PasswordField();
        pass.setPromptText("••••••••");
        Label passL = field("Senha");

        Button submit = new Button("▸ ENTRAR NO CONSOLE");
        submit.getStyleClass().addAll("btn", "btn-primary", "btn-lg");
        submit.setMaxWidth(Double.MAX_VALUE);
        submit.setOnAction(e -> onLogin.run());

        HBox below = new HBox();
        CheckBox keep = new CheckBox("Manter conectado");
        keep.setSelected(true);
        keep.setStyle("-fx-text-fill: -fg-1; -fx-font-size: 12px;");
        Label forgot = new Label("Esqueci a senha");
        forgot.setStyle("-fx-text-fill: -primary; -fx-font-size: 12px; -fx-cursor: hand;");
        below.getChildren().addAll(keep, UI.hSpacer(), forgot);
        below.setAlignment(Pos.CENTER_LEFT);

        Label demo = new Label("DEMO › qualquer senha funciona. Esse é um protótipo.");
        demo.setStyle("-fx-text-fill: -fg-2; -fx-font-family: 'JetBrains Mono';" +
                      "-fx-font-size: 11px; -fx-padding: 12 14 12 14;" +
                      "-fx-border-color: -line-strong; -fx-border-width: 1;" +
                      "-fx-border-style: dashed; -fx-background-radius: 4;");
        demo.setMaxWidth(Double.MAX_VALUE);
        VBox.setMargin(demo, new Insets(24, 0, 0, 0));

        form.getChildren().addAll(tabs,
            new VBox(6, userL, user),
            new VBox(6, passL, pass),
            submit, below, demo);

        right.getChildren().add(form);

        getChildren().addAll(brand, right);
        HBox.setHgrow(right, Priority.ALWAYS);
    }

    private Label field(String text) {
        Label l = new Label(text.toUpperCase());
        l.getStyleClass().add("field-label");
        l.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: -fg-1;");
        return l;
    }
}

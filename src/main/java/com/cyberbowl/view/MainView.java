package com.cyberbowl.view;

import com.cyberbowl.App;
import com.cyberbowl.model.DataStore;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/** Shell — sidebar nav + topbar + content area. */
public class MainView extends BorderPane {

    private final VBox sidebar = new VBox();
    private final StackPane contentArea = new StackPane();
    private final Label crumbLabel = new Label();
    private final Label titleLabel = new Label();
    private final Map<String, NavEntry> nav = new LinkedHashMap<>();
    private String currentPage = "dashboard";

    private final DataStore data = DataStore.get();

    public MainView() {
        buildSidebar();
        buildTopbar();
        contentArea.getStyleClass().add("content");
        setLeft(sidebar);
        setCenter(contentArea);
        navigate("dashboard");
    }

    private record NavEntry(String label, String icon, Supplier<javafx.scene.Node> viewBuilder, Supplier<String> badge) {}

    private void buildSidebar() {
        sidebar.getStyleClass().add("sidebar");

        VBox logoBox = new VBox(new Wordmark(28));
        logoBox.getStyleClass().add("sidebar-logo");
        sidebar.getChildren().add(logoBox);

        Label opLabel = new Label("OPERAÇÃO");
        opLabel.getStyleClass().add("sidebar-section-label");
        sidebar.getChildren().add(opLabel);

        nav.put("dashboard", new NavEntry("Dashboard", "▣", DashboardView::new, () -> null));
        nav.put("queue", new NavEntry("Fila", "⧗", QueueView::new,
                () -> String.valueOf(data.queue.size())));
        nav.put("reservations", new NavEntry("Reservas", "◫", ReservationsView::new,
                () -> String.valueOf(data.reservations.size())));
        nav.put("checkout", new NavEntry("Caixa", "$", CheckoutView::new,
                () -> String.valueOf(data.lanes.stream().filter(l -> l.getStatus() == com.cyberbowl.model.Lane.Status.ACTIVE).count())));

        for (Map.Entry<String, NavEntry> e : nav.entrySet()) {
            HBox item = navItem(e.getKey(), e.getValue());
            sidebar.getChildren().add(item);
        }

        Label sysLabel = new Label("SISTEMA");
        sysLabel.getStyleClass().add("sidebar-section-label");
        sidebar.getChildren().add(sysLabel);

        HBox settings = simpleNav("⚙", "Configurações");
        HBox maint = simpleNav("♨", "Manutenção");
        sidebar.getChildren().addAll(settings, maint);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        sidebar.getChildren().add(spacer);

        // user foot
        HBox foot = userFoot();
        sidebar.getChildren().add(foot);
    }

    private HBox navItem(String key, NavEntry entry) {
        Label icon = new Label(entry.icon);
        icon.setStyle("-fx-font-family: 'JetBrains Mono'; -fx-font-size: 13px;" +
                      "-fx-min-width: 16; -fx-text-fill: -fg-2;");
        Label text = new Label(entry.label);
        Region grow = new Region();
        HBox.setHgrow(grow, Priority.ALWAYS);

        Label badge = new Label(entry.badge().get() != null ? entry.badge().get() : "");
        badge.setStyle("-fx-background-color: -bg-3; -fx-padding: 1 6 1 6;" +
                       "-fx-font-family: 'JetBrains Mono'; -fx-font-size: 10px;" +
                       "-fx-font-weight: bold; -fx-text-fill: -fg-0; -fx-background-radius: 3;");
        if (entry.badge().get() == null) badge.setVisible(false);

        HBox row = new HBox(12, icon, text, grow, badge);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("sidebar-item");
        row.setOnMouseClicked(e -> navigate(key));
        return row;
    }

    private HBox simpleNav(String iconCh, String text) {
        Label icon = new Label(iconCh);
        icon.setStyle("-fx-font-family: 'JetBrains Mono'; -fx-font-size: 13px;" +
                      "-fx-min-width: 16; -fx-text-fill: -fg-2;");
        HBox row = new HBox(12, icon, new Label(text));
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("sidebar-item");
        return row;
    }

    private HBox userFoot() {
        Circle avatar = new Circle(16);
        avatar.setFill(Color.web("#00e0ff").interpolate(Color.web("#ff2864"), 0.5));
        avatar.setEffect(UI.dropShadow(Color.web("#00c8e8")));

        Label initials = new Label("AM");
        initials.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12px;");
        StackPane av = new StackPane(avatar, initials);
        av.setMinSize(32, 32); av.setMaxSize(32, 32);

        Label name = new Label(data.employeeName);
        name.setStyle("-fx-text-fill: -fg-0; -fx-font-size: 12px; -fx-font-weight: bold;");
        Label role = new Label(data.employeeRole);
        role.getStyleClass().addAll("mono", "dim");
        role.setStyle("-fx-font-size: 10px;");
        VBox info = new VBox(2, name, role);
        HBox.setHgrow(info, Priority.ALWAYS);

        Button logout = new Button("⏻");
        logout.getStyleClass().addAll("btn", "btn-ghost", "btn-sm");
        logout.setOnAction(e -> App.get().showLogin());

        HBox row = new HBox(10, av, info, logout);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(14, 20, 14, 20));
        row.setStyle("-fx-border-color: -line; -fx-border-width: 1 0 0 0;");
        return row;
    }

    private void buildTopbar() {
        HBox top = new HBox(14);
        top.setAlignment(Pos.CENTER_LEFT);
        top.getStyleClass().add("topbar");

        titleLabel.getStyleClass().add("topbar-title");
        crumbLabel.getStyleClass().add("crumb");
        HBox titleBox = new HBox(14, titleLabel, crumbLabel);
        titleBox.setAlignment(Pos.BASELINE_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // ONLINE indicator
        Circle dot = new Circle(4, Color.web("#00e88d"));
        dot.setEffect(UI.dropShadow(Color.web("#00e88d")));
        Label online = new Label("ONLINE");
        online.setStyle("-fx-text-fill: -green; -fx-font-family: 'JetBrains Mono';" +
                        "-fx-font-size: 11px; -fx-font-weight: bold;");
        HBox onlineBox = new HBox(6, dot, online);
        onlineBox.setAlignment(Pos.CENTER_LEFT);

        Label venueId = new Label("CB-0014 · MÓDULO LANE OS");
        venueId.setStyle("-fx-text-fill: -fg-2; -fx-font-family: 'JetBrains Mono'; -fx-font-size: 11px;");

        // Live clock
        Label clock = new Label();
        clock.setStyle("-fx-text-fill: -fg-0; -fx-font-family: 'JetBrains Mono';" +
                       "-fx-font-size: 13px; -fx-font-weight: bold;");
        Timeline tl = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            clock.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        }));
        tl.setCycleCount(Timeline.INDEFINITE); tl.play();
        clock.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));

        top.getChildren().addAll(titleBox, spacer,
                onlineBox, UI.vsep(), venueId, UI.vsep(), clock);

        setTop(top);
    }

    public void navigate(String key) {
        currentPage = key;
        NavEntry e = nav.get(key);
        if (e == null) return;

        titleLabel.setText(e.label);
        crumbLabel.setText(switch (key) {
            case "dashboard" -> "/ visão geral";
            case "queue" -> "/ " + data.queue.size() + " grupos";
            case "reservations" -> "/ agenda";
            case "checkout" -> "/ comandas abertas";
            default -> "";
        });

        // Update active class on sidebar items
        int idx = 0;
        for (Map.Entry<String, NavEntry> ent : nav.entrySet()) {
            javafx.scene.Node item = sidebar.getChildren().get(2 + idx); // skip logo + section label
            item.getStyleClass().remove("active");
            if (ent.getKey().equals(key)) item.getStyleClass().add("active");
            idx++;
        }

        contentArea.getChildren().setAll(e.viewBuilder().get());
    }
}

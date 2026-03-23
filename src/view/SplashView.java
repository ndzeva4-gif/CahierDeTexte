package view;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

/**
 * EduTrack Pro — Splash Screen animé
 * S'affiche 4 secondes puis ouvre automatiquement LoginView
 */
public class SplashView {

    private final Stage primaryStage;

    public SplashView(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    public void show() {
        Stage splashStage = new Stage();
        splashStage.initStyle(StageStyle.UNDECORATED);

        // ── Fond principal ──
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: #060810;");
        root.setPrefSize(800, 500);

        // ── Cercle décoratif ambiant ──
        Circle ambientCircle = new Circle(300);
        ambientCircle.setFill(Color.TRANSPARENT);
        ambientCircle.setStroke(Color.TRANSPARENT);
        ambientCircle.setEffect(new DropShadow(200, Color.web("#f59e0b", 0.08)));

        // ── Grille de fond ──
        Canvas gridCanvas = createGrid(800, 500);

        // ── Contenu central ──
        VBox content = new VBox(20);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(0, 60, 0, 60));

        // Icône logo
        StackPane logoWrap = new StackPane();
        Rectangle logoBox = new Rectangle(100, 100);
        logoBox.setArcWidth(28); logoBox.setArcHeight(28);
        logoBox.setFill(new LinearGradient(0,0,1,1,true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#1a1208")),
            new Stop(1, Color.web("#0a0c14"))));
        logoBox.setStroke(Color.web("#f59e0b", 0.2));
        logoBox.setStrokeWidth(1);
        logoBox.setEffect(new DropShadow(40, Color.web("#f59e0b", 0.2)));
        Label logoIcon = new Label("📖");
        logoIcon.setStyle("-fx-font-size: 42px;");
        logoWrap.getChildren().addAll(logoBox, logoIcon);
        logoWrap.setOpacity(0);

        // Titre
        HBox titleRow = new HBox(0);
        titleRow.setAlignment(Pos.CENTER);
        Label edu = new Label("Edu");
        edu.setStyle("-fx-font-size: 62px; -fx-font-weight: bold; -fx-text-fill: #e8d9b8;");
        edu.setFont(Font.font("Segoe UI", FontWeight.BOLD, 62));
        Label track = new Label("Track");
        track.setStyle("-fx-font-size: 62px; -fx-font-weight: bold;");
        track.setFont(Font.font("Segoe UI", FontWeight.BOLD, 62));
        track.setTextFill(Color.web("#f59e0b"));
        track.setEffect(new DropShadow(20, Color.web("#f59e0b", 0.5)));
        Label pro = new Label("  PRO");
        pro.setStyle(
            "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #f59e0b;" +
            "-fx-border-color: rgba(245,158,11,0.35); -fx-border-radius: 20;" +
            "-fx-border-width: 1; -fx-padding: 3 12;" +
            "-fx-background-color: rgba(245,158,11,0.08); -fx-background-radius: 20;"
        );
        titleRow.getChildren().addAll(edu, track, new Label("  "), pro);
        titleRow.setOpacity(0);

        // Sous-titre
        Label tagline = new Label("Gestion intelligente du cahier de texte scolaire");
        tagline.setStyle("-fx-font-size: 14px; -fx-text-fill: #4a3f2e; -fx-font-weight: 300;");
        tagline.setOpacity(0);

        // Séparateur
        Rectangle sep = new Rectangle(80, 1);
        sep.setFill(new LinearGradient(0,0,1,0,true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.TRANSPARENT),
            new Stop(0.5, Color.web("#f59e0b", 0.4)),
            new Stop(1, Color.TRANSPARENT)));
        sep.setOpacity(0);

        // Auteurs
        VBox authorsBox = new VBox(10);
        authorsBox.setAlignment(Pos.CENTER);
        authorsBox.setOpacity(0);

        Label byLabel = new Label("D É V E L O P P É   P A R");
        byLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #3a2f1e; -fx-letter-spacing: 3px;");

        HBox authors = new HBox(24);
        authors.setAlignment(Pos.CENTER);
        HBox chip1 = createAuthorChip("EN", "Eva Ndz");
        Label amp = new Label("&");
        amp.setStyle("-fx-font-size: 18px; -fx-text-fill: #3a2f1e;");
        HBox chip2 = createAuthorChip("KR", "Khadija Rassoul");
        authors.getChildren().addAll(chip1, amp, chip2);
        authorsBox.getChildren().addAll(byLabel, authors);

        // Barre de chargement
        VBox loaderBox = new VBox(8);
        loaderBox.setAlignment(Pos.CENTER);
        loaderBox.setOpacity(0);
        ProgressBar progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(220);
        progressBar.setPrefHeight(3);
        progressBar.setStyle(
            "-fx-accent: #f59e0b;" +
            "-fx-background-color: rgba(245,158,11,0.1);" +
            "-fx-background-radius: 3; -fx-border-radius: 3;"
        );
        Label loadingText = new Label("C H A R G E M E N T . . .");
        loadingText.setStyle("-fx-font-size: 10px; -fx-text-fill: #3a2f1e; -fx-letter-spacing: 2px;");
        loaderBox.getChildren().addAll(progressBar, loadingText);

        content.getChildren().addAll(
            logoWrap, titleRow, tagline, sep, authorsBox, loaderBox
        );

        root.getChildren().addAll(ambientCircle, gridCanvas, content);

        Scene scene = new Scene(root, 800, 500);
        splashStage.setScene(scene);
        splashStage.centerOnScreen();
        splashStage.show();

        // ── ANIMATIONS ──
        // 1. Logo
        FadeTransition logoFade = new FadeTransition(Duration.millis(600), logoWrap);
        logoFade.setFromValue(0); logoFade.setToValue(1);
        ScaleTransition logoScale = new ScaleTransition(Duration.millis(700), logoWrap);
        logoScale.setFromX(0.4); logoScale.setToX(1);
        logoScale.setFromY(0.4); logoScale.setToY(1);
        logoScale.setInterpolator(Interpolator.EASE_OUT);
        ParallelTransition logoAnim = new ParallelTransition(logoFade, logoScale);

        // 2. Titre
        FadeTransition titleFade = new FadeTransition(Duration.millis(700), titleRow);
        titleFade.setFromValue(0); titleFade.setToValue(1);
        TranslateTransition titleSlide = new TranslateTransition(Duration.millis(700), titleRow);
        titleSlide.setFromY(30); titleSlide.setToY(0);
        titleSlide.setInterpolator(Interpolator.EASE_OUT);
        ParallelTransition titleAnim = new ParallelTransition(titleFade, titleSlide);

        // 3. Tagline
        FadeTransition taglineFade = new FadeTransition(Duration.millis(600), tagline);
        taglineFade.setFromValue(0); taglineFade.setToValue(1);

        // 4. Separator
        FadeTransition sepFade = new FadeTransition(Duration.millis(500), sep);
        sepFade.setFromValue(0); sepFade.setToValue(1);

        // 5. Auteurs
        FadeTransition authorsFade = new FadeTransition(Duration.millis(700), authorsBox);
        authorsFade.setFromValue(0); authorsFade.setToValue(1);
        TranslateTransition authorsSlide = new TranslateTransition(Duration.millis(700), authorsBox);
        authorsSlide.setFromY(20); authorsSlide.setToY(0);
        ParallelTransition authorsAnim = new ParallelTransition(authorsFade, authorsSlide);

        // 6. Loader
        FadeTransition loaderFade = new FadeTransition(Duration.millis(500), loaderBox);
        loaderFade.setFromValue(0); loaderFade.setToValue(1);

        // 7. Progress bar
        Timeline progressAnim = new Timeline(
            new KeyFrame(Duration.ZERO, new KeyValue(progressBar.progressProperty(), 0)),
            new KeyFrame(Duration.millis(1800), new KeyValue(progressBar.progressProperty(), 1, Interpolator.EASE_BOTH))
        );

        // Séquence complète
        SequentialTransition sequence = new SequentialTransition(
            new PauseTransition(Duration.millis(100)),
            logoAnim,
            new PauseTransition(Duration.millis(150)),
            titleAnim,
            new PauseTransition(Duration.millis(100)),
            taglineFade,
            sepFade,
            new PauseTransition(Duration.millis(100)),
            authorsAnim,
            new PauseTransition(Duration.millis(200)),
            loaderFade
        );

        sequence.setOnFinished(e -> progressAnim.play());

        progressAnim.setOnFinished(e -> {
            // Fondu sortant
            FadeTransition exitFade = new FadeTransition(Duration.millis(700), root);
            exitFade.setFromValue(1); exitFade.setToValue(0);
            exitFade.setOnFinished(ev -> {
                splashStage.close();
                // Ouvrir le Login
                try {
                    new LoginView().show(primaryStage);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });
            exitFade.play();
        });

        sequence.play();
    }

    private HBox createAuthorChip(String initials, String name) {
        HBox chip = new HBox(10);
        chip.setAlignment(Pos.CENTER_LEFT);
        chip.setPadding(new Insets(8, 16, 8, 10));
        chip.setStyle(
            "-fx-background-color: rgba(245,158,11,0.06);" +
            "-fx-border-color: rgba(245,158,11,0.15);" +
            "-fx-border-radius: 50; -fx-background-radius: 50;"
        );

        Label av = new Label(initials);
        av.setMinSize(32, 32); av.setMaxSize(32, 32);
        av.setAlignment(Pos.CENTER);
        av.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, #f59e0b, #d97706);" +
            "-fx-background-radius: 50; -fx-text-fill: #1a0a00;" +
            "-fx-font-weight: bold; -fx-font-size: 12px;"
        );

        Label nm = new Label(name);
        nm.setStyle("-fx-font-size: 13px; -fx-font-weight: 600; -fx-text-fill: #c9a96e;");

        chip.getChildren().addAll(av, nm);
        return chip;
    }

    private Canvas createGrid(double w, double h) {
        Canvas canvas = new Canvas(w, h);
        javafx.scene.canvas.GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setStroke(Color.web("#f59e0b", 0.04));
        gc.setLineWidth(1);
        double step = 60;
        for (double x = 0; x < w; x += step) {
            gc.strokeLine(x, 0, x, h);
        }
        for (double y = 0; y < h; y += step) {
            gc.strokeLine(0, y, w, y);
        }
        return canvas;
    }

    // Canvas interne (pas besoin d'import supplémentaire)
    private static class Canvas extends javafx.scene.canvas.Canvas {
        Canvas(double w, double h) { super(w, h); }
    }
}
package view;

import controller.AuthController;
import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.Utilisateur;

public class LoginView {

    private Stage stage;
    private TextField emailField;
    private PasswordField passwordField;
    private Label errorLabel;
    private Button loginBtn;

    public void show(Stage primaryStage) {
        this.stage = primaryStage;

        // ── Fond principal ──
        HBox root = new HBox(0);
        root.setStyle("-fx-background-color: #0a0c14;");

        // ── PANNEAU GAUCHE — illustration/branding ──
        VBox leftPanel = new VBox(20);
        leftPanel.setAlignment(Pos.CENTER);
        leftPanel.setPadding(new Insets(60, 50, 60, 60));
        leftPanel.setStyle("-fx-background-color: linear-gradient(to bottom right, #1c2236, #0a0c14);");
        HBox.setHgrow(leftPanel, Priority.ALWAYS);

        // Déco cercles ambiants
        Region glow1 = new Region(); glow1.setPrefSize(350, 350);
        glow1.setStyle("-fx-background-color: radial-gradient(center 50% 50%, radius 50%, rgba(245,158,11,0.08), transparent);");
        Region glow2 = new Region(); glow2.setPrefSize(250, 250);
        glow2.setStyle("-fx-background-color: radial-gradient(center 50% 50%, radius 50%, rgba(217,119,6,0.05), transparent);");

        // Logo grand format
        StackPane bigLogo = new StackPane();
        Rectangle bigBox = new Rectangle(90, 90);
        bigBox.setArcWidth(26); bigBox.setArcHeight(26);
        bigBox.setFill(new LinearGradient(0,0,1,1,true,CycleMethod.NO_CYCLE,
            new Stop(0,Color.web("#f59e0b")), new Stop(1,Color.web("#d97706"))));
        bigBox.setEffect(new DropShadow(40, Color.web("#f59e0b", 0.5)));
        Label bigIcon = new Label("📖"); bigIcon.setStyle("-fx-font-size:42px;");
        bigLogo.getChildren().addAll(bigBox, bigIcon);

        HBox titleRow = new HBox(0); titleRow.setAlignment(Pos.CENTER);
        Label t1 = new Label("Edu"); t1.setStyle("-fx-font-size:38px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");
        Label t2 = new Label("Track"); t2.setStyle("-fx-font-size:38px;-fx-font-weight:bold;-fx-text-fill:#f59e0b;");
        Label t3 = new Label(" Pro"); t3.setStyle("-fx-font-size:38px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");
        titleRow.getChildren().addAll(t1,t2,t3);

        Label tagline = new Label("Système de gestion du cahier de texte");
        tagline.setStyle("-fx-font-size:14px;-fx-text-fill:#8892b0;");
        tagline.setWrapText(true); tagline.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        // Séparateur doré
        Region sepLine = new Region(); sepLine.setPrefHeight(2); sepLine.setMaxWidth(120);
        sepLine.setStyle("-fx-background-color: linear-gradient(to right, transparent, #f59e0b, transparent);");

        // Info rôles
        VBox rolesInfo = new VBox(12); rolesInfo.setAlignment(Pos.CENTER_LEFT);
        rolesInfo.setPadding(new Insets(20, 0, 0, 0));
        for (String[] r : new String[][]{
            {"👨‍💼", "Chef de département", "Gestion globale, utilisateurs, stats"},
            {"👨‍🏫", "Enseignant", "Saisie des séances, suivi des cours"},
            {"👤",   "Responsable de classe", "Validation, présences, avancement"}
        }) {
            HBox row = new HBox(14); row.setAlignment(Pos.CENTER_LEFT);
            Label ic = new Label(r[0]); ic.setStyle("-fx-font-size:20px;");
            VBox txt = new VBox(2);
            Label nm = new Label(r[1]); nm.setStyle("-fx-font-size:13px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");
            Label ds = new Label(r[2]); ds.setStyle("-fx-font-size:11px;-fx-text-fill:#3d4a6b;");
            txt.getChildren().addAll(nm,ds);
            row.getChildren().addAll(ic,txt);
            rolesInfo.getChildren().add(row);
        }

        // Badge SupdeCo
        Label school = new Label("🏫  SupdeCo Dakar");
        school.setStyle("-fx-background-color:rgba(245,158,11,0.1);-fx-text-fill:#f59e0b;-fx-background-radius:20;-fx-padding:8 18;-fx-font-size:13px;-fx-font-weight:bold;");

        leftPanel.getChildren().addAll(bigLogo, titleRow, tagline, sepLine, rolesInfo, school);

        // ── PANNEAU DROIT — formulaire ──
        VBox rightPanel = new VBox(0);
        rightPanel.setAlignment(Pos.CENTER);
        rightPanel.setPadding(new Insets(40, 50, 40, 50));
        rightPanel.setMinWidth(420); rightPanel.setMaxWidth(480);
        rightPanel.setStyle("-fx-background-color:#0f1220;-fx-border-color:rgba(255,255,255,0.07) transparent transparent transparent;-fx-border-width:0 0 0 1;");

        // Carte formulaire
        VBox card = new VBox(0);
        card.setStyle(
            "-fx-background-color:#141825;" +
            "-fx-background-radius:22;" +
            "-fx-border-color:rgba(255,255,255,0.07);" +
            "-fx-border-radius:22;" +
            "-fx-border-width:1;"
        );
        card.setEffect(new DropShadow(40, Color.web("#000000", 0.5)));
        card.setOpacity(0);

        // En-tête carte
        VBox cardHeader = new VBox(6);
        cardHeader.setPadding(new Insets(28,28,22,28));
        cardHeader.setStyle(
            "-fx-background-color:linear-gradient(to bottom right,#1c2236,#141825);" +
            "-fx-background-radius:22 22 0 0;" +
            "-fx-border-color:transparent transparent rgba(255,255,255,0.07) transparent;" +
            "-fx-border-width:0 0 1 0;"
        );
        // Icône petite
        StackPane iconWrap = new StackPane();
        Rectangle iconBox = new Rectangle(44,44); iconBox.setArcWidth(13); iconBox.setArcHeight(13);
        iconBox.setFill(new LinearGradient(0,0,1,1,true,CycleMethod.NO_CYCLE,
            new Stop(0,Color.web("#f59e0b")),new Stop(1,Color.web("#d97706"))));
        iconBox.setEffect(new DropShadow(16,Color.web("#f59e0b",0.4)));
        Label iconLbl = new Label("📖"); iconLbl.setStyle("-fx-font-size:20px;");
        iconWrap.getChildren().addAll(iconBox,iconLbl); iconWrap.setMaxWidth(44);

        Label cardTitle = new Label("Connexion");
        cardTitle.setStyle("-fx-font-size:22px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");
        Label cardSub = new Label("Accédez à votre espace de travail");
        cardSub.setStyle("-fx-font-size:12px;-fx-text-fill:#8892b0;");
        cardHeader.getChildren().addAll(iconWrap, cardTitle, cardSub);

        // Corps formulaire
        VBox body = new VBox(16);
        body.setPadding(new Insets(24,28,28,28));

        // Email
        VBox emailGrp = new VBox(6);
        Label emailLbl = new Label("ADRESSE EMAIL");
        emailLbl.setStyle("-fx-font-size:10px;-fx-font-weight:bold;-fx-text-fill:#8892b0;");
        emailField = new TextField();
        emailField.setPromptText("votre@email.fr");
        emailField.getStyleClass().add("form-field");
        emailGrp.getChildren().addAll(emailLbl, emailField);

        // Mot de passe
        VBox pwdGrp = new VBox(6);
        Label pwdLbl = new Label("MOT DE PASSE");
        pwdLbl.setStyle("-fx-font-size:10px;-fx-font-weight:bold;-fx-text-fill:#8892b0;");
        passwordField = new PasswordField();
        passwordField.setPromptText("••••••••");
        passwordField.getStyleClass().add("form-field");
        pwdGrp.getChildren().addAll(pwdLbl, passwordField);
        passwordField.setOnAction(e -> handleLogin());

        // Label erreur — TOUJOURS VISIBLE quand nécessaire
        errorLabel = new Label();
        errorLabel.setStyle(
            "-fx-text-fill:#ef4444;" +
            "-fx-font-size:12px;" +
            "-fx-background-color:rgba(239,68,68,0.1);" +
            "-fx-background-radius:8;" +
            "-fx-padding:8 12;" +
            "-fx-border-color:rgba(239,68,68,0.3);" +
            "-fx-border-radius:8;" +
            "-fx-border-width:1;"
        );
        errorLabel.setMaxWidth(Double.MAX_VALUE);
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        // Bouton
        loginBtn = new Button("Se connecter  →");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.getStyleClass().add("btn-primary");
        loginBtn.setStyle(loginBtn.getStyle() + "-fx-font-size:14px;-fx-padding:13 0;");
        loginBtn.setOnAction(e -> handleLogin());

        Separator sep = new Separator(); sep.setStyle("-fx-opacity:0.3;");

        HBox rolesRow = new HBox(8); rolesRow.setAlignment(Pos.CENTER);
        Label b1 = new Label("Chef Dép."); b1.getStyleClass().add("badge-chef");
        Label b2 = new Label("Enseignant"); b2.getStyleClass().add("badge-enseignant");
        Label b3 = new Label("Responsable"); b3.getStyleClass().add("badge-responsable");
        rolesRow.getChildren().addAll(b1,b2,b3);

        body.getChildren().addAll(emailGrp, pwdGrp, errorLabel, loginBtn, sep, rolesRow);
        card.getChildren().addAll(cardHeader, body);
        rightPanel.getChildren().add(card);

        root.getChildren().addAll(leftPanel, rightPanel);

        Scene scene = new Scene(root, 1100, 700);
        scene.getStylesheets().add(getClass().getResource("/css/edutrack.css").toExternalForm());
        stage.setTitle("EduTrack Pro — Connexion");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();

        // Animation
        FadeTransition fade = new FadeTransition(Duration.millis(500), card);
        fade.setFromValue(0); fade.setToValue(1);
        TranslateTransition slide = new TranslateTransition(Duration.millis(550), card);
        slide.setFromX(30); slide.setToX(0);
        slide.setInterpolator(Interpolator.EASE_OUT);
        new ParallelTransition(fade, slide).play();
    }

    private void handleLogin() {
        String email    = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            showError("⚠  Veuillez remplir tous les champs.");
            return;
        }

        loginBtn.setDisable(true);
        loginBtn.setText("Connexion en cours...");
        // NE PAS cacher l'erreur ici — seulement si on réessaie avec de nouvelles valeurs
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        new Thread(() -> {
            AuthController auth = new AuthController();
            Utilisateur user = auth.login(email, password);

            javafx.application.Platform.runLater(() -> {
                loginBtn.setDisable(false);
                loginBtn.setText("Se connecter  →");

                if (user == null) {
                    showError("⚠  Email ou mot de passe incorrect.");
                    shake(passwordField);
                    passwordField.clear();
                    passwordField.requestFocus();
                    return;
                }

                switch (user.getRole()) {
                    case "ENSEIGNANT":
                        new DashboardEnseignant(user).show(stage); break;
                    case "RESPONSABLE_CLASSE":
                        new DashboardResponsable(user).show(stage); break;
                    case "CHEF_DEPARTEMENT":
                        new DashboardChef(user).show(stage); break;
                    default:
                        showError("⚠  Rôle non reconnu : " + user.getRole());
                }
            });
        }).start();
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
        // Animation flash rouge
        FadeTransition ft = new FadeTransition(Duration.millis(200), errorLabel);
        ft.setFromValue(0); ft.setToValue(1); ft.play();
    }

    private void shake(javafx.scene.Node node) {
        TranslateTransition tt = new TranslateTransition(Duration.millis(60), node);
        tt.setFromX(0); tt.setByX(10); tt.setCycleCount(6);
        tt.setAutoReverse(true);
        tt.setOnFinished(e -> node.setTranslateX(0));
        tt.play();
    }
}
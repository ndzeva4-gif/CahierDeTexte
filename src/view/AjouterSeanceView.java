package view;

import database.SeanceDAO;
import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;
import model.Seance;
import model.Utilisateur;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * EduTrack Pro — Formulaire d'ajout de séance
 * S'ouvre en fenêtre modale par-dessus le dashboard
 */
public class AjouterSeanceView {

    private final Utilisateur user;
    private final Stage parentStage;
    private final DashboardEnseignant dashboard;

    public AjouterSeanceView(Utilisateur user, Stage parentStage, DashboardEnseignant dashboard) {
        this.user = user;
        this.parentStage = parentStage;
        this.dashboard = dashboard;
    }

    public void show() {
        Stage modal = new Stage();
        modal.initOwner(parentStage);
        modal.initModality(Modality.WINDOW_MODAL);
        modal.initStyle(StageStyle.TRANSPARENT);
        modal.setTitle("Nouvelle séance");

        // Fond semi-transparent
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.65);");
        overlay.setOnMouseClicked(e -> {
            if (e.getTarget() == overlay) modal.close();
        });

        // Carte modale
        VBox card = new VBox(0);
        card.setMaxWidth(540);
        card.setStyle(
            "-fx-background-color: #141825;" +
            "-fx-background-radius: 22;" +
            "-fx-border-color: rgba(245,158,11,0.2);" +
            "-fx-border-radius: 22;" +
            "-fx-border-width: 1.5;"
        );
        card.setEffect(new DropShadow(60, Color.web("#000000", 0.7)));
        card.setScaleX(0.95); card.setScaleY(0.95); card.setOpacity(0);

        // En-tête
        HBox header = new HBox(13);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20, 24, 18, 24));
        header.setStyle(
            "-fx-background-color: linear-gradient(to right, #1c2236, #141825);" +
            "-fx-background-radius: 22 22 0 0;" +
            "-fx-border-color: transparent transparent rgba(255,255,255,0.07) transparent;" +
            "-fx-border-width: 0 0 1 0;"
        );
        StackPane iconWrap = new StackPane();
        Rectangle iconRect = new Rectangle(40, 40);
        iconRect.setArcWidth(12); iconRect.setArcHeight(12);
        iconRect.setFill(new LinearGradient(0,0,1,1,true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#f59e0b")), new Stop(1, Color.web("#d97706"))));
        iconRect.setEffect(new DropShadow(12, Color.web("#f59e0b", 0.3)));
        Label iconLbl = new Label("📅"); iconLbl.setStyle("-fx-font-size: 18px;");
        iconWrap.getChildren().addAll(iconRect, iconLbl);
        Label titleLbl = new Label("Nouvelle séance");
        titleLbl.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #f0f2fa;");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Button closeBtn = new Button("✕");
        closeBtn.setStyle("-fx-background-color: rgba(255,255,255,0.06); -fx-background-radius: 8; -fx-border-color: rgba(255,255,255,0.07); -fx-border-radius: 8; -fx-border-width: 1; -fx-text-fill: #8892b0; -fx-cursor: hand; -fx-padding: 5 10;");
        closeBtn.setOnAction(e -> modal.close());
        closeBtn.setOnMouseEntered(e -> closeBtn.setStyle(closeBtn.getStyle() + "-fx-background-color: rgba(255,255,255,0.12);"));
        header.getChildren().addAll(iconWrap, titleLbl, sp, closeBtn);

        // Corps formulaire
        GridPane form = new GridPane();
        form.setPadding(new Insets(22, 24, 24, 24));
        form.setHgap(14); form.setVgap(14);

        // Champs
        TextField matiereField  = styledField("Ex: Mathématiques");
        TextField classeField   = styledField("Ex: Terminale S1");
        DatePicker datePicker   = new DatePicker(LocalDate.now());
        datePicker.setStyle(fieldStyle());
        TextField heureDebField = styledField("08:00");
        TextField heureFinField = styledField("10:00");
        TextField salleField    = styledField("Ex: Salle 12");
        TextArea contenuArea    = new TextArea();
        contenuArea.setPromptText("Notions abordées, objectifs pédagogiques...");
        contenuArea.setPrefRowCount(3);
        contenuArea.setStyle(fieldStyle() + "-fx-wrap-text: true;");

        // Labels
        form.add(formLabel("MATIÈRE"),      0, 0); form.add(matiereField,  1, 0);
        form.add(formLabel("CLASSE"),       2, 0); form.add(classeField,   3, 0);
        form.add(formLabel("DATE"),         0, 1); form.add(datePicker,    1, 1);
        form.add(formLabel("HEURE DÉBUT"),  2, 1); form.add(heureDebField, 3, 1);
        form.add(formLabel("HEURE FIN"),    0, 2); form.add(heureFinField, 1, 2);
        form.add(formLabel("SALLE"),        2, 2); form.add(salleField,    3, 2);

        Label contenuLbl = formLabel("CONTENU DU COURS");
        GridPane.setColumnSpan(contenuLbl, 4);
        GridPane.setColumnSpan(contenuArea, 4);
        form.add(contenuLbl, 0, 3);
        form.add(contenuArea, 0, 4);

        // Contraintes colonnes
        ColumnConstraints c1 = new ColumnConstraints(); c1.setMinWidth(100); c1.setMaxWidth(110);
        ColumnConstraints c2 = new ColumnConstraints(); c2.setHgrow(Priority.ALWAYS);
        ColumnConstraints c3 = new ColumnConstraints(); c3.setMinWidth(100); c3.setMaxWidth(110);
        ColumnConstraints c4 = new ColumnConstraints(); c4.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(c1, c2, c3, c4);

        // Message d'erreur / succès
        Label msgLabel = new Label();
        msgLabel.setStyle("-fx-font-size: 12px; -fx-padding: 0 24;");
        msgLabel.setVisible(false);

        // Pied
        HBox footer = new HBox(10);
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setPadding(new Insets(14, 24, 20, 24));
        footer.setStyle("-fx-border-color: rgba(255,255,255,0.07) transparent transparent transparent; -fx-border-width: 1 0 0 0; -fx-background-color: #1c2236; -fx-background-radius: 0 0 22 22;");

        Button cancelBtn = new Button("Annuler");
        cancelBtn.getStyleClass().add("btn-ghost");
        cancelBtn.setOnAction(e -> modal.close());

        Button saveBtn = new Button("💾  Enregistrer la séance");
        saveBtn.getStyleClass().add("btn-primary");
        saveBtn.setOnAction(e -> {
            String matiere = matiereField.getText().trim();
            String classe  = classeField.getText().trim();
            String salle   = salleField.getText().trim();
            String contenu = contenuArea.getText().trim();

            if (matiere.isEmpty() || classe.isEmpty()) {
                msgLabel.setText("⚠  Matière et classe sont obligatoires.");
                msgLabel.setStyle("-fx-text-fill: #ef4444; -fx-font-size: 12px; -fx-padding: 0 24;");
                msgLabel.setVisible(true);
                return;
            }

            saveBtn.setDisable(true);
            saveBtn.setText("Enregistrement...");

            new Thread(() -> {
                try {
                    Seance seance = new Seance();
                    seance.setMatiere(matiere);
                    seance.setClasse(classe);
                    seance.setSalle(salle);
                    seance.setContenu(contenu);
                    seance.setDate(datePicker.getValue());
                    try { seance.setHeureDebut(LocalTime.parse(heureDebField.getText().trim())); } catch (Exception ignored) {}
                    try { seance.setHeureFin(LocalTime.parse(heureFinField.getText().trim())); } catch (Exception ignored) {}

                    SeanceDAO dao = new SeanceDAO();
                    dao.insert(seance);

                    javafx.application.Platform.runLater(() -> {
                        msgLabel.setText("✅  Séance enregistrée avec succès !");
                        msgLabel.setStyle("-fx-text-fill: #10b981; -fx-font-size: 12px; -fx-padding: 0 24;");
                        msgLabel.setVisible(true);
                        PauseTransition pause = new PauseTransition(Duration.millis(1200));
                        pause.setOnFinished(ev -> modal.close());
                        pause.play();
                    });
                } catch (Exception ex) {
                    ex.printStackTrace();
                    javafx.application.Platform.runLater(() -> {
                        msgLabel.setText("❌  Erreur : " + ex.getMessage());
                        msgLabel.setStyle("-fx-text-fill: #ef4444; -fx-font-size: 12px; -fx-padding: 0 24;");
                        msgLabel.setVisible(true);
                        saveBtn.setDisable(false);
                        saveBtn.setText("💾  Enregistrer la séance");
                    });
                }
            }).start();
        });

        footer.getChildren().addAll(cancelBtn, saveBtn);
        card.getChildren().addAll(header, form, msgLabel, footer);
        overlay.getChildren().add(card);

        Scene scene = new Scene(overlay, 1100, 700);
        scene.setFill(Color.TRANSPARENT);
        scene.getStylesheets().add(getClass().getResource("/css/edutrack.css").toExternalForm());
        modal.setScene(scene);
        modal.show();

        // Animation d'ouverture
        ParallelTransition anim = new ParallelTransition(
            new FadeTransition(Duration.millis(250), card) {{ setFromValue(0); setToValue(1); }},
            new ScaleTransition(Duration.millis(300), card) {{
                setFromX(0.94); setToX(1);
                setFromY(0.94); setToY(1);
                setInterpolator(Interpolator.SPLINE(0.34, 1.3, 0.64, 1));
            }}
        );
        anim.play();
    }

    private TextField styledField(String placeholder) {
        TextField tf = new TextField();
        tf.setPromptText(placeholder);
        tf.setStyle(fieldStyle());
        return tf;
    }

    private String fieldStyle() {
        return "-fx-background-color: #1c2236; -fx-background-radius: 10; " +
               "-fx-border-color: rgba(255,255,255,0.07); -fx-border-radius: 10; -fx-border-width: 1; " +
               "-fx-text-fill: #f0f2fa; -fx-prompt-text-fill: #3d4a6b; -fx-padding: 9 12; -fx-font-size: 13px;";
    }

    private Label formLabel(String text) {
        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #8892b0; -fx-padding: 6 0 0 0;");
        return lbl;
    }
}
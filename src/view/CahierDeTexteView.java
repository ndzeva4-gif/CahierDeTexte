package view;

import database.SeanceDAO;
import javafx.animation.FadeTransition;
import javafx.collections.FXCollections;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.util.Duration;
import model.Seance;
import model.Utilisateur;

/**
 * EduTrack Pro — CahierDeTexteView
 * Vue réutilisable intégrée dans DashboardResponsable
 */
public class CahierDeTexteView {

    private final Utilisateur user;

    public CahierDeTexteView(Utilisateur user) {
        this.user = user;
    }

    /**
     * Construit et retourne la vue complète du cahier de texte
     * Utilisez : contentArea.getChildren().add(new CahierDeTexteView(user).build());
     */
    public VBox build() {
        VBox view = new VBox(16);
        view.setPadding(new Insets(18, 24, 24, 24));

        // Titre + actions
        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("📖  Cahier de Texte");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #f0f2fa;");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        TextField search = new TextField();
        search.setPromptText("🔍  Rechercher une entrée...");
        search.setStyle(
            "-fx-background-color: #141825; -fx-background-radius: 10;" +
            "-fx-border-color: rgba(255,255,255,0.07); -fx-border-radius: 10; -fx-border-width: 1;" +
            "-fx-text-fill: #f0f2fa; -fx-prompt-text-fill: #3d4a6b; -fx-padding: 8 12; -fx-pref-width: 220px;"
        );
        toolbar.getChildren().addAll(title, sp, search);

        // Tableau
        TableView<Seance> table = new TableView<>();
        table.setStyle("-fx-background-color: transparent;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("Aucune séance enregistrée."));

        TableColumn<Seance, String> c1 = new TableColumn<>("MATIÈRE");
        c1.setCellValueFactory(new PropertyValueFactory<>("matiere"));
        TableColumn<Seance, String> c2 = new TableColumn<>("CLASSE");
        c2.setCellValueFactory(new PropertyValueFactory<>("classe"));
        TableColumn<Seance, String> c3 = new TableColumn<>("DATE");
        c3.setCellValueFactory(new PropertyValueFactory<>("date"));
        TableColumn<Seance, String> c4 = new TableColumn<>("DÉBUT");
        c4.setCellValueFactory(new PropertyValueFactory<>("heureDebut"));
        TableColumn<Seance, String> c5 = new TableColumn<>("FIN");
        c5.setCellValueFactory(new PropertyValueFactory<>("heureFin"));
        TableColumn<Seance, String> c6 = new TableColumn<>("SALLE");
        c6.setCellValueFactory(new PropertyValueFactory<>("salle"));
        TableColumn<Seance, String> c7 = new TableColumn<>("CONTENU");
        c7.setCellValueFactory(new PropertyValueFactory<>("contenu"));

        table.getColumns().addAll(c1, c2, c3, c4, c5, c6, c7);

        // Filtre temps réel
        search.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null || newVal.isEmpty()) return;
            table.setItems(table.getItems().filtered(s ->
                s.getMatiere().toLowerCase().contains(newVal.toLowerCase()) ||
                s.getClasse().toLowerCase().contains(newVal.toLowerCase())
            ));
        });

        // Chargement depuis SeanceDAO
        new Thread(() -> {
            try {
                SeanceDAO dao = new SeanceDAO();
                var list = dao.getAll();
                javafx.application.Platform.runLater(() ->
                    table.setItems(FXCollections.observableArrayList(list))
                );
            } catch (Exception e) {
                e.printStackTrace();
                javafx.application.Platform.runLater(() ->
                    table.setPlaceholder(new Label("Erreur de chargement : " + e.getMessage()))
                );
            }
        }).start();

        VBox card = new VBox(table);
        card.setStyle(
            "-fx-background-color: #141825;" +
            "-fx-background-radius: 16;" +
            "-fx-border-color: rgba(255,255,255,0.07);" +
            "-fx-border-radius: 16;" +
            "-fx-border-width: 1;"
        );
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox.setVgrow(card, Priority.ALWAYS);

        view.getChildren().addAll(toolbar, card);
        VBox.setVgrow(view, Priority.ALWAYS);

        view.setOpacity(0);
        FadeTransition ft = new FadeTransition(Duration.millis(300), view);
        ft.setFromValue(0); ft.setToValue(1); ft.play();

        return view;
    }
}
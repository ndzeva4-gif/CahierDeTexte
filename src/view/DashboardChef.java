package view;

import database.*;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.Rectangle;
import javafx.stage.*;
import javafx.util.Duration;
import model.*;
import java.util.List;

public class DashboardChef {

    private final Utilisateur user;
    private StackPane contentArea;
    private Stage stage;
    private Label titleLabel;

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private final SeanceDAO      seanceDAO      = new SeanceDAO();
    private final CoursDAO       coursDAO       = new CoursDAO();
    private final ClasseDAO      classeDAO      = new ClasseDAO();
    private final NotificationDAO notifDAO      = new NotificationDAO();

    public DashboardChef(Utilisateur user) { this.user = user; }

    // =========================================================
    //  SHOW
    // =========================================================
    public void show(Stage primaryStage) {
        this.stage = primaryStage;
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color:#0a0c14;");
        root.setLeft(buildSidebar());

        VBox center = new VBox(0);
        center.getChildren().add(buildTopbar());
        contentArea = new StackPane();
        ScrollPane scroll = new ScrollPane(contentArea);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color:transparent;-fx-border-color:transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        center.getChildren().add(scroll);
        root.setCenter(center);

        showHome();

        Scene scene = new Scene(root, 1150, 720);
        scene.getStylesheets().add(getClass().getResource("/css/edutrack.css").toExternalForm());
        stage.setTitle("EduTrack Pro — Chef : " + user.getNomComplet());
        stage.setScene(scene);
        stage.show();

        FadeTransition ft = new FadeTransition(Duration.millis(450), root);
        ft.setFromValue(0); ft.setToValue(1); ft.play();
    }

    // =========================================================
    //  SIDEBAR
    // =========================================================
    private VBox buildSidebar() {
        VBox sb = new VBox(0);
        sb.setMinWidth(240); sb.setMaxWidth(240);
        sb.setStyle("-fx-background-color:#141825;-fx-border-color:transparent #1e2a3a transparent transparent;-fx-border-width:0 1 0 0;");

        Region accent = new Region(); accent.setMinHeight(2); accent.setMaxHeight(2);
        accent.setStyle("-fx-background-color:linear-gradient(to right,transparent,#f59e0b,#fbbf24,transparent);");

        HBox logo = new HBox(11); logo.setAlignment(Pos.CENTER_LEFT);
        logo.setPadding(new Insets(18,16,16,16));
        logo.setStyle("-fx-border-color:transparent transparent #1e2a3a transparent;-fx-border-width:0 0 1 0;");
        StackPane lb = new StackPane();
        Rectangle lr = new Rectangle(40,40); lr.setArcWidth(12); lr.setArcHeight(12);
        lr.setFill(new LinearGradient(0,0,1,1,true,CycleMethod.NO_CYCLE,
            new Stop(0,Color.web("#f59e0b")),new Stop(1,Color.web("#d97706"))));
        lr.setEffect(new DropShadow(14,Color.web("#f59e0b",0.35)));
        Label li = new Label("📖"); li.setStyle("-fx-font-size:18px;");
        lb.getChildren().addAll(lr,li);
        VBox lt = new VBox(2);
        Label ln = new Label("EduTrack Pro"); ln.setStyle("-fx-font-size:15px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");
        Label ls = new Label("CHEF DE DÉPARTEMENT"); ls.setStyle("-fx-font-size:8px;-fx-text-fill:#3d4a6b;-fx-font-weight:bold;");
        lt.getChildren().addAll(ln,ls);
        logo.getChildren().addAll(lb,lt);

        VBox nav = new VBox(2); nav.setPadding(new Insets(14,10,0,10));
        Label nl = new Label("NAVIGATION"); nl.setStyle("-fx-font-size:9px;-fx-text-fill:#3d4a6b;-fx-padding:0 10 6 10;-fx-font-weight:bold;");

        Button[] btns = {
            navBtn("🏠","Tableau de bord"),
            navBtn("👥","Utilisateurs"),
            navBtn("📚","Cours"),
            navBtn("📅","Séances"),
            navBtn("📊","Statistiques"),
            navBtn("🔔","Notifications")
        };
        btns[0].getStyleClass().add("nav-btn-active");
        btns[0].setOnAction(e -> { setActive(btns,0); setTitle("Tableau de bord"); showHome(); });
        btns[1].setOnAction(e -> { setActive(btns,1); setTitle("Utilisateurs"); showUtilisateurs(); });
        btns[2].setOnAction(e -> { setActive(btns,2); setTitle("Cours"); showCours(); });
        btns[3].setOnAction(e -> { setActive(btns,3); setTitle("Séances"); showSeances(); });
        btns[4].setOnAction(e -> { setActive(btns,4); setTitle("Statistiques"); showStatistiques(); });
        btns[5].setOnAction(e -> { setActive(btns,5); setTitle("Notifications"); showNotifications(); });

        nav.getChildren().add(nl);
        for (Button b : btns) nav.getChildren().add(b);
        VBox.setVgrow(nav, Priority.ALWAYS);

        sb.getChildren().addAll(accent, logo, nav,
            new Region() {{ VBox.setVgrow(this, Priority.ALWAYS); }},
            buildFooter());
        return sb;
    }

    private HBox buildTopbar() {
        HBox bar = new HBox(); bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(0,24,0,24)); bar.setMinHeight(58); bar.setMaxHeight(58);
        bar.setStyle("-fx-background-color:#0f1220;-fx-border-color:transparent transparent #1e2a3a transparent;-fx-border-width:0 0 1 0;");

        VBox tb = new VBox(2);
        titleLabel = new Label("Tableau de bord");
        titleLabel.setStyle("-fx-font-size:20px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");
        Label sub = new Label("Chef de département — " + user.getNomComplet());
        sub.setStyle("-fx-font-size:11px;-fx-text-fill:#3d4a6b;");
        tb.getChildren().addAll(titleLabel, sub);

        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);

        // Badge notifications
        int nbNotif = notifDAO.countNonLues(user.getId());
        Button notifBtn = new Button("🔔" + (nbNotif > 0 ? "  (" + nbNotif + ")" : ""));
        notifBtn.getStyleClass().add("btn-ghost");
        notifBtn.setOnAction(e -> showNotifications());

        Button addUserBtn = new Button("＋  Nouvel utilisateur");
        addUserBtn.getStyleClass().add("btn-primary");
        addUserBtn.setOnAction(e -> showDialogUtilisateur(null, null));

        bar.getChildren().addAll(tb, sp, notifBtn, addUserBtn);
        return bar;
    }

    // =========================================================
    //  HOME
    // =========================================================
    private void showHome() {
        VBox view = new VBox(20); view.setPadding(new Insets(24));

        Label w = new Label("Bonjour, " + user.getNomComplet() + " 👋");
        w.setStyle("-fx-font-size:24px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");
        Label s = new Label("Gérez votre département depuis ce tableau de bord.");
        s.setStyle("-fx-font-size:13px;-fx-text-fill:#8892b0;");

        // Stats cards dynamiques
        HBox stats = new HBox(14);
        VBox[] cards = {
            statCard("👨‍🏫","Enseignants","...","stat-val-gold"),
            statCard("📅","Séances","...","stat-val-amber"),
            statCard("📚","Cours","...","stat-val-warm"),
            statCard("🔔","Notifications","...","stat-val-rust")
        };
        for (VBox c : cards) { stats.getChildren().add(c); HBox.setHgrow(c,Priority.ALWAYS); }

        // Quick actions
        HBox actions = new HBox(14);
        actions.getChildren().addAll(
            quickCard("👥","Utilisateurs","Gérer enseignants & responsables",()-> showUtilisateurs()),
            quickCard("📚","Cours","Assigner cours aux enseignants",()-> showCours()),
            quickCard("📅","Séances","Superviser toutes les séances",()-> showSeances()),
            quickCard("📊","Statistiques","Vue globale du département",()-> showStatistiques())
        );

        view.getChildren().addAll(w, s, stats, actions);
        setContent(view);

        // Charger les vraies données
        new Thread(() -> {
            int nbEns   = utilisateurDAO.getByRole("ENSEIGNANT").size();
            int nbSeance= seanceDAO.getAllSeances().size();
            int nbCours = coursDAO.getAll().size();
            int nbNotif = notifDAO.countNonLues(user.getId());
            Platform.runLater(() -> {
                ((Label)((VBox)stats.getChildren().get(0)).getChildren().get(1)).setText(String.valueOf(nbEns));
                ((Label)((VBox)stats.getChildren().get(1)).getChildren().get(1)).setText(String.valueOf(nbSeance));
                ((Label)((VBox)stats.getChildren().get(2)).getChildren().get(1)).setText(String.valueOf(nbCours));
                ((Label)((VBox)stats.getChildren().get(3)).getChildren().get(1)).setText(String.valueOf(nbNotif));
            });
        }).start();
    }

    // =========================================================
    //  UTILISATEURS
    // =========================================================
    private void showUtilisateurs() {
        VBox view = new VBox(14); view.setPadding(new Insets(24));

        HBox toolbar = new HBox(10); toolbar.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("👥  Gestion des utilisateurs");
        title.setStyle("-fx-font-size:20px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");
        Region sp = new Region(); HBox.setHgrow(sp,Priority.ALWAYS);
        Button addBtn = new Button("＋  Ajouter"); addBtn.getStyleClass().add("btn-primary");
        toolbar.getChildren().addAll(title, sp, addBtn);

        // Filtre rôle
        HBox filtreRow = new HBox(10); filtreRow.setAlignment(Pos.CENTER_LEFT);
        ComboBox<String> filtreRole = new ComboBox<>();
        filtreRole.getItems().addAll("Tous","ENSEIGNANT","RESPONSABLE_CLASSE","CHEF_DEPARTEMENT");
        filtreRole.setValue("Tous");
        filtreRole.setStyle("-fx-background-color:#1c2236;-fx-text-fill:#f0f2fa;");
        Label filtreLabel = new Label("Filtrer par rôle :"); filtreLabel.setStyle("-fx-text-fill:#8892b0;");
        filtreRow.getChildren().addAll(filtreLabel, filtreRole);

        TableView<Utilisateur> table = buildTableUtilisateurs();
        ObservableList<Utilisateur> allData = FXCollections.observableArrayList();
        ObservableList<Utilisateur> filteredData = FXCollections.observableArrayList();
        table.setItems(filteredData);

        filtreRole.setOnAction(e -> {
            filteredData.clear();
            String sel = filtreRole.getValue();
            if ("Tous".equals(sel)) filteredData.addAll(allData);
            else allData.stream().filter(u -> sel.equals(u.getRole())).forEach(filteredData::add);
        });

        // Boutons actions
        HBox actRow = new HBox(10);
        Button editBtn = new Button("✏️  Modifier"); editBtn.getStyleClass().add("btn-primary"); editBtn.setDisable(true);
        Button toggleBtn = new Button("⏸  Désactiver"); toggleBtn.getStyleClass().add("btn-ghost"); toggleBtn.setDisable(true);
        Button delBtn = new Button("🗑  Supprimer"); delBtn.getStyleClass().add("btn-danger"); delBtn.setDisable(true);
        actRow.getChildren().addAll(editBtn, toggleBtn, delBtn);

        table.getSelectionModel().selectedItemProperty().addListener((obs,old,sel) -> {
            boolean ok = sel != null;
            editBtn.setDisable(!ok); delBtn.setDisable(!ok); toggleBtn.setDisable(!ok);
            if (ok) toggleBtn.setText(sel.isActif() ? "⏸  Désactiver" : "▶  Activer");
        });

        addBtn.setOnAction(e -> showDialogUtilisateur(null, () -> loadUtilisateurs(allData, filteredData, filtreRole)));
        editBtn.setOnAction(e -> {
            Utilisateur sel = table.getSelectionModel().getSelectedItem();
            if (sel != null) showDialogUtilisateur(sel, () -> loadUtilisateurs(allData, filteredData, filtreRole));
        });
        toggleBtn.setOnAction(e -> {
            Utilisateur sel = table.getSelectionModel().getSelectedItem();
            if (sel != null) {
                utilisateurDAO.toggleActif(sel.getId(), !sel.isActif());
                loadUtilisateurs(allData, filteredData, filtreRole);
            }
        });
        delBtn.setOnAction(e -> {
            Utilisateur sel = table.getSelectionModel().getSelectedItem();
            if (sel != null) {
                Alert a = new Alert(Alert.AlertType.CONFIRMATION,
                    "Supprimer " + sel.getNomComplet() + " ?", ButtonType.YES, ButtonType.NO);
                a.showAndWait().ifPresent(r -> {
                    if (r == ButtonType.YES) {
                        utilisateurDAO.delete(sel.getId());
                        loadUtilisateurs(allData, filteredData, filtreRole);
                    }
                });
            }
        });

        VBox card = wrapTable(table);
        view.getChildren().addAll(toolbar, filtreRow, actRow, card);
        setContent(view);
        loadUtilisateurs(allData, filteredData, filtreRole);
    }

    private TableView<Utilisateur> buildTableUtilisateurs() {
        TableView<Utilisateur> t = new TableView<>();
        t.setStyle("-fx-background-color:transparent;");
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        t.setPlaceholder(new Label("Aucun utilisateur."));

        TableColumn<Utilisateur,Integer> c0 = col("ID","id"); c0.setMaxWidth(55);
        TableColumn<Utilisateur,String>  c1 = col("NOM","nom");
        TableColumn<Utilisateur,String>  c2 = col("PRÉNOM","prenom");
        TableColumn<Utilisateur,String>  c3 = col("EMAIL","email");
        TableColumn<Utilisateur,String>  c4 = col("TÉLÉPHONE","telephone");
        TableColumn<Utilisateur,String>  c5 = col("RÔLE","role");
        c5.setCellFactory(col -> new TableCell<Utilisateur,String>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v,empty); if(empty||v==null){setGraphic(null);return;}
                String color = v.equals("CHEF_DEPARTEMENT")?"#f59e0b":v.equals("ENSEIGNANT")?"#3b82f6":"#10b981";
                String bg    = v.equals("CHEF_DEPARTEMENT")?"rgba(245,158,11,0.12)":v.equals("ENSEIGNANT")?"rgba(59,130,246,0.12)":"rgba(16,185,129,0.12)";
                Label b = new Label(v); b.setStyle("-fx-background-color:"+bg+";-fx-text-fill:"+color+";-fx-background-radius:6;-fx-padding:2 9;-fx-font-size:11px;-fx-font-weight:bold;");
                setGraphic(b);
            }
        });
        TableColumn<Utilisateur,Boolean> c6 = new TableColumn<>("STATUT");
        c6.setCellValueFactory(new PropertyValueFactory<>("actif"));
        c6.setCellFactory(col -> new TableCell<Utilisateur,Boolean>() {
            @Override protected void updateItem(Boolean v, boolean empty) {
                super.updateItem(v,empty); if(empty||v==null){setGraphic(null);return;}
                Label b = new Label(v ? "ACTIF" : "INACTIF");
                b.setStyle("-fx-background-color:"+(v?"rgba(16,185,129,0.12)":"rgba(239,68,68,0.12)")+
                    ";-fx-text-fill:"+(v?"#10b981":"#ef4444")+
                    ";-fx-background-radius:6;-fx-padding:2 9;-fx-font-size:11px;-fx-font-weight:bold;");
                setGraphic(b);
            }
        });
        t.getColumns().addAll(c0,c1,c2,c3,c4,c5,c6);
        return t;
    }

    private void loadUtilisateurs(ObservableList<Utilisateur> all, ObservableList<Utilisateur> filtered, ComboBox<String> filtre) {
        new Thread(() -> {
            List<Utilisateur> list = utilisateurDAO.getAll();
            Platform.runLater(() -> {
                all.setAll(list); filtered.clear();
                String sel = filtre.getValue();
                if ("Tous".equals(sel)) filtered.addAll(all);
                else all.stream().filter(u -> sel.equals(u.getRole())).forEach(filtered::add);
            });
        }).start();
    }

    private void showDialogUtilisateur(Utilisateur existing, Runnable onSave) {
        Stage modal = new Stage();
        modal.initModality(Modality.APPLICATION_MODAL);
        modal.initOwner(stage);
        modal.setTitle(existing == null ? "Nouvel utilisateur" : "Modifier " + existing.getNomComplet());

        VBox root = new VBox(14); root.setPadding(new Insets(26));
        root.setStyle("-fx-background-color:#141825;"); root.setPrefWidth(460);

        Label title = new Label(existing == null ? "＋  Nouvel utilisateur" : "✏️  Modifier l'utilisateur");
        title.setStyle("-fx-font-size:17px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");

        TextField nomF    = formField("NOM", existing != null ? existing.getNom() : "");
        TextField prenomF = formField("PRÉNOM", existing != null ? existing.getPrenom() : "");
        TextField emailF  = formField("EMAIL", existing != null ? existing.getEmail() : "");
        TextField telF    = formField("TÉLÉPHONE", existing != null ? existing.getTelephone() : "");
        TextField pwdF    = formField("MOT DE PASSE" + (existing != null ? " (laisser vide = inchangé)" : ""), "");

        ComboBox<String> roleBox = new ComboBox<>();
        roleBox.getItems().addAll("ENSEIGNANT","RESPONSABLE_CLASSE","CHEF_DEPARTEMENT");
        roleBox.setMaxWidth(Double.MAX_VALUE);
        roleBox.setStyle("-fx-background-color:#1c2236;-fx-text-fill:#f0f2fa;");
        if (existing != null) roleBox.setValue(existing.getRole());
        else roleBox.setPromptText("Sélectionner un rôle...");

        // Classe (pour responsable)
        ComboBox<Classe> classeBox = new ComboBox<>();
        classeBox.setMaxWidth(Double.MAX_VALUE);
        classeBox.setStyle("-fx-background-color:#1c2236;-fx-text-fill:#f0f2fa;");
        classeBox.setPromptText("Sélectionner une classe...");
        classeBox.setVisible(false);
        List<Classe> classes = classeDAO.getAll();
        classeBox.getItems().addAll(classes);
        if (existing != null && "RESPONSABLE_CLASSE".equals(existing.getRole())) {
            classeBox.setVisible(true);
            classes.stream().filter(c -> c.getIdClasse() == existing.getClasseId())
                .findFirst().ifPresent(classeBox::setValue);
        }
        roleBox.setOnAction(e -> classeBox.setVisible("RESPONSABLE_CLASSE".equals(roleBox.getValue())));

        Label errLbl = new Label(); errLbl.setStyle("-fx-text-fill:#ef4444;-fx-font-size:12px;");

        HBox btns = new HBox(12); btns.setAlignment(Pos.CENTER_RIGHT);
        Button cancel = new Button("Annuler"); cancel.getStyleClass().add("btn-ghost");
        cancel.setOnAction(e -> modal.close());
        Button save = new Button(existing == null ? "＋  Créer" : "✔  Sauvegarder");
        save.getStyleClass().add("btn-primary");

        save.setOnAction(e -> {
            if (nomF.getText().isEmpty() || emailF.getText().isEmpty() || roleBox.getValue() == null) {
                errLbl.setText("⚠  Nom, email et rôle sont obligatoires."); return;
            }
            if (existing == null && pwdF.getText().isEmpty()) {
                errLbl.setText("⚠  Le mot de passe est obligatoire pour un nouvel utilisateur."); return;
            }
            Utilisateur u = existing != null ? existing : new Utilisateur();
            u.setNom(nomF.getText().trim());
            u.setPrenom(prenomF.getText().trim());
            u.setEmail(emailF.getText().trim());
            u.setRole(roleBox.getValue());
            u.setTelephone(telF.getText().trim());
            u.setActif(true);
            if (classeBox.getValue() != null) u.setClasseId(classeBox.getValue().getIdClasse());
            if (!pwdF.getText().isEmpty()) u.setMotDePasse(pwdF.getText());

            if (existing == null) {
                utilisateurDAO.insert(u);
            } else {
                utilisateurDAO.update(u);
                if (!pwdF.getText().isEmpty()) utilisateurDAO.updateMotDePasse(u.getId(), pwdF.getText());
            }
            modal.close();
            if (onSave != null) onSave.run();
        });

        btns.getChildren().addAll(cancel, save);
        root.getChildren().addAll(title, nomF, prenomF, emailF, telF, pwdF, roleBox, classeBox, errLbl, btns);
        modal.setScene(new Scene(root));
        modal.showAndWait();
    }

    // =========================================================
    //  COURS
    // =========================================================
    private void showCours() {
        VBox view = new VBox(14); view.setPadding(new Insets(24));

        HBox toolbar = new HBox(10); toolbar.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("📚  Gestion des cours");
        title.setStyle("-fx-font-size:20px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");
        Region sp = new Region(); HBox.setHgrow(sp,Priority.ALWAYS);
        Button addBtn = new Button("＋  Ajouter cours"); addBtn.getStyleClass().add("btn-primary");
        toolbar.getChildren().addAll(title, sp, addBtn);

        TableView<Cours> table = new TableView<>();
        table.setStyle("-fx-background-color:transparent;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("Aucun cours."));

        TableColumn<Cours,Integer> c0 = col("ID","idCours"); c0.setMaxWidth(55);
        TableColumn<Cours,String>  c1 = col("COURS","nomCours");
        TableColumn<Cours,String>  c2 = col("DESCRIPTION","description");
        TableColumn<Cours,Integer> c3 = col("VOL. H.","volumeHoraire"); c3.setMaxWidth(80);
        TableColumn<Cours,Integer> c4 = col("ENS. ID","enseignantId"); c4.setMaxWidth(80);
        TableColumn<Cours,Integer> c5 = col("CLASSE ID","classeId"); c5.setMaxWidth(85);
        table.getColumns().addAll(c0,c1,c2,c3,c4,c5);

        ObservableList<Cours> data = FXCollections.observableArrayList();
        table.setItems(data);

        HBox actRow = new HBox(10);
        Button assignBtn = new Button("👨‍🏫  Assigner enseignant"); assignBtn.getStyleClass().add("btn-primary"); assignBtn.setDisable(true);
        Button delBtn = new Button("🗑  Supprimer"); delBtn.getStyleClass().add("btn-danger"); delBtn.setDisable(true);
        actRow.getChildren().addAll(assignBtn, delBtn);

        table.getSelectionModel().selectedItemProperty().addListener((obs,old,sel) -> {
            assignBtn.setDisable(sel==null); delBtn.setDisable(sel==null);
        });

        addBtn.setOnAction(e -> showDialogCours(null, () -> loadCours(data)));
        assignBtn.setOnAction(e -> {
            Cours sel = table.getSelectionModel().getSelectedItem();
            if (sel != null) showDialogAssignerEnseignant(sel, () -> loadCours(data));
        });
        delBtn.setOnAction(e -> {
            Cours sel = table.getSelectionModel().getSelectedItem();
            if (sel != null) {
                Alert a = new Alert(Alert.AlertType.CONFIRMATION,"Supprimer ce cours ?",ButtonType.YES,ButtonType.NO);
                a.showAndWait().ifPresent(r -> { if(r==ButtonType.YES){ coursDAO.delete(sel.getIdCours()); loadCours(data); } });
            }
        });

        view.getChildren().addAll(toolbar, actRow, wrapTable(table));
        setContent(view);
        loadCours(data);
    }

    private void loadCours(ObservableList<Cours> data) {
        new Thread(() -> {
            List<Cours> list = coursDAO.getAll();
            Platform.runLater(() -> data.setAll(list));
        }).start();
    }

    private void showDialogCours(Cours existing, Runnable onSave) {
        Stage modal = new Stage();
        modal.initModality(Modality.APPLICATION_MODAL); modal.initOwner(stage);
        modal.setTitle("Ajouter un cours");

        VBox root = new VBox(14); root.setPadding(new Insets(26));
        root.setStyle("-fx-background-color:#141825;"); root.setPrefWidth(440);

        Label title = new Label("＋  Nouveau cours");
        title.setStyle("-fx-font-size:17px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");

        TextField nomF = formField("NOM DU COURS","");
        TextField descF = formField("DESCRIPTION","");
        TextField volF  = formField("VOLUME HORAIRE (heures)","");

        Label ensLbl = new Label("ENSEIGNANT"); ensLbl.setStyle("-fx-font-size:10px;-fx-font-weight:bold;-fx-text-fill:#8892b0;");
        ComboBox<Utilisateur> ensBox = new ComboBox<>();
        ensBox.setMaxWidth(Double.MAX_VALUE); ensBox.setPromptText("Choisir enseignant...");
        ensBox.getItems().addAll(utilisateurDAO.getEnseignants());

        Label clsLbl = new Label("CLASSE"); clsLbl.setStyle("-fx-font-size:10px;-fx-font-weight:bold;-fx-text-fill:#8892b0;");
        ComboBox<Classe> clsBox = new ComboBox<>();
        clsBox.setMaxWidth(Double.MAX_VALUE); clsBox.setPromptText("Choisir classe...");
        clsBox.getItems().addAll(classeDAO.getAll());

        Label errLbl = new Label(); errLbl.setStyle("-fx-text-fill:#ef4444;-fx-font-size:12px;");

        HBox btns = new HBox(12); btns.setAlignment(Pos.CENTER_RIGHT);
        Button cancel = new Button("Annuler"); cancel.getStyleClass().add("btn-ghost");
        cancel.setOnAction(e -> modal.close());
        Button save = new Button("＋  Créer"); save.getStyleClass().add("btn-primary");

        save.setOnAction(e -> {
            if (nomF.getText().isEmpty()) { errLbl.setText("⚠  Nom obligatoire."); return; }
            Cours c = new Cours();
            c.setNomCours(nomF.getText().trim());
            c.setDescription(descF.getText().trim());
            try { c.setVolumeHoraire(Integer.parseInt(volF.getText().trim())); } catch(Exception ex) { c.setVolumeHoraire(0); }
            if (ensBox.getValue() != null) c.setEnseignantId(ensBox.getValue().getId());
            if (clsBox.getValue() != null) c.setClasseId(clsBox.getValue().getIdClasse());
            c.setAnneeId(1);
            coursDAO.insert(c);
            // Notifier l'enseignant si assigné
            if (ensBox.getValue() != null && clsBox.getValue() != null) {
                notifDAO.notifierAssignation(ensBox.getValue().getId(), user.getId(),
                    c.getIdCours(), c.getNomCours(), clsBox.getValue().getNomClasse());
            }
            modal.close();
            if (onSave != null) onSave.run();
        });

        btns.getChildren().addAll(cancel, save);
        root.getChildren().addAll(title, nomF, descF, volF, ensLbl, ensBox, clsLbl, clsBox, errLbl, btns);
        modal.setScene(new Scene(root)); modal.showAndWait();
    }

    private void showDialogAssignerEnseignant(Cours cours, Runnable onSave) {
        Stage modal = new Stage();
        modal.initModality(Modality.APPLICATION_MODAL); modal.initOwner(stage);
        modal.setTitle("Assigner un enseignant");

        VBox root = new VBox(14); root.setPadding(new Insets(26));
        root.setStyle("-fx-background-color:#141825;"); root.setPrefWidth(400);

        Label title = new Label("👨‍🏫  Assigner — " + cours.getNomCours());
        title.setStyle("-fx-font-size:16px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");

        ComboBox<Utilisateur> ensBox = new ComboBox<>();
        ensBox.setMaxWidth(Double.MAX_VALUE); ensBox.setPromptText("Choisir enseignant...");
        ensBox.getItems().addAll(utilisateurDAO.getEnseignants());

        // Pré-sélectionner l'enseignant actuel
        if (cours.getEnseignantId() > 0) {
            ensBox.getItems().stream()
                .filter(u -> u.getId() == cours.getEnseignantId())
                .findFirst().ifPresent(ensBox::setValue);
        }

        HBox btns = new HBox(12); btns.setAlignment(Pos.CENTER_RIGHT);
        Button cancel = new Button("Annuler"); cancel.getStyleClass().add("btn-ghost");
        cancel.setOnAction(e -> modal.close());
        Button save = new Button("✔  Assigner"); save.getStyleClass().add("btn-primary");
        save.setOnAction(e -> {
            if (ensBox.getValue() != null) {
                coursDAO.assignerEnseignant(cours.getIdCours(), ensBox.getValue().getId());
                // Notifier l'enseignant
                Classe cl = classeDAO.getById(cours.getClasseId());
                notifDAO.notifierAssignation(ensBox.getValue().getId(), user.getId(),
                    cours.getIdCours(), cours.getNomCours(),
                    cl != null ? cl.getNomClasse() : "N/A");
                modal.close();
                if (onSave != null) onSave.run();
            }
        });
        btns.getChildren().addAll(cancel, save);
        root.getChildren().addAll(title, ensBox, btns);
        modal.setScene(new Scene(root)); modal.showAndWait();
    }

    // =========================================================
    //  SÉANCES
    // =========================================================
    private void showSeances() {
        VBox view = new VBox(14); view.setPadding(new Insets(24));
        Label title = new Label("📅  Toutes les séances");
        title.setStyle("-fx-font-size:20px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");

        TableView<Seance> table = new TableView<>();
        table.setStyle("-fx-background-color:transparent;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("Aucune séance."));

        TableColumn<Seance,String>  c1 = col("DATE","dateSeance");
        TableColumn<Seance,String>  c2 = col("HEURE","heureDebut");
        TableColumn<Seance,Integer> c3 = col("DURÉE","dureeMinutes"); c3.setMaxWidth(80);
        TableColumn<Seance,String>  c4 = col("SALLE","salle"); c4.setMaxWidth(80);
        TableColumn<Seance,String>  c5 = col("CHAPITRE","chapitre");
        TableColumn<Seance,String>  c6 = col("STATUT","statutValidation");
        c6.setCellFactory(col -> new TableCell<Seance,String>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v,empty); if(empty||v==null){setGraphic(null);return;}
                String color = v.equals("VALIDE")?"#10b981":v.equals("REJETE")?"#ef4444":"#f59e0b";
                String bg    = v.equals("VALIDE")?"rgba(16,185,129,0.12)":v.equals("REJETE")?"rgba(239,68,68,0.12)":"rgba(245,158,11,0.12)";
                Label b = new Label(v); b.setStyle("-fx-background-color:"+bg+";-fx-text-fill:"+color+";-fx-background-radius:6;-fx-padding:2 9;-fx-font-size:11px;-fx-font-weight:bold;");
                setGraphic(b);
            }
        });
        table.getColumns().addAll(c1,c2,c3,c4,c5,c6);

        ObservableList<Seance> data = FXCollections.observableArrayList();
        table.setItems(data);

        // Bouton Voir détails
        HBox actRow = new HBox(10);
        Button detailBtn = new Button("🔍  Voir détails"); detailBtn.getStyleClass().add("btn-primary"); detailBtn.setDisable(true);
        actRow.getChildren().add(detailBtn);
        table.getSelectionModel().selectedItemProperty().addListener((obs,old,sel) -> detailBtn.setDisable(sel==null));
        detailBtn.setOnAction(e -> {
            Seance sel = table.getSelectionModel().getSelectedItem();
            if (sel != null) showDetailSeance(sel);
        });

        view.getChildren().addAll(title, actRow, wrapTable(table));
        setContent(view);

        new Thread(() -> {
            List<Seance> list = seanceDAO.getAllSeances();
            Platform.runLater(() -> data.setAll(list));
        }).start();
    }

    private void showDetailSeance(Seance s) {
        Stage modal = new Stage();
        modal.initModality(Modality.APPLICATION_MODAL); modal.initOwner(stage);
        modal.setTitle("Détails de la séance");

        VBox root = new VBox(14); root.setPadding(new Insets(26));
        root.setStyle("-fx-background-color:#141825;"); root.setPrefWidth(500);

        Label title = new Label("🔍  Détails de la séance");
        title.setStyle("-fx-font-size:17px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");

        Cours cours = coursDAO.getById(s.getCoursId());
        Utilisateur ens = cours != null ? utilisateurDAO.findById(cours.getEnseignantId()) : null;
        Classe cl = cours != null ? classeDAO.getById(cours.getClasseId()) : null;
        double heuresReal = seanceDAO.getHeuresRealisees(s.getCoursId());
        double heuresRest = cours != null ? cours.getVolumeHoraire() - heuresReal : 0;

        VBox info = new VBox(10);
        info.setStyle("-fx-background-color:#1c2236;-fx-background-radius:12;-fx-padding:16;");
        info.getChildren().addAll(
            detailRow("📚 Cours",          cours != null ? cours.getNomCours() : "N/A"),
            detailRow("👨‍🏫 Enseignant",   ens != null ? ens.getNomComplet() : "N/A"),
            detailRow("🏛 Classe",          cl != null ? cl.getNomClasse() : "N/A"),
            detailRow("📅 Date",            s.getDateSeance() != null ? s.getDateSeance().toString() : "N/A"),
            detailRow("⏰ Heure",           s.getHeureDebut() != null ? s.getHeureDebut().toString() : "N/A"),
            detailRow("⏱ Durée",           s.getDureeMinutes() + " min"),
            detailRow("🚪 Salle",           s.getSalle() != null ? s.getSalle() : "N/A"),
            detailRow("📖 Chapitre",        s.getChapitre() != null ? s.getChapitre() : "N/A"),
            detailRow("🎯 Objectifs",       s.getObjectifs() != null ? s.getObjectifs() : "N/A"),
            detailRow("📝 Contenu",         s.getContenu() != null ? s.getContenu() : "N/A"),
            detailRow("📋 Travaux donnés",  s.getTravauxDonnes() != null ? s.getTravauxDonnes() : "N/A"),
            detailRow("🕐 Heures réalisées", String.format("%.1fh / %dh prévu", heuresReal, cours != null ? cours.getVolumeHoraire() : 0)),
            detailRow("⏳ Heures restantes", String.format("%.1fh", heuresRest))
        );

        // Barre de progression
        double pct = cours != null && cours.getVolumeHoraire() > 0 ? heuresReal / cours.getVolumeHoraire() : 0;
        ProgressBar prog = new ProgressBar(Math.min(pct, 1.0));
        prog.setMaxWidth(Double.MAX_VALUE); prog.setPrefHeight(10);
        prog.setStyle("-fx-accent:#f59e0b;");

        Button close = new Button("Fermer"); close.getStyleClass().add("btn-ghost");
        close.setOnAction(e -> modal.close());

        root.getChildren().addAll(title, info, prog, close);
        modal.setScene(new Scene(root)); modal.showAndWait();
    }

    private HBox detailRow(String label, String value) {
        HBox row = new HBox(10); row.setAlignment(Pos.CENTER_LEFT);
        Label lbl = new Label(label); lbl.setStyle("-fx-text-fill:#8892b0;-fx-font-size:12px;"); lbl.setMinWidth(160);
        Label val = new Label(value); val.setStyle("-fx-text-fill:#f0f2fa;-fx-font-size:12px;"); val.setWrapText(true);
        row.getChildren().addAll(lbl,val);
        return row;
    }

    // =========================================================
    //  STATISTIQUES
    // =========================================================
    private void showStatistiques() {
        VBox view = new VBox(20); view.setPadding(new Insets(24));
        Label title = new Label("📊  Statistiques globales");
        title.setStyle("-fx-font-size:20px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");
        Label loading = new Label("⏳ Chargement...");
        loading.setStyle("-fx-text-fill:#8892b0;");
        view.getChildren().addAll(title, loading);
        setContent(view);

        new Thread(() -> {
            List<Utilisateur> users   = utilisateurDAO.getAll();
            List<Seance>      seances = seanceDAO.getAllSeances();
            List<Cours>       cours   = coursDAO.getAll();
            List<Classe>      classes = classeDAO.getAll();

            long nbEns  = users.stream().filter(u -> "ENSEIGNANT".equals(u.getRole())).count();
            long nbResp = users.stream().filter(u -> "RESPONSABLE_CLASSE".equals(u.getRole())).count();
            long valide = seances.stream().filter(s -> "VALIDE".equals(s.getStatutValidation())).count();
            long attente= seances.stream().filter(s -> "EN_ATTENTE".equals(s.getStatutValidation())).count();
            long rejete = seances.stream().filter(s -> "REJETE".equals(s.getStatutValidation())).count();
            double pct  = seances.size()>0 ? valide*100.0/seances.size() : 0;

            Platform.runLater(() -> {
                view.getChildren().remove(loading);

                HBox row1 = new HBox(14);
                row1.getChildren().addAll(
                    statCard("👨‍🏫","Enseignants",String.valueOf(nbEns),"stat-val-gold"),
                    statCard("👤","Responsables",String.valueOf(nbResp),"stat-val-amber"),
                    statCard("📚","Cours",String.valueOf(cours.size()),"stat-val-warm"),
                    statCard("🏛","Classes",String.valueOf(classes.size()),"stat-val-rust")
                );
                for (javafx.scene.Node n : row1.getChildren()) HBox.setHgrow(n,Priority.ALWAYS);

                HBox row2 = new HBox(14);
                row2.getChildren().addAll(
                    statCard("📅","Total séances",String.valueOf(seances.size()),"stat-val-gold"),
                    statCard("✅","Validées",String.valueOf(valide),"stat-val-amber"),
                    statCard("⏳","En attente",String.valueOf(attente),"stat-val-warm"),
                    statCard("❌","Rejetées",String.valueOf(rejete),"stat-val-rust")
                );
                for (javafx.scene.Node n : row2.getChildren()) HBox.setHgrow(n,Priority.ALWAYS);

                VBox prog = new VBox(10);
                prog.setStyle("-fx-background-color:#141825;-fx-background-radius:16;-fx-border-color:rgba(255,255,255,0.07);-fx-border-radius:16;-fx-border-width:1;-fx-padding:20;");
                Label pt = new Label("Taux de validation global");
                pt.setStyle("-fx-font-size:15px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");
                Label pv = new Label(String.format("%.0f%%", pct));
                pv.setStyle("-fx-font-size:38px;-fx-font-weight:bold;-fx-text-fill:#f59e0b;");
                ProgressBar bar = new ProgressBar(pct/100);
                bar.setMaxWidth(Double.MAX_VALUE); bar.setPrefHeight(12);
                bar.setStyle("-fx-accent:#f59e0b;");
                prog.getChildren().addAll(pt, pv, bar);

                view.getChildren().addAll(row1, row2, prog);
            });
        }).start();
    }

    // =========================================================
    //  NOTIFICATIONS
    // =========================================================
    private void showNotifications() {
        VBox view = new VBox(14); view.setPadding(new Insets(24));
        Label title = new Label("🔔  Notifications");
        title.setStyle("-fx-font-size:20px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");

        Button markAllBtn = new Button("✅  Tout marquer lu"); markAllBtn.getStyleClass().add("btn-ghost");

        VBox notifList = new VBox(8);
        ScrollPane sp = new ScrollPane(notifList); sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color:transparent;-fx-border-color:transparent;");

        view.getChildren().addAll(title, markAllBtn, sp);
        setContent(view);

        new Thread(() -> {
            List<model.Notification> list = notifDAO.getByDestinataire(user.getId());
            Platform.runLater(() -> {
                notifList.getChildren().clear();
                if (list.isEmpty()) {
                    Label empty = new Label("Aucune notification.");
                    empty.setStyle("-fx-text-fill:#8892b0;"); notifList.getChildren().add(empty); return;
                }
                for (model.Notification n : list) {
                    HBox card = new HBox(14); card.setAlignment(Pos.CENTER_LEFT);
                    card.setPadding(new Insets(14,16,14,16));
                    String bg = "NON_LUE".equals(n.getEtat()) ? "#1c2236" : "#141825";
                    card.setStyle("-fx-background-color:"+bg+";-fx-background-radius:12;-fx-border-color:rgba(255,255,255,0.07);-fx-border-radius:12;-fx-border-width:1;");
                    String icon = switch(n.getTypeNotif()!=null?n.getTypeNotif():"GENERAL") {
                        case "VALIDATION" -> "✅";
                        case "REJET"      -> "❌";
                        case "ASSIGNATION"-> "📚";
                        case "PRESENCE"   -> "📋";
                        default           -> "🔔";
                    };
                    Label ic = new Label(icon); ic.setStyle("-fx-font-size:18px;");
                    VBox txt = new VBox(3); HBox.setHgrow(txt,Priority.ALWAYS);
                    Label msg = new Label(n.getMessage()); msg.setStyle("-fx-text-fill:#f0f2fa;-fx-font-size:13px;"); msg.setWrapText(true);
                    Label date = new Label(n.getDateEnvoi() != null ? n.getDateEnvoi().toString() : "");
                    date.setStyle("-fx-text-fill:#3d4a6b;-fx-font-size:10px;");
                    txt.getChildren().addAll(msg, date);
                    if ("NON_LUE".equals(n.getEtat())) {
                        Label badge = new Label("NEW");
                        badge.setStyle("-fx-background-color:rgba(245,158,11,0.15);-fx-text-fill:#f59e0b;-fx-background-radius:6;-fx-padding:2 8;-fx-font-size:10px;-fx-font-weight:bold;");
                        card.getChildren().addAll(ic, txt, badge);
                    } else {
                        card.getChildren().addAll(ic, txt);
                    }
                    card.setOnMouseClicked(e -> { notifDAO.marquerLue(n.getIdNotification()); showNotifications(); });
                    notifList.getChildren().add(card);
                }
                markAllBtn.setOnAction(e -> { notifDAO.marquerToutesLues(user.getId()); showNotifications(); });
            });
        }).start();
    }

    // =========================================================
    //  HELPERS UI
    // =========================================================
    private VBox buildFooter() {
        VBox footer = new VBox(8); footer.setPadding(new Insets(12,10,12,10));
        footer.setStyle("-fx-border-color:#1e2a3a transparent transparent transparent;-fx-border-width:1 0 0 0;");
        HBox uc = new HBox(10); uc.setAlignment(Pos.CENTER_LEFT); uc.setPadding(new Insets(11,12,11,12));
        uc.setStyle("-fx-background-color:#1c2236;-fx-background-radius:12;-fx-border-color:rgba(255,255,255,0.07);-fx-border-radius:12;-fx-border-width:1;");
        Label av = new Label(user.getInitiales());
        av.setMinSize(36,36); av.setMaxSize(36,36); av.setAlignment(Pos.CENTER);
        av.setStyle("-fx-background-color:linear-gradient(to bottom right,#f59e0b,#d97706);-fx-background-radius:10;-fx-text-fill:#1a0a00;-fx-font-weight:bold;");
        VBox ui = new VBox(2);
        Label un = new Label(user.getNomComplet()); un.setStyle("-fx-font-size:13px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");
        Label ur = new Label("Chef de département"); ur.setStyle("-fx-font-size:10px;-fx-text-fill:#8892b0;");
        ui.getChildren().addAll(un,ur); uc.getChildren().addAll(av,ui);
        Button logout = new Button("🚪  Déconnexion"); logout.setMaxWidth(Double.MAX_VALUE);
        logout.getStyleClass().add("btn-ghost");
        logout.setOnAction(e -> new LoginView().show(stage));
        footer.getChildren().addAll(uc, logout);
        return footer;
    }

    private VBox statCard(String icon, String label, String value, String sc) {
        VBox card = new VBox(6); card.setPadding(new Insets(16,18,16,18));
        card.setStyle("-fx-background-color:#141825;-fx-background-radius:14;-fx-border-color:rgba(255,255,255,0.07);-fx-border-radius:14;-fx-border-width:1;");
        Label ic = new Label(icon); ic.setStyle("-fx-font-size:20px;");
        Label vl = new Label(value); vl.getStyleClass().add(sc);
        Label lb = new Label(label); lb.getStyleClass().add("stat-label");
        card.getChildren().addAll(ic,vl,lb);
        return card;
    }

    private VBox quickCard(String icon, String title, String sub, Runnable action) {
        VBox card = new VBox(10); card.setPadding(new Insets(18,16,18,16));
        card.setStyle("-fx-background-color:#141825;-fx-background-radius:14;-fx-border-color:rgba(255,255,255,0.07);-fx-border-radius:14;-fx-border-width:1;-fx-cursor:hand;");
        HBox.setHgrow(card, Priority.ALWAYS);
        Label ic = new Label(icon); ic.setStyle("-fx-font-size:24px;");
        Label tl = new Label(title); tl.setStyle("-fx-font-size:14px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");
        Label sl = new Label(sub); sl.setStyle("-fx-font-size:11px;-fx-text-fill:#8892b0;"); sl.setWrapText(true);
        Button btn = new Button("Accéder →"); btn.getStyleClass().add("btn-primary");
        btn.setOnAction(e -> action.run());
        card.getChildren().addAll(ic,tl,sl,btn);
        card.setOnMouseEntered(e -> card.setStyle("-fx-background-color:#1c2236;-fx-background-radius:14;-fx-border-color:rgba(245,158,11,0.25);-fx-border-radius:14;-fx-border-width:1;-fx-cursor:hand;"));
        card.setOnMouseExited(e -> card.setStyle("-fx-background-color:#141825;-fx-background-radius:14;-fx-border-color:rgba(255,255,255,0.07);-fx-border-radius:14;-fx-border-width:1;-fx-cursor:hand;"));
        return card;
    }

    private TextField formField(String prompt, String value) {
        TextField f = new TextField(value); f.setPromptText(prompt);
        f.setStyle("-fx-background-color:#1c2236;-fx-text-fill:#f0f2fa;-fx-border-color:rgba(255,255,255,0.1);-fx-border-radius:8;-fx-background-radius:8;-fx-padding:10;");
        return f;
    }

    private VBox wrapTable(TableView<?> table) {
        VBox card = new VBox(0, table);
        card.setStyle("-fx-background-color:#141825;-fx-background-radius:16;-fx-border-color:rgba(255,255,255,0.07);-fx-border-radius:16;-fx-border-width:1;");
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox.setVgrow(card,  Priority.ALWAYS);
        return card;
    }

    @SuppressWarnings("unchecked")
    private <T, V> TableColumn<T, V> col(String header, String property) {
        TableColumn<T,V> c = new TableColumn<>(header);
        c.setCellValueFactory(new PropertyValueFactory<>(property));
        return c;
    }

    private <T> TableCell<T,String> badgeCellInstance(
            java.util.function.Function<String,String> colorFn,
            java.util.function.Function<String,String> bgFn) {
        return new TableCell<T,String>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v,empty); if(empty||v==null){setGraphic(null);return;}
                Label b = new Label(v);
                b.setStyle("-fx-background-color:"+bgFn.apply(v)+";-fx-text-fill:"+colorFn.apply(v)+
                    ";-fx-background-radius:6;-fx-padding:2 9;-fx-font-size:11px;-fx-font-weight:bold;");
                setGraphic(b);
            }
        };
    }

    private <T> javafx.util.Callback<TableColumn<T,String>, TableCell<T,String>> badgeCell(
            java.util.function.Function<String,String> colorFn,
            java.util.function.Function<String,String> bgFn) {
        return col -> badgeCellInstance(colorFn, bgFn);
    }

    private Button navBtn(String icon, String label) {
        Button btn = new Button(icon + "  " + label);
        btn.getStyleClass().add("nav-btn"); btn.setMaxWidth(Double.MAX_VALUE);
        return btn;
    }

    private void setActive(Button[] btns, int i) {
        for (Button b : btns) b.getStyleClass().remove("nav-btn-active");
        btns[i].getStyleClass().add("nav-btn-active");
    }

    private void setTitle(String t) {
        if (titleLabel != null) titleLabel.setText(t);
    }

    private void setContent(javafx.scene.Node node) {
        contentArea.getChildren().clear(); node.setOpacity(0);
        contentArea.getChildren().add(node);
        FadeTransition _ft = new FadeTransition(Duration.millis(280), node); _ft.setFromValue(0); _ft.setToValue(1); _ft.play(); };
    }


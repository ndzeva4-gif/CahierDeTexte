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
import java.sql.Date;
import java.sql.Time;
import java.util.List;

public class DashboardEnseignant {

    private final Utilisateur user;
    private StackPane contentArea;
    private Stage stage;
    private Label titleLabel;

    private final SeanceDAO       seanceDAO  = new SeanceDAO();
    private final CoursDAO        coursDAO   = new CoursDAO();
    private final ClasseDAO       classeDAO  = new ClasseDAO();
    private final NotificationDAO notifDAO   = new NotificationDAO();
    private final PresenceDAO     presenceDAO= new PresenceDAO();

    public DashboardEnseignant(Utilisateur user) { this.user = user; }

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
        stage.setTitle("EduTrack Pro — Enseignant : " + user.getNomComplet());
        stage.setScene(scene);
        stage.show();
        FadeTransition _ft450 = new FadeTransition(Duration.millis(450), root); _ft450.setFromValue(0); _ft450.setToValue(1); _ft450.play();
    }

    private VBox buildSidebar() {
        VBox sb = new VBox(0); sb.setMinWidth(240); sb.setMaxWidth(240);
        sb.setStyle("-fx-background-color:#141825;-fx-border-color:transparent #1e2a3a transparent transparent;-fx-border-width:0 1 0 0;");
        Region accent = new Region(); accent.setMinHeight(2); accent.setMaxHeight(2);
        accent.setStyle("-fx-background-color:linear-gradient(to right,transparent,#f59e0b,#fbbf24,transparent);");
        HBox logo = new HBox(11); logo.setAlignment(Pos.CENTER_LEFT);
        logo.setPadding(new Insets(18,16,16,16));
        logo.setStyle("-fx-border-color:transparent transparent #1e2a3a transparent;-fx-border-width:0 0 1 0;");
        StackPane lb = new StackPane();
        Rectangle lr = new Rectangle(40,40); lr.setArcWidth(12); lr.setArcHeight(12);
        lr.setFill(new LinearGradient(0,0,1,1,true,CycleMethod.NO_CYCLE,new Stop(0,Color.web("#f59e0b")),new Stop(1,Color.web("#d97706"))));
        lr.setEffect(new DropShadow(14,Color.web("#f59e0b",0.35)));
        Label li = new Label("📖"); li.setStyle("-fx-font-size:18px;");
        lb.getChildren().addAll(lr,li);
        VBox lt = new VBox(2);
        Label ln = new Label("EduTrack Pro"); ln.setStyle("-fx-font-size:15px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");
        Label ls = new Label("ENSEIGNANT"); ls.setStyle("-fx-font-size:8px;-fx-text-fill:#3d4a6b;-fx-font-weight:bold;");
        lt.getChildren().addAll(ln,ls); logo.getChildren().addAll(lb,lt);

        VBox nav = new VBox(2); nav.setPadding(new Insets(14,10,0,10));
        Label nl = new Label("NAVIGATION"); nl.setStyle("-fx-font-size:9px;-fx-text-fill:#3d4a6b;-fx-padding:0 10 6 10;-fx-font-weight:bold;");
        Button[] btns = {
            navBtn("🏠","Tableau de bord"),
            navBtn("🏛","Mes classes"),
            navBtn("📚","Mes cours"),
            navBtn("📅","Mes séances"),
            navBtn("🔔","Notifications")
        };
        btns[0].getStyleClass().add("nav-btn-active");
        btns[0].setOnAction(e -> { setActive(btns,0); setTitle("Tableau de bord"); showHome(); });
        btns[1].setOnAction(e -> { setActive(btns,1); setTitle("Mes classes"); showClasses(); });
        btns[2].setOnAction(e -> { setActive(btns,2); setTitle("Mes cours"); showCours(); });
        btns[3].setOnAction(e -> { setActive(btns,3); setTitle("Mes séances"); showSeances(); });
        btns[4].setOnAction(e -> { setActive(btns,4); setTitle("Notifications"); showNotifications(); });
        nav.getChildren().add(nl);
        for (Button b : btns) nav.getChildren().add(b);
        VBox.setVgrow(nav, Priority.ALWAYS);
        sb.getChildren().addAll(accent, logo, nav,
            new Region() {{ VBox.setVgrow(this, Priority.ALWAYS); }}, buildFooter());
        return sb;
    }

    private HBox buildTopbar() {
        HBox bar = new HBox(); bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(0,24,0,24)); bar.setMinHeight(58); bar.setMaxHeight(58);
        bar.setStyle("-fx-background-color:#0f1220;-fx-border-color:transparent transparent #1e2a3a transparent;-fx-border-width:0 0 1 0;");
        VBox tb = new VBox(2);
        titleLabel = new Label("Tableau de bord");
        titleLabel.setStyle("-fx-font-size:20px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");
        Label sub = new Label("Enseignant — " + user.getNomComplet());
        sub.setStyle("-fx-font-size:11px;-fx-text-fill:#3d4a6b;");
        tb.getChildren().addAll(titleLabel, sub);
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        int nb = notifDAO.countNonLues(user.getId());
        Button notifBtn = new Button("🔔" + (nb > 0 ? "  (" + nb + ")" : ""));
        notifBtn.getStyleClass().add("btn-ghost");
        notifBtn.setOnAction(e -> showNotifications());
        Button addBtn = new Button("＋  Nouvelle séance"); addBtn.getStyleClass().add("btn-primary");
        addBtn.setOnAction(e -> showClasses()); // choisir classe d'abord
        bar.getChildren().addAll(tb, sp, notifBtn, addBtn);
        return bar;
    }

    // HOME
    private void showHome() {
        VBox view = new VBox(20); view.setPadding(new Insets(24));
        Label w = new Label("Bonjour, " + user.getNomComplet() + " 👋");
        w.setStyle("-fx-font-size:24px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");
        Label s = new Label("Gérez vos séances et suivez vos cours.");
        s.setStyle("-fx-font-size:13px;-fx-text-fill:#8892b0;");
        HBox cards = new HBox(14);
        cards.getChildren().addAll(
            quickCard("🏛","Mes classes","Choisir une classe pour saisir une séance", () -> showClasses()),
            quickCard("📚","Mes cours","Volume horaire et avancement", () -> showCours()),
            quickCard("📅","Mes séances","Historique et suivi", () -> showSeances()),
            quickCard("🔔","Notifications","Alertes et messages", () -> showNotifications())
        );
        view.getChildren().addAll(w, s, cards);
        setContent(view);
    }

    // MES CLASSES — point d'entrée pour saisir une séance
    private void showClasses() {
        VBox view = new VBox(16); view.setPadding(new Insets(24));
        Label title = new Label("🏛  Mes classes");
        title.setStyle("-fx-font-size:20px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");
        Label hint = new Label("Cliquez sur une classe pour saisir une séance.");
        hint.setStyle("-fx-text-fill:#8892b0;-fx-font-size:13px;");

        FlowPane grid = new FlowPane(14, 14);
        grid.setPrefWrapLength(900);

        new Thread(() -> {
            List<Classe> classes = classeDAO.getByEnseignant(user.getId());
            Platform.runLater(() -> {
                if (classes.isEmpty()) {
                    grid.getChildren().add(new Label("Aucune classe assignée.") {{
                        setStyle("-fx-text-fill:#8892b0;");
                    }});
                    return;
                }
                for (Classe cl : classes) {
                    VBox card = new VBox(10); card.setPadding(new Insets(20,22,20,22));
                    card.setPrefWidth(220);
                    card.setStyle("-fx-background-color:#141825;-fx-background-radius:16;-fx-border-color:rgba(255,255,255,0.07);-fx-border-radius:16;-fx-border-width:1;-fx-cursor:hand;");
                    Label ic = new Label("🏛"); ic.setStyle("-fx-font-size:28px;");
                    Label nm = new Label(cl.getNomClasse()); nm.setStyle("-fx-font-size:15px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;"); nm.setWrapText(true);
                    Label nv = new Label(cl.getNiveau() + (cl.getFiliere()!=null?" · "+cl.getFiliere():""));
                    nv.setStyle("-fx-font-size:11px;-fx-text-fill:#8892b0;");
                    Label eff = new Label("👥 " + cl.getEffectif() + " étudiants");
                    eff.setStyle("-fx-font-size:11px;-fx-text-fill:#3d4a6b;");
                    Button btn = new Button("📝  Saisir séance"); btn.getStyleClass().add("btn-primary"); btn.setMaxWidth(Double.MAX_VALUE);
                    btn.setOnAction(e -> showFormSeance(null, cl));
                    card.getChildren().addAll(ic, nm, nv, eff, btn);
                    card.setOnMouseEntered(e -> card.setStyle("-fx-background-color:#1c2236;-fx-background-radius:16;-fx-border-color:rgba(245,158,11,0.25);-fx-border-radius:16;-fx-border-width:1;-fx-cursor:hand;"));
                    card.setOnMouseExited(e -> card.setStyle("-fx-background-color:#141825;-fx-background-radius:16;-fx-border-color:rgba(255,255,255,0.07);-fx-border-radius:16;-fx-border-width:1;-fx-cursor:hand;"));
                    grid.getChildren().add(card);
                }
            });
        }).start();

        view.getChildren().addAll(title, hint, grid);
        setContent(view);
    }

    // MES COURS avec heures restantes
    private void showCours() {
        VBox view = new VBox(14); view.setPadding(new Insets(24));
        Label title = new Label("📚  Mes cours");
        title.setStyle("-fx-font-size:20px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");

        VBox courseList = new VBox(12);
        view.getChildren().addAll(title, courseList);
        setContent(view);

        new Thread(() -> {
            List<Cours> cours = coursDAO.getCoursByEnseignant(user.getId());
            Platform.runLater(() -> {
                if (cours.isEmpty()) {
                    courseList.getChildren().add(new Label("Aucun cours assigné.") {{
                        setStyle("-fx-text-fill:#8892b0;");
                    }});
                    return;
                }
                for (Cours c : cours) {
                    double real = seanceDAO.getHeuresRealisees(c.getIdCours());
                    double prev = c.getVolumeHoraire();
                    double rest = prev - real;
                    double pct  = prev > 0 ? real / prev : 0;
                    Classe cl   = classeDAO.getById(c.getClasseId());

                    VBox card = new VBox(10); card.setPadding(new Insets(18,20,18,20));
                    card.setStyle("-fx-background-color:#141825;-fx-background-radius:16;-fx-border-color:rgba(255,255,255,0.07);-fx-border-radius:16;-fx-border-width:1;");

                    HBox top = new HBox(12); top.setAlignment(Pos.CENTER_LEFT);
                    Label nm = new Label(c.getNomCours()); nm.setStyle("-fx-font-size:15px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");
                    Region sp2 = new Region(); HBox.setHgrow(sp2, Priority.ALWAYS);
                    Label clLabel = new Label(cl != null ? cl.getNomClasse() : "?");
                    clLabel.setStyle("-fx-background-color:rgba(245,158,11,0.12);-fx-text-fill:#f59e0b;-fx-background-radius:6;-fx-padding:3 10;-fx-font-size:11px;");
                    top.getChildren().addAll(nm, sp2, clLabel);

                    HBox hrs = new HBox(20);
                    Label h1 = new Label("📅 Prévu : " + (int)prev + "h"); h1.setStyle("-fx-text-fill:#8892b0;-fx-font-size:12px;");
                    Label h2 = new Label("✅ Réalisé : " + String.format("%.1f",real) + "h"); h2.setStyle("-fx-text-fill:#10b981;-fx-font-size:12px;");
                    Label h3 = new Label("⏳ Restant : " + String.format("%.1f",rest) + "h");
                    h3.setStyle("-fx-text-fill:" + (rest < 5 ? "#ef4444" : "#f59e0b") + ";-fx-font-size:12px;-fx-font-weight:bold;");
                    hrs.getChildren().addAll(h1, h2, h3);

                    ProgressBar bar = new ProgressBar(Math.min(pct, 1.0));
                    bar.setMaxWidth(Double.MAX_VALUE); bar.setPrefHeight(8);
                    bar.setStyle("-fx-accent:" + (pct >= 1.0 ? "#10b981" : "#f59e0b") + ";");

                    Button saisirBtn = new Button("📝  Saisir une séance"); saisirBtn.getStyleClass().add("btn-primary");
                    saisirBtn.setOnAction(e -> showFormSeance(null, cl));

                    card.getChildren().addAll(top, hrs, bar, saisirBtn);
                    courseList.getChildren().add(card);
                }
            });
        }).start();
    }

    // MES SÉANCES — historique
    private void showSeances() {
        VBox view = new VBox(14); view.setPadding(new Insets(24));
        HBox toolbar = new HBox(10); toolbar.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("📅  Mes séances");
        title.setStyle("-fx-font-size:20px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");
        toolbar.getChildren().add(title);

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

        // Actions (modifier/supprimer seulement EN_ATTENTE)
        HBox actRow = new HBox(10);
        Button editBtn = new Button("✏️  Modifier"); editBtn.getStyleClass().add("btn-primary"); editBtn.setDisable(true);
        Button delBtn  = new Button("🗑  Supprimer"); delBtn.getStyleClass().add("btn-danger"); delBtn.setDisable(true);
        actRow.getChildren().addAll(editBtn, delBtn);

        table.getSelectionModel().selectedItemProperty().addListener((obs,old,sel) -> {
            boolean enAttente = sel != null && "EN_ATTENTE".equals(sel.getStatutValidation());
            editBtn.setDisable(!enAttente); delBtn.setDisable(!enAttente);
        });

        editBtn.setOnAction(e -> {
            Seance sel = table.getSelectionModel().getSelectedItem();
            if (sel != null) {
                Cours c = coursDAO.getById(sel.getCoursId());
                Classe cl = c != null ? classeDAO.getById(c.getClasseId()) : null;
                showFormSeance(sel, cl);
            }
        });
        delBtn.setOnAction(e -> {
            Seance sel = table.getSelectionModel().getSelectedItem();
            if (sel != null) {
                Alert a = new Alert(Alert.AlertType.CONFIRMATION,"Supprimer cette séance ?",ButtonType.YES,ButtonType.NO);
                a.showAndWait().ifPresent(r -> {
                    if(r==ButtonType.YES){ seanceDAO.delete(sel.getIdSeance()); loadSeances(data); }
                });
            }
        });

        view.getChildren().addAll(toolbar, actRow, wrapTable(table));
        setContent(view);
        loadSeances(data);
    }

    private void loadSeances(ObservableList<Seance> data) {
        new Thread(() -> {
            List<Seance> list = seanceDAO.getSeancesByEnseignant(user.getId());
            Platform.runLater(() -> data.setAll(list));
        }).start();
    }

    // FORMULAIRE SÉANCE
    private void showFormSeance(Seance existing, Classe preselClasse) {
        Stage modal = new Stage();
        modal.initModality(Modality.APPLICATION_MODAL); modal.initOwner(stage);
        modal.setTitle(existing == null ? "Nouvelle séance" : "Modifier la séance");

        ScrollPane scrollPane = new ScrollPane();
        VBox root = new VBox(14); root.setPadding(new Insets(26));
        root.setStyle("-fx-background-color:#141825;"); root.setPrefWidth(520);
        scrollPane.setContent(root); scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color:#141825;-fx-border-color:transparent;");

        Label title = new Label(existing==null ? "📝  Nouvelle séance" : "✏️  Modifier la séance");
        title.setStyle("-fx-font-size:17px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");

        // Classe (si pas présélectionnée)
        Label clsLbl = new Label("CLASSE"); clsLbl.setStyle("-fx-font-size:10px;-fx-font-weight:bold;-fx-text-fill:#8892b0;");
        ComboBox<Classe> clsBox = new ComboBox<>();
        clsBox.setMaxWidth(Double.MAX_VALUE); clsBox.setPromptText("Choisir une classe...");
        clsBox.getItems().addAll(classeDAO.getByEnseignant(user.getId()));
        if (preselClasse != null) clsBox.setValue(preselClasse);

        // Cours (filtre sur classe)
        Label crsLbl = new Label("COURS"); crsLbl.setStyle("-fx-font-size:10px;-fx-font-weight:bold;-fx-text-fill:#8892b0;");
        ComboBox<Cours> crsBox = new ComboBox<>();
        crsBox.setMaxWidth(Double.MAX_VALUE); crsBox.setPromptText("Choisir un cours...");

        // Remplir les cours quand la classe change
        Runnable updateCours = () -> {
            crsBox.getItems().clear();
            Classe cl = clsBox.getValue();
            if (cl != null) {
                coursDAO.getCoursByEnseignant(user.getId()).stream()
                    .filter(c -> c.getClasseId() == cl.getIdClasse())
                    .forEach(crsBox.getItems()::add);
            }
            if (existing != null) {
                crsBox.getItems().stream()
                    .filter(c -> c.getIdCours() == existing.getCoursId())
                    .findFirst().ifPresent(crsBox::setValue);
            }
        };
        clsBox.setOnAction(e -> updateCours.run());
        updateCours.run();

        TextField salleF     = formField("SALLE", existing!=null&&existing.getSalle()!=null?existing.getSalle():"");
        DatePicker datePicker = new DatePicker();
        if (existing!=null&&existing.getDateSeance()!=null) datePicker.setValue(existing.getDateSeance().toLocalDate());
        TextField heureF   = formField("HEURE DÉBUT (HH:MM)", existing!=null&&existing.getHeureDebut()!=null?existing.getHeureDebut().toString().substring(0,5):"");
        TextField dureeF   = formField("DURÉE (minutes)", existing!=null?String.valueOf(existing.getDureeMinutes()):"");
        TextField chapF    = formField("CHAPITRE / TITRE", existing!=null&&existing.getChapitre()!=null?existing.getChapitre():"");
        TextArea  contenuF = textArea("CONTENU DU COURS", existing!=null&&existing.getContenu()!=null?existing.getContenu():"");
        TextArea  objF     = textArea("OBJECTIFS PÉDAGOGIQUES", existing!=null&&existing.getObjectifs()!=null?existing.getObjectifs():"");
        TextArea  obsF     = textArea("OBSERVATIONS", existing!=null&&existing.getObservations()!=null?existing.getObservations():"");
        TextArea  travF    = textArea("TRAVAUX DONNÉS", existing!=null&&existing.getTravauxDonnes()!=null?existing.getTravauxDonnes():"");

        Label errLbl = new Label(); errLbl.setStyle("-fx-text-fill:#ef4444;-fx-font-size:12px;");

        HBox btns = new HBox(12); btns.setAlignment(Pos.CENTER_RIGHT);
        Button cancel = new Button("Annuler"); cancel.getStyleClass().add("btn-ghost");
        cancel.setOnAction(e -> modal.close());
        Button save = new Button(existing==null?"＋  Soumettre":"✔  Mettre à jour");
        save.getStyleClass().add("btn-primary");

        save.setOnAction(e -> {
            if (crsBox.getValue()==null||datePicker.getValue()==null||heureF.getText().isEmpty()||dureeF.getText().isEmpty()) {
                errLbl.setText("⚠  Cours, date, heure et durée sont obligatoires."); return;
            }
            try {
                Seance s = existing != null ? existing : new Seance();
                s.setCoursId(crsBox.getValue().getIdCours());
                s.setSalle(salleF.getText().trim());
                s.setDateSeance(Date.valueOf(datePicker.getValue()));
                s.setHeureDebut(Time.valueOf(heureF.getText().trim() + ":00"));
                s.setDureeMinutes(Integer.parseInt(dureeF.getText().trim()));
                s.setChapitre(chapF.getText().trim());
                s.setContenu(contenuF.getText().trim());
                s.setObjectifs(objF.getText().trim());
                s.setObservations(obsF.getText().trim());
                s.setTravauxDonnes(travF.getText().trim());

                if (existing == null) {
                    seanceDAO.insert(s);
                    // Notifier le responsable de la classe
                    int classeId = crsBox.getValue().getClasseId();
                    new UtilisateurDAO().getByRole("RESPONSABLE_CLASSE").stream()
                        .filter(u -> u.getClasseId() == classeId)
                        .findFirst().ifPresent(resp ->
                            notifDAO.notifierNouvelleSeance(resp.getId(), user.getId(), 0,
                                crsBox.getValue().getNomCours(), salleF.getText().trim())
                        );
                } else {
                    seanceDAO.update(s);
                }
                modal.close();
                showSeances();
            } catch (Exception ex) {
                errLbl.setText("⚠  Format invalide. Vérifiez l'heure (HH:MM) et la durée (nombre entier)."); ex.printStackTrace();
            }
        });

        btns.getChildren().addAll(cancel, save);
        root.getChildren().addAll(title, clsLbl, clsBox, crsLbl, crsBox,
            salleF, datePicker, heureF, dureeF, chapF, contenuF, objF, obsF, travF, errLbl, btns);
        modal.setScene(new Scene(scrollPane, 540, 650));
        modal.showAndWait();
    }

    // NOTIFICATIONS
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
                if (list.isEmpty()) {
                    Label _noNotif = new Label("Aucune notification."); _noNotif.setStyle("-fx-text-fill:#8892b0;"); notifList.getChildren().add(_noNotif);
                    return;
                }
                for (model.Notification n : list) {
                    HBox card = new HBox(14); card.setAlignment(Pos.CENTER_LEFT);
                    card.setPadding(new Insets(14,16,14,16));
                    String bg = "NON_LUE".equals(n.getEtat()) ? "#1c2236" : "#141825";
                    card.setStyle("-fx-background-color:"+bg+";-fx-background-radius:12;-fx-border-color:rgba(255,255,255,0.07);-fx-border-radius:12;-fx-border-width:1;");
                    String icon = switch(n.getTypeNotif()!=null?n.getTypeNotif():"GENERAL") {
                        case "VALIDATION" -> "✅"; case "REJET" -> "❌";
                        case "ASSIGNATION" -> "📚"; case "PRESENCE" -> "📋"; default -> "🔔";
                    };
                    Label ic = new Label(icon); ic.setStyle("-fx-font-size:18px;");
                    VBox txt = new VBox(3); HBox.setHgrow(txt,Priority.ALWAYS);
                    Label msg = new Label(n.getMessage()); msg.setStyle("-fx-text-fill:#f0f2fa;-fx-font-size:13px;"); msg.setWrapText(true);
                    Label date = new Label(n.getDateEnvoi()!=null?n.getDateEnvoi().toString():"");
                    date.setStyle("-fx-text-fill:#3d4a6b;-fx-font-size:10px;");
                    txt.getChildren().addAll(msg,date);
                    card.getChildren().addAll(ic,txt);
                    if ("NON_LUE".equals(n.getEtat())) {
                        Label badge = new Label("NEW");
                        badge.setStyle("-fx-background-color:rgba(245,158,11,0.15);-fx-text-fill:#f59e0b;-fx-background-radius:6;-fx-padding:2 8;-fx-font-size:10px;-fx-font-weight:bold;");
                        card.getChildren().add(badge);
                    }
                    card.setOnMouseClicked(e -> { notifDAO.marquerLue(n.getIdNotification()); showNotifications(); });
                    notifList.getChildren().add(card);
                }
                markAllBtn.setOnAction(e -> { notifDAO.marquerToutesLues(user.getId()); showNotifications(); });
            });
        }).start();
    }

    // =========================================================
    //  HELPERS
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
        Label ur = new Label("Enseignant"); ur.setStyle("-fx-font-size:10px;-fx-text-fill:#8892b0;");
        ui.getChildren().addAll(un,ur); uc.getChildren().addAll(av,ui);
        Button logout = new Button("🚪  Déconnexion"); logout.setMaxWidth(Double.MAX_VALUE);
        logout.getStyleClass().add("btn-ghost");
        logout.setOnAction(e -> new LoginView().show(stage));
        footer.getChildren().addAll(uc, logout);
        return footer;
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
        TextField f = new TextField(value);
        f.setPromptText(prompt);
        f.setStyle(
            "-fx-control-inner-background: #1c2236;" +
            "-fx-background-color: #1c2236;" +
            "-fx-text-fill: #f0f2fa;" +
            "-fx-highlight-fill: #f59e0b;" +
            "-fx-prompt-text-fill: #3d4a6b;" +
            "-fx-border-color: rgba(255,255,255,0.1);" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 10;" +
            "-fx-font-size: 13px;"
        );
        return f;
    }

    private TextArea textArea(String prompt, String value) {
        TextArea ta = new TextArea(value);
        ta.setPromptText(prompt);
        ta.setPrefRowCount(3);
        ta.setWrapText(true);
        // Style complet incluant les sous-composants internes de TextArea
        ta.setStyle(
            "-fx-control-inner-background: #1c2236;" +
            "-fx-background-color: #1c2236;" +
            "-fx-text-fill: #f0f2fa;" +
            "-fx-highlight-fill: #f59e0b;" +
            "-fx-highlight-text-fill: #1a0a00;" +
            "-fx-border-color: rgba(255,255,255,0.1);" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;" +
            "-fx-font-size: 13px;"
        );
        return ta;
    }

    private VBox wrapTable(TableView<?> table) {
        VBox card = new VBox(0, table);
        card.setStyle("-fx-background-color:#141825;-fx-background-radius:16;-fx-border-color:rgba(255,255,255,0.07);-fx-border-radius:16;-fx-border-width:1;");
        VBox.setVgrow(table, Priority.ALWAYS); VBox.setVgrow(card, Priority.ALWAYS);
        return card;
    }

    @SuppressWarnings("unchecked")
    private <T,V> TableColumn<T,V> col(String h, String p) {
        TableColumn<T,V> c = new TableColumn<>(h);
        c.setCellValueFactory(new PropertyValueFactory<>(p)); return c;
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

    private <T> javafx.util.Callback<TableColumn<T,String>,TableCell<T,String>> badgeCell(
            java.util.function.Function<String,String> colorFn,
            java.util.function.Function<String,String> bgFn) {
        return col -> badgeCellInstance(colorFn, bgFn);
    }

    private Button navBtn(String icon, String label) {
        Button btn = new Button(icon+"  "+label);
        btn.getStyleClass().add("nav-btn"); btn.setMaxWidth(Double.MAX_VALUE); return btn;
    }
    private void setActive(Button[] btns, int i) {
        for (Button b : btns) b.getStyleClass().remove("nav-btn-active");
        btns[i].getStyleClass().add("nav-btn-active");
    }
    private void setTitle(String t) { if (titleLabel!=null) titleLabel.setText(t); }
    private void setContent(javafx.scene.Node node) {
        contentArea.getChildren().clear(); node.setOpacity(0); contentArea.getChildren().add(node);
        FadeTransition _ft280 = new FadeTransition(Duration.millis(280), node); _ft280.setFromValue(0); _ft280.setToValue(1); _ft280.play();
    }}

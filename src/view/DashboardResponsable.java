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

public class DashboardResponsable {

    private final Utilisateur user;
    private StackPane contentArea;
    private Stage stage;
    private Label titleLabel;

    private final SeanceDAO      seanceDAO   = new SeanceDAO();
    private final CoursDAO       coursDAO    = new CoursDAO();
    private final ClasseDAO      classeDAO   = new ClasseDAO();
    private final NotificationDAO notifDAO   = new NotificationDAO();
    private final CommentaireDAO commentDAO  = new CommentaireDAO();
    private final PresenceDAO    presenceDAO = new PresenceDAO();
    private final EtudiantDAO    etudiantDAO = new EtudiantDAO();
    private final UtilisateurDAO userDAO     = new UtilisateurDAO();

    public DashboardResponsable(Utilisateur user) { this.user = user; }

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
        stage.setTitle("EduTrack Pro — Responsable : " + user.getNomComplet());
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
        Label ls = new Label("RESPONSABLE DE CLASSE"); ls.setStyle("-fx-font-size:8px;-fx-text-fill:#3d4a6b;-fx-font-weight:bold;");
        lt.getChildren().addAll(ln,ls); logo.getChildren().addAll(lb,lt);

        VBox nav = new VBox(2); nav.setPadding(new Insets(14,10,0,10));
        Label nl = new Label("NAVIGATION"); nl.setStyle("-fx-font-size:9px;-fx-text-fill:#3d4a6b;-fx-padding:0 10 6 10;-fx-font-weight:bold;");
        Button[] btns = {
            navBtn("🏠","Tableau de bord"),
            navBtn("📖","Cahier de Texte"),
            navBtn("✅","Validation"),
            navBtn("📋","Présences"),
            navBtn("📊","Avancement"),
            navBtn("🔔","Notifications")
        };
        btns[0].getStyleClass().add("nav-btn-active");
        btns[0].setOnAction(e -> { setActive(btns,0); setTitle("Tableau de bord"); showHome(); });
        btns[1].setOnAction(e -> { setActive(btns,1); setTitle("Cahier de Texte"); showCahierDeTexte(); });
        btns[2].setOnAction(e -> { setActive(btns,2); setTitle("Validation"); showValidation(); });
        btns[3].setOnAction(e -> { setActive(btns,3); setTitle("Présences"); showPresences(); });
        btns[4].setOnAction(e -> { setActive(btns,4); setTitle("Avancement"); showAvancement(); });
        btns[5].setOnAction(e -> { setActive(btns,5); setTitle("Notifications"); showNotifications(); });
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
        Classe cl = classeDAO.getById(user.getClasseId());
        String nomCl = cl != null ? cl.getNomClasse() : "N/A";
        Label sub = new Label("Responsable — " + user.getNomComplet() + " | Classe : " + nomCl);
        sub.setStyle("-fx-font-size:11px;-fx-text-fill:#3d4a6b;");
        tb.getChildren().addAll(titleLabel, sub);
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        int nb = notifDAO.countNonLues(user.getId());
        Button notifBtn = new Button("🔔" + (nb>0?"  ("+nb+")":""));
        notifBtn.getStyleClass().add("btn-ghost");
        notifBtn.setOnAction(e -> showNotifications());
        bar.getChildren().addAll(tb, sp, notifBtn);
        return bar;
    }

    private void showHome() {
        VBox view = new VBox(20); view.setPadding(new Insets(24));
        Label w = new Label("Bonjour, " + user.getNomComplet() + " 👋");
        w.setStyle("-fx-font-size:24px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");
        Classe cl = classeDAO.getById(user.getClasseId());
        Label s = new Label("Responsable de la classe : " + (cl!=null?cl.getNomClasse():"N/A"));
        s.setStyle("-fx-font-size:13px;-fx-text-fill:#8892b0;");

        HBox cards = new HBox(14);
        cards.getChildren().addAll(
            quickCard("📖","Cahier de Texte","Consulter toutes les séances", () -> showCahierDeTexte()),
            quickCard("✅","Valider séances","Valider ou rejeter le contenu", () -> showValidation()),
            quickCard("📋","Feuilles présence","Gérer les présences étudiants", () -> showPresences()),
            quickCard("📊","Avancement","Progression du programme", () -> showAvancement())
        );

        // Stats rapides
        HBox stats = new HBox(14);
        VBox[] sc = {
            statCard("📅","Séances","...","stat-val-gold"),
            statCard("✅","Validées","...","stat-val-amber"),
            statCard("⏳","En attente","...","stat-val-warm"),
            statCard("🔔","Notifs","...","stat-val-rust")
        };
        for (VBox c2 : sc) { stats.getChildren().add(c2); HBox.setHgrow(c2,Priority.ALWAYS); }

        view.getChildren().addAll(w, s, stats, cards);
        setContent(view);

        new Thread(() -> {
            List<Seance> seances = seanceDAO.getSeancesByClasse(user.getClasseId());
            long val = seances.stream().filter(s2 -> "VALIDE".equals(s2.getStatutValidation())).count();
            long att = seances.stream().filter(s2 -> "EN_ATTENTE".equals(s2.getStatutValidation())).count();
            int nb = notifDAO.countNonLues(user.getId());
            Platform.runLater(() -> {
                ((Label)sc[0].getChildren().get(1)).setText(String.valueOf(seances.size()));
                ((Label)sc[1].getChildren().get(1)).setText(String.valueOf(val));
                ((Label)sc[2].getChildren().get(1)).setText(String.valueOf(att));
                ((Label)sc[3].getChildren().get(1)).setText(String.valueOf(nb));
            });
        }).start();
    }

    // CAHIER DE TEXTE — lecture seule
    private void showCahierDeTexte() {
        VBox view = new VBox(14); view.setPadding(new Insets(24));
        Label title = new Label("📖  Cahier de Texte");
        title.setStyle("-fx-font-size:20px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");

        TableView<Seance> table = buildSeanceTable(true);
        ObservableList<Seance> data = FXCollections.observableArrayList();
        table.setItems(data);

        view.getChildren().addAll(title, wrapTable(table));
        setContent(view);

        new Thread(() -> {
            List<Seance> list = seanceDAO.getSeancesByClasse(user.getClasseId());
            Platform.runLater(() -> data.setAll(list));
        }).start();
    }

    // VALIDATION — valider ou rejeter
    private void showValidation() {
        VBox view = new VBox(14); view.setPadding(new Insets(24));
        Label title = new Label("✅  Validation des séances");
        title.setStyle("-fx-font-size:20px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");
        Label hint = new Label("Seules les séances EN_ATTENTE peuvent être validées ou rejetées.");
        hint.setStyle("-fx-text-fill:#8892b0;-fx-font-size:12px;");

        TableView<Seance> table = buildSeanceTable(false);
        ObservableList<Seance> data = FXCollections.observableArrayList();
        table.setItems(data);

        HBox actRow = new HBox(12);
        Button valBtn = new Button("✅  Valider"); valBtn.getStyleClass().add("btn-primary"); valBtn.setDisable(true);
        Button rejBtn = new Button("❌  Rejeter"); rejBtn.getStyleClass().add("btn-danger"); rejBtn.setDisable(true);
        actRow.getChildren().addAll(valBtn, rejBtn);

        table.getSelectionModel().selectedItemProperty().addListener((obs,old,sel) -> {
            boolean ok = sel != null && "EN_ATTENTE".equals(sel.getStatutValidation());
            valBtn.setDisable(!ok); rejBtn.setDisable(!ok);
        });

        valBtn.setOnAction(e -> {
            Seance sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) return;
            seanceDAO.valider(sel.getIdSeance());
            // Notifier l'enseignant
            Cours c = coursDAO.getById(sel.getCoursId());
            if (c != null) {
                notifDAO.notifierValidation(c.getEnseignantId(), user.getId(), sel.getIdSeance(), c.getNomCours());
                // Notifier le chef de département
                userDAO.getByRole("CHEF_DEPARTEMENT").forEach(chef ->
                    notifDAO.notifierChefSeanceValidee(chef.getId(), user.getId(), sel.getIdSeance(),
                        c.getNomCours(),
                        userDAO.findById(c.getEnseignantId()) != null ? userDAO.findById(c.getEnseignantId()).getNomComplet() : "N/A",
                        sel.getSalle(),
                        sel.getDateSeance() != null ? sel.getDateSeance().toString() : "N/A",
                        sel.getDureeMinutes())
                );
            }
            loadSeancesEnAttente(data);
        });

        rejBtn.setOnAction(e -> {
            Seance sel = table.getSelectionModel().getSelectedItem();
            if (sel != null) showDialogRejet(sel, data);
        });

        view.getChildren().addAll(title, hint, actRow, wrapTable(table));
        setContent(view);
        loadSeancesEnAttente(data);
    }

    private void loadSeancesEnAttente(ObservableList<Seance> data) {
        new Thread(() -> {
            List<Seance> list = seanceDAO.getSeancesEnAttenteByClasse(user.getClasseId());
            Platform.runLater(() -> data.setAll(list));
        }).start();
    }

    private void showDialogRejet(Seance seance, ObservableList<Seance> data) {
        Stage modal = new Stage();
        modal.initModality(Modality.APPLICATION_MODAL); modal.initOwner(stage);
        modal.setTitle("Motif du rejet");

        VBox root = new VBox(14); root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color:#141825;"); root.setPrefWidth(420);

        Label title = new Label("❌  Motif du rejet");
        title.setStyle("-fx-font-size:16px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");
        Label sub = new Label("Ce commentaire sera visible par l'enseignant.");
        sub.setStyle("-fx-text-fill:#8892b0;-fx-font-size:12px;");

        TextArea ta = new TextArea(); ta.setPromptText("Expliquez la raison du rejet...");
        ta.setPrefRowCount(4);
        ta.setStyle("-fx-background-color:#1c2236;-fx-text-fill:#f0f2fa;-fx-border-color:rgba(255,255,255,0.1);-fx-border-radius:8;-fx-background-radius:8;");

        HBox btns = new HBox(12); btns.setAlignment(Pos.CENTER_RIGHT);
        Button cancel = new Button("Annuler"); cancel.getStyleClass().add("btn-ghost");
        cancel.setOnAction(e -> modal.close());
        Button confirm = new Button("❌  Confirmer le rejet"); confirm.getStyleClass().add("btn-danger");
        confirm.setOnAction(e -> {
            seanceDAO.rejeter(seance.getIdSeance());
            if (!ta.getText().trim().isEmpty())
                commentDAO.insert(seance.getIdSeance(), user.getId(), ta.getText().trim(), "REJET");
            // Notifier l'enseignant
            Cours c = coursDAO.getById(seance.getCoursId());
            if (c != null)
                notifDAO.notifierRejet(c.getEnseignantId(), user.getId(), seance.getIdSeance(), c.getNomCours());
            modal.close();
            loadSeancesEnAttente(data);
        });
        btns.getChildren().addAll(cancel, confirm);
        root.getChildren().addAll(title, sub, ta, btns);
        modal.setScene(new Scene(root)); modal.showAndWait();
    }

    // PRÉSENCES
    private void showPresences() {
        VBox view = new VBox(14); view.setPadding(new Insets(24));
        Label title = new Label("📋  Feuilles de présence");
        title.setStyle("-fx-font-size:20px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");
        Label hint = new Label("Sélectionnez une séance pour saisir les présences.");
        hint.setStyle("-fx-text-fill:#8892b0;-fx-font-size:12px;");

        // Liste des séances validées
        TableView<Seance> seanceTable = new TableView<>();
        seanceTable.setStyle("-fx-background-color:transparent;");
        seanceTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        seanceTable.setPrefHeight(220);
        TableColumn<Seance,String>  c1 = col("DATE","dateSeance");
        TableColumn<Seance,String>  c2 = col("HEURE","heureDebut");
        TableColumn<Seance,String>  c3 = col("CHAPITRE","chapitre");
        TableColumn<Seance,String>  c4 = col("STATUT","statutValidation");
        seanceTable.getColumns().addAll(c1,c2,c3,c4);

        ObservableList<Seance> seanceData = FXCollections.observableArrayList();
        seanceTable.setItems(seanceData);

        Button ouvBtn = new Button("📋  Saisir présences"); ouvBtn.getStyleClass().add("btn-primary"); ouvBtn.setDisable(true);
        seanceTable.getSelectionModel().selectedItemProperty().addListener((obs,old,sel) -> ouvBtn.setDisable(sel==null));
        ouvBtn.setOnAction(e -> {
            Seance sel = seanceTable.getSelectionModel().getSelectedItem();
            if (sel != null) showFormPresence(sel);
        });

        view.getChildren().addAll(title, hint, ouvBtn, wrapTable(seanceTable));
        setContent(view);

        new Thread(() -> {
            List<Seance> list = seanceDAO.getSeancesByClasse(user.getClasseId());
            Platform.runLater(() -> seanceData.setAll(list));
        }).start();
    }

    private void showFormPresence(Seance seance) {
        Stage modal = new Stage();
        modal.initModality(Modality.APPLICATION_MODAL); modal.initOwner(stage);
        modal.setTitle("Présences — " + seance.getDateSeance());
        modal.setWidth(700); modal.setHeight(550);

        VBox root = new VBox(14); root.setPadding(new Insets(22));
        root.setStyle("-fx-background-color:#141825;");

        Label title = new Label("📋  Présences du " + seance.getDateSeance());
        title.setStyle("-fx-font-size:16px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");

        // Initialiser les présences si pas encore fait
        presenceDAO.initialiserPresences(seance.getIdSeance(), user.getClasseId());

        TableView<Presence> table = new TableView<>();
        table.setStyle("-fx-background-color:transparent;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Presence,String> c1 = col("MATRICULE","matricule");
        TableColumn<Presence,String> c2 = col("ÉTUDIANT","nomEtudiant");
        TableColumn<Presence,String> c3 = new TableColumn<>("STATUT");
        c3.setCellValueFactory(new PropertyValueFactory<>("statut"));
        c3.setCellFactory(col -> new TableCell<Presence,String>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v,empty); if(empty||v==null){setGraphic(null);return;}
                ComboBox<String> cb = new ComboBox<>();
                cb.getItems().addAll("PRESENT","ABSENT","RETARD","EXCUSE");
                cb.setValue(v);
                cb.setStyle("-fx-background-color:#1c2236;-fx-text-fill:#f0f2fa;");
                cb.setOnAction(e -> {
                    Presence p = getTableView().getItems().get(getIndex());
                    presenceDAO.updateStatut(seance.getIdSeance(), p.getEtudiantId(), cb.getValue(), p.getObservation());
                    p.setStatut(cb.getValue());
                });
                setGraphic(cb);
            }
        });
        table.getColumns().addAll(c1,c2,c3);

        ObservableList<Presence> data = FXCollections.observableArrayList();
        table.setItems(data);

        HBox btns = new HBox(12); btns.setAlignment(Pos.CENTER_RIGHT);
        Button valBtn = new Button("✅  Valider et notifier l'enseignant"); valBtn.getStyleClass().add("btn-primary");
        boolean dejaValide = presenceDAO.isValideParEnseignant(seance.getIdSeance());
        valBtn.setDisable(dejaValide);
        if (dejaValide) valBtn.setText("✅  Déjà validé");

        valBtn.setOnAction(e -> {
            presenceDAO.validerParEnseignant(seance.getIdSeance());
            // Notifier l'enseignant
            Cours c = coursDAO.getById(seance.getCoursId());
            if (c != null) {
                Classe cl = classeDAO.getById(user.getClasseId());
                notifDAO.notifierPresence(c.getEnseignantId(), user.getId(),
                    seance.getIdSeance(), cl!=null?cl.getNomClasse():"N/A");
            }
            valBtn.setText("✅  Déjà validé"); valBtn.setDisable(true);
        });

        Button close = new Button("Fermer"); close.getStyleClass().add("btn-ghost");
        close.setOnAction(e -> modal.close());
        btns.getChildren().addAll(close, valBtn);

        root.getChildren().addAll(title, table, btns);

        new Thread(() -> {
            List<Presence> list = presenceDAO.getBySeance(seance.getIdSeance());
            Platform.runLater(() -> data.setAll(list));
        }).start();

        modal.setScene(new Scene(root));
        modal.showAndWait();
    }

    // AVANCEMENT DU PROGRAMME
    private void showAvancement() {
        VBox view = new VBox(20); view.setPadding(new Insets(24));
        Label title = new Label("📊  Avancement du programme");
        title.setStyle("-fx-font-size:20px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");
        Label loading = new Label("⏳ Chargement..."); loading.setStyle("-fx-text-fill:#8892b0;");
        view.getChildren().addAll(title, loading);
        setContent(view);

        new Thread(() -> {
            List<Cours> cours = coursDAO.getCoursByClasse(user.getClasseId());
            Platform.runLater(() -> {
                view.getChildren().remove(loading);
                if (cours.isEmpty()) {
                    view.getChildren().add(new Label("Aucun cours pour cette classe.") {{
                        setStyle("-fx-text-fill:#8892b0;");
                    }});
                    return;
                }
                for (Cours c : cours) {
                    double real = seanceDAO.getHeuresRealisees(c.getIdCours());
                    double prev = c.getVolumeHoraire();
                    double pct  = prev > 0 ? real/prev : 0;

                    VBox card = new VBox(10); card.setPadding(new Insets(18,20,18,20));
                    card.setStyle("-fx-background-color:#141825;-fx-background-radius:14;-fx-border-color:rgba(255,255,255,0.07);-fx-border-radius:14;-fx-border-width:1;");

                    Label nm = new Label(c.getNomCours()); nm.setStyle("-fx-font-size:15px;-fx-font-weight:bold;-fx-text-fill:#f0f2fa;");
                    HBox hrs = new HBox(20);
                    Label h1 = new Label("📅 Volume : "+prev+"h"); h1.setStyle("-fx-text-fill:#8892b0;-fx-font-size:12px;");
                    Label h2 = new Label("✅ Réalisé : "+String.format("%.1f",real)+"h"); h2.setStyle("-fx-text-fill:#10b981;-fx-font-size:12px;");
                    Label h3 = new Label("⏳ Restant : "+String.format("%.1f",prev-real)+"h");
                    h3.setStyle("-fx-text-fill:" + (prev-real<5?"#ef4444":"#f59e0b") + ";-fx-font-size:12px;-fx-font-weight:bold;");
                    hrs.getChildren().addAll(h1,h2,h3);

                    Label pctLbl = new Label(String.format("%.0f%% complété", pct*100));
                    pctLbl.setStyle("-fx-font-size:11px;-fx-text-fill:#8892b0;");
                    ProgressBar bar = new ProgressBar(Math.min(pct,1.0));
                    bar.setMaxWidth(Double.MAX_VALUE); bar.setPrefHeight(10);
                    bar.setStyle("-fx-accent:"+(pct>=1.0?"#10b981":"#f59e0b")+";");

                    card.getChildren().addAll(nm, hrs, pctLbl, bar);
                    view.getChildren().add(card);
                }
            });
        }).start();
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
                    notifList.getChildren().add(new Label("Aucune notification.") {{setStyle("-fx-text-fill:#8892b0;");}});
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

    // HELPERS
    private TableView<Seance> buildSeanceTable(boolean readOnly) {
        TableView<Seance> t = new TableView<>();
        t.setStyle("-fx-background-color:transparent;");
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        t.setPlaceholder(new Label("Aucune séance."));
        TableColumn<Seance,String>  c1 = col("DATE","dateSeance");
        TableColumn<Seance,String>  c2 = col("HEURE","heureDebut");
        TableColumn<Seance,Integer> c3 = col("DURÉE","dureeMinutes"); c3.setMaxWidth(80);
        TableColumn<Seance,String>  c4 = col("SALLE","salle"); c4.setMaxWidth(80);
        TableColumn<Seance,String>  c5 = col("CHAPITRE","chapitre");
        TableColumn<Seance,String>  c6 = col("CONTENU","contenu");
        TableColumn<Seance,String>  c7 = col("STATUT","statutValidation");
        c7.setCellFactory(col -> new TableCell<Seance,String>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v,empty); if(empty||v==null){setGraphic(null);return;}
                String color = v.equals("VALIDE")?"#10b981":v.equals("REJETE")?"#ef4444":"#f59e0b";
                String bg    = v.equals("VALIDE")?"rgba(16,185,129,0.12)":v.equals("REJETE")?"rgba(239,68,68,0.12)":"rgba(245,158,11,0.12)";
                Label b = new Label(v); b.setStyle("-fx-background-color:"+bg+";-fx-text-fill:"+color+";-fx-background-radius:6;-fx-padding:2 9;-fx-font-size:11px;-fx-font-weight:bold;");
                setGraphic(b);
            }
        });
        t.getColumns().addAll(c1,c2,c3,c4,c5,c6,c7);
        return t;
    }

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
        Label ur = new Label("Responsable"); ur.setStyle("-fx-font-size:10px;-fx-text-fill:#8892b0;");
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
    }
}

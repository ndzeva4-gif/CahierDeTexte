import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import view.LoginView;

/**
 * EduTrack Pro — Point d'entrée JavaFX
 * Remplace l'ancien : new LoginView()  (Swing)
 * Par             :   launch(args)     (JavaFX)
 *
 * RIEN d'autre ne change — AuthController, DatabaseConnection,
 * tous vos DAO et modèles restent exactement pareils.
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {

        // Afficher le splash screen d'abord
        view.SplashView splash = new view.SplashView(primaryStage);
        splash.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
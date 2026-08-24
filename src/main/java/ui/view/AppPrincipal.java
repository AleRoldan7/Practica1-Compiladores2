package ui.view;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class AppPrincipal extends Application {

    @Override
    public void start(Stage stage) {

        MainView mainView = new MainView();
        Scene scene = new Scene(mainView,1200,700);

        scene.getStylesheets().add(getClass().getResource("/pintar/colores-codigo.css").toExternalForm());

        stage.setTitle("Codex Latinus");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}

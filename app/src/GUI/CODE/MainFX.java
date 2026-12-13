package GUI.CODE;

import Application.HotelApplication;
import GUI.Controllers.ScreenManager;
import javafx.application.Application;
import javafx.stage.Stage;

/** Starts the backend, then opens the login screen. Run this class to start the app. */
public class MainFX extends Application {

    @Override
    public void start(Stage stage) {
        HotelApplication.start();
        ScreenManager.init(stage);
        ScreenManager.switchTo("LoginScreen.fxml");
        stage.setTitle("Hotel Management System");
        stage.setMinWidth(1100);
        stage.setMinHeight(680);
        stage.setMaximized(true);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

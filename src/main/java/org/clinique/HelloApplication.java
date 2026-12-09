package org.clinique;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class HelloApplication extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        boolean legacy = getParameters().getRaw().contains("--legacy-admin");
        String view = legacy ? "AuthenticationView.fxml" : "AiAssistantView.fxml";
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/clinique/" + view));
        Parent root = loader.load();
        Scene scene = new Scene(root);
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
        primaryStage.setTitle(legacy ? "Legacy local admin — synthetic data only" : "Hospital Engineering Demo");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
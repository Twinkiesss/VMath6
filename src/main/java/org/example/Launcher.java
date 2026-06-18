package org.example;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Launcher extends Application {

    private MainView mainView;

    @Override
    public void start(Stage stage) {
        stage.setTitle("Лабораторная работа №6. 5 вариант");
        stage.setMinWidth(1000.0);
        stage.setMinHeight(500.0);

        mainView = new MainView();
        Scene scene = new Scene(mainView.getRoot());
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
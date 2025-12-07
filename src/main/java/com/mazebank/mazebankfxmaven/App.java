package com.mazebank.mazebankfxmaven;

import com.mazebank.mazebankfxmaven.Models.Model;
import com.mazebank.mazebankfxmaven.Views.ViewFactory;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) {
        Model.getInstance().getViewFactory().showLoginWindow();
    }
}

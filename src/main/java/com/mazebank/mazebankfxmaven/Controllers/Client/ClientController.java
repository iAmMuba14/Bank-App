package com.mazebank.mazebankfxmaven.Controllers.Client;

import com.mazebank.mazebankfxmaven.Models.Model;
import com.mazebank.mazebankfxmaven.Views.ClientMenuOptions;
import javafx.fxml.Initializable;
import javafx.scene.layout.BorderPane;

import java.net.URL;
import java.util.ResourceBundle;

public class ClientController implements Initializable {

    public BorderPane client_parent;

    @Override
    public void initialize(URL url, ResourceBundle resource) {
        Model.getInstance().getViewFactory().getClientSelectedMenuItem().addListener((observableValue, oldVal, newVal) -> {
            System.out.println("Menu changed from '" + oldVal + "' to '" + newVal + "'");
            switch (newVal) {
                case ClientMenuOptions.TRANSACTIONS -> {
                    System.out.println("Loading transactions view...");
                    client_parent.setCenter(Model.getInstance().getViewFactory().getTransactionsView());
                }
                case ClientMenuOptions.ACCOUNTS -> {
                    System.out.println("Loading accounts view...");
                    client_parent.setCenter(Model.getInstance().getViewFactory().getAccountsView());
                }
                default -> client_parent.setCenter(Model.getInstance().getViewFactory().getDashboardView());
            }
        });
    }
}

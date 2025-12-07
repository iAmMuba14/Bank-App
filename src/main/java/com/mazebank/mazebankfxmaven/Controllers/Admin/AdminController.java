package com.mazebank.mazebankfxmaven.Controllers.Admin;

import com.mazebank.mazebankfxmaven.Models.Model;
import com.mazebank.mazebankfxmaven.Views.AdminMenuOptions;
import javafx.fxml.Initializable;
import javafx.scene.layout.BorderPane;

import java.net.URL;
import java.util.ResourceBundle;

public class AdminController implements Initializable {
    public BorderPane admin_parent;

    @Override
    public void initialize(URL url, ResourceBundle resource) {
        Model.getInstance().getViewFactory().getAdminSelectedMenuItem().addListener((observableValue, oldVal, newVal) -> {
            System.out.println("Menu changed from '" + oldVal + "' to '" + newVal + "'");
            switch (newVal) {
                case CLIENTS -> {
                    System.out.println("Loading Clients");
                    admin_parent.setCenter(Model.getInstance().getViewFactory().getClientsView());
                }
                case DEPOSIT -> {
                    System.out.println("Loading Deposits");
                    admin_parent.setCenter(Model.getInstance().getViewFactory().getDepositView());
                }
                default ->  {
                    System.out.println("Loading Create Client view...");
                    admin_parent.setCenter(Model.getInstance().getViewFactory().getCreateClientView());
                }
            }
        });
    }
}

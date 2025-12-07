package com.mazebank.mazebankfxmaven.Controllers.Admin;

import com.mazebank.mazebankfxmaven.Models.Model;
import com.mazebank.mazebankfxmaven.Views.AdminMenuOptions;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;

import java.net.URL;
import java.util.ResourceBundle;

public class AdminMenuController implements Initializable {
    public Button create_client_btn;
    public Button clients_btn;
    public Button deposit_btn;
    public Button logout_btn;

    public void initialize(URL url, ResourceBundle resource) {
        addListener();
    }

    private void addListener() {
        create_client_btn.setOnAction(event -> onCreateClient());
        clients_btn.setOnAction(event -> onGetClients());
        deposit_btn.setOnAction(event -> onDeposit());
    }

    private void onCreateClient() {
        System.out.println("Create Client button clicked1");
        Model.getInstance().getViewFactory().getAdminSelectedMenuItem().set(AdminMenuOptions.CREATE_CLIENT);
        System.out.println("Menu item set to: Create Client");
        System.out.println();
    }

    private void onGetClients() {
        System.out.println("Clients button clicked!");
        Model.getInstance().getViewFactory().getAdminSelectedMenuItem().set(AdminMenuOptions.CLIENTS);
        System.out.println("Menu item set to: Clients");
        System.out.println();
    }

    private void onDeposit() {
        System.out.println("Deposit button clicked");
        Model.getInstance().getViewFactory().getAdminSelectedMenuItem().set(AdminMenuOptions.DEPOSIT);
        System.out.println("Menu item set to: Deposit");
        System.out.println();
    }
}

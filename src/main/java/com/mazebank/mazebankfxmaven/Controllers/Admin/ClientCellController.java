package com.mazebank.mazebankfxmaven.Controllers.Admin;

import com.mazebank.mazebankfxmaven.Models.Client;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import java.net.URL;
import java.util.ResourceBundle;

public class ClientCellController implements Initializable {
    public Label firstName_lbl;
    public Label lastName_lbl;
    public Label payee_address_lbl;
    public Label checking_acc_lbl;
    public Label savings_acc_lbl;
    public Label date_lbl;
    public Button delete_lbl;

    private final Client client;

    public ClientCellController(Client client) {
        this.client = client;
    }

    @Override
    public void initialize(URL url, ResourceBundle resource) {}
}

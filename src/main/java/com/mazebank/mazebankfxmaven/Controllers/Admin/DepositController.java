package com.mazebank.mazebankfxmaven.Controllers.Admin;

import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

import java.net.URL;
import java.util.ResourceBundle;

public class DepositController implements Initializable {
    public TextField payee_addr_field;
    public Button search_btn;
    public ListView result_listview;
    public TextField amount_field;
    public Button deposit_btn;

    @Override
    public void initialize(URL url, ResourceBundle resource) {}
}

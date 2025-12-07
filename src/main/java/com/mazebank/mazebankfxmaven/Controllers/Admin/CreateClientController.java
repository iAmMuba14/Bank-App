package com.mazebank.mazebankfxmaven.Controllers.Admin;

import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.net.URL;
import java.util.ResourceBundle;

public class CreateClientController implements Initializable {
    public TextField firstName_field;
    public TextField lastName_field;
    public TextField password_field;
    public CheckBox payee_addr_checkBox;
    public Label payee_addr_lbl;
    public CheckBox checking_acc_checkBox;
    public TextField checking_amount_field;
    public CheckBox savings_acc_checkBox;
    public TextField savings_amount_field;
    public Button create_client_btn;
    public Label error_lbl;

    @Override
    public void initialize(URL url, ResourceBundle resource) {}
}

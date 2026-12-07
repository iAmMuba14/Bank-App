package com.mazebank.mazebankfxmaven.Controllers.Client;

import com.mazebank.mazebankfxmaven.Models.CheckingAccount;
import com.mazebank.mazebankfxmaven.Models.Client;
import com.mazebank.mazebankfxmaven.Models.Model;
import com.mazebank.mazebankfxmaven.Models.SavingsAccount;
import com.mazebank.mazebankfxmaven.Views.TransactionCellFactory;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.text.Text;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

public class DashboardController implements Initializable {
    public Text username;
    public Label login_date;
    public Label checking_bal;
    public Label checking_acc_num;
    public Label savings_bal;
    public Label savings_acc_num;
    public Label income_lbl;
    public Label expense_lbl;
    public ListView<TransactionCellFactory> transaction_listview;
    public TextField payee_Address;
    public TextField amount_field;
    public TextArea message_field;
    public Button send_money_btn;

    private final Client client = Model.getInstance().getClient();
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    @Override
    public void initialize(URL url, ResourceBundle resource) {
        populateDashboard();
    }

    private void populateDashboard() {
        // Full Name
        username.setText(client.getFirstNameProperty().get() + " " + client.getLastNameProperty().get());

        // current date
        login_date.setText("Today, " + LocalDate.now().format(dateTimeFormatter));

        // checking account info
        CheckingAccount checkingAccount = (CheckingAccount) client.getCheckingAccountProperty().get();
        if (checkingAccount != null) {
            checking_acc_num.setText(checkingAccount.getAccountNumberProperty().get());
            checking_bal.setText(String.format("$%,.2f", checkingAccount.getBalanceProperty().get()));
            System.out.println(checkingAccount.getAccountNumberProperty());
            System.out.println(checkingAccount.getBalanceProperty());
        } else {
            checking_acc_num.setText("N/A");
            checking_bal.setText("$0.00");
        }

        // savings account info
        SavingsAccount savingsAccount = (SavingsAccount) client.getSavingsAccountProperty().get();
        if (savingsAccount != null) {
            savings_acc_num.setText(savingsAccount.getAccountNumberProperty().get());
            savings_bal.setText(String.format("$%,.2f",savingsAccount.getBalanceProperty().get()));
        } else {
            savings_acc_num.setText("N/A");
            savings_bal.setText("$0.00");
        }
    }

    //
    private void initLatestTransactions() {
        Model.getInstance().setLoginAccountType();
    }
}

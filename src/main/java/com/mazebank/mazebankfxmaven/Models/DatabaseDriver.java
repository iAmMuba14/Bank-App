package com.mazebank.mazebankfxmaven.Models;

import java.sql.*;

public class DatabaseDriver {
    private Connection connection;

    private CheckingAccount checkingAccount;

    public DatabaseDriver() {
        try {
            this.connection = DriverManager.getConnection("jdbc:sqlite:mazebank.db");
            checkingAccount = null;
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /* Client Section */
    public ResultSet getClientData(String payeeAddress, String password) {
        Statement statement;
        ResultSet resultSet = null;
        try {
            statement = this.connection.createStatement();
            resultSet = statement.executeQuery("SELECT * FROM Clients WHERE PayeeAddress='"+payeeAddress+"' AND Password='"+password+"'; ");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return resultSet;
    }

    public CheckingAccount getCheckingAccount(String payeeAddress) {
        if (payeeAddress == null) {
            return null;
        } else {

        }
    }

    /* Admin Section */
    /* Utility Methods */
}

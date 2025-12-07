module com.mazebank.mazebankfxmaven {
    requires javafx.controls;
    requires javafx.fxml;
    requires de.jensd.fx.glyphs.fontawesome;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.ikonli.fontawesome5;
    requires java.sql;
    requires mysql.connector.j;

    opens com.mazebank.mazebankfxmaven to javafx.fxml;
    exports com.mazebank.mazebankfxmaven;
    exports com.mazebank.mazebankfxmaven.Controllers;
    exports com.mazebank.mazebankfxmaven.Controllers.Admin;
    exports com.mazebank.mazebankfxmaven.Controllers.Client;
    exports com.mazebank.mazebankfxmaven.Models;
    exports com.mazebank.mazebankfxmaven.Views;
}
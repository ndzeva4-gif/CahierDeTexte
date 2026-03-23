package database;

import java.sql.Connection;
import java.sql.DriverManager;

public class DatabaseConnection {

    public static Connection connect() {

        Connection conn = null;

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/cahier_de_texte",
                    "root",
                    ""
            );

        } catch (Exception e) {
            e.printStackTrace();
        }

        return conn;
    }
}
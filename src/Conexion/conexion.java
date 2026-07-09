/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Conexion;
import java.sql.*;
import java.sql.Connection;
import java.sql.DriverManager;
import javax.swing.JOptionPane;

/**


* @author ObedNoe22

*/

public class Conexion {

    public static final String DB_NAME = "foro";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";
    private static final String DB_URL = "jdbc:mysql://localhost:3306/foro";
    private static Connection db_connection;

    public static Connection getConnection() {
        try {
            db_connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
        } catch (SQLException e) {
            System.out.println("error de conexion " + e.getMessage());
            JOptionPane.showMessageDialog(null, "Por favor active xampp/docker");
        }
        return db_connection;
    }

    public static ResultSet getTabla(String consulta_sql) {
        Connection local_conn = getConnection();
        Statement statement;
        ResultSet result_set = null;
        try {
            statement = local_conn.createStatement();
            result_set = statement.executeQuery(consulta_sql);
        } catch (Exception e) {
            System.out.println(e.toString());
        }
        return result_set;
    }

    public static void ejecutarMigraciones() {
        Connection conn = getConnection();
        if (conn == null) return;
        try (Statement stmt = conn.createStatement()) {
            // Check & Add 'activo' in 'alumnos'
            if (!columnaExiste(conn, "alumnos", "activo")) {
                stmt.executeUpdate("ALTER TABLE alumnos ADD COLUMN activo TINYINT(1) DEFAULT 1 NOT NULL");
                stmt.executeUpdate("UPDATE alumnos SET activo = 1");
                System.out.println("Migración: Columna 'activo' agregada y activada en 'alumnos'.");
            }
            // Check & Add 'activo' in 'clases'
            if (!columnaExiste(conn, "clases", "activo")) {
                stmt.executeUpdate("ALTER TABLE clases ADD COLUMN activo TINYINT(1) DEFAULT 1 NOT NULL");
                stmt.executeUpdate("UPDATE clases SET activo = 1");
                System.out.println("Migración: Columna 'activo' agregada y activada en 'clases'.");
            }
            // Check & Add 'activo' in 'profesores'
            if (!columnaExiste(conn, "profesores", "activo")) {
                stmt.executeUpdate("ALTER TABLE profesores ADD COLUMN activo TINYINT(1) DEFAULT 1 NOT NULL");
                stmt.executeUpdate("UPDATE profesores SET activo = 1");
                System.out.println("Migración: Columna 'activo' agregada y activada en 'profesores'.");
            }
        } catch (SQLException e) {
            System.err.println("Error al ejecutar migraciones: " + e.getMessage());
        }
    }

    private static boolean columnaExiste(Connection conn, String tabla, String columna) {
        String sql = "SHOW COLUMNS FROM " + tabla + " LIKE '" + columna + "'";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next();
        } catch (SQLException e) {
            return false;
        }
    }
}

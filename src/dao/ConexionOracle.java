package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Abre conexiones a Oracle a partir de variables de entorno, para no tener
 * credenciales escritas en el código. Requiere el driver JDBC de Oracle
 * (ojdbc11.jar o equivalente) en el classpath al ejecutar (no hace falta
 * para compilar: java.sql es parte del JDK).
 */
public final class ConexionOracle {

    private ConexionOracle() {}

    /** true si están las 3 variables de entorno necesarias para modo Oracle. */
    public static boolean configurada() {
        return System.getenv("DB_URL") != null
                && System.getenv("DB_USER") != null
                && System.getenv("DB_PASSWORD") != null;
    }

    public static Connection abrir() throws SQLException {
        String url = System.getenv("DB_URL");
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");
        if (url == null || user == null || password == null) {
            throw new IllegalStateException(
                    "Faltan variables de entorno DB_URL, DB_USER o DB_PASSWORD para conectar a Oracle.");
        }
        return DriverManager.getConnection(url, user, password);
    }
}

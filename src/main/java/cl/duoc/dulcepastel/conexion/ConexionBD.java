package cl.duoc.dulcepastel.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Reúne los datos de conexión a la base de datos Oracle Cloud y entrega conexiones.
 * Ninguna otra clase debe contener estos datos.
 */
public class ConexionBD {

    private static final String RUTA_WALLET = "C://Users//Lenovo//Downloads//Wallet_BaseDatosDulcePastel";
    private static final String URL = "jdbc:oracle:thin:@basedatosdulcepastel_tp?TNS_ADMIN=" + RUTA_WALLET;
    private static final String USUARIO = "ADMIN";
    private static final String CLAVE = "Duoc2026#123";

    private ConexionBD() {
    }

    /**
     * @return
     * @throws SQLException
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}

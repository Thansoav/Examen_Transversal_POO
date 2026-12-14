package cl.dulcepastel.dulce_pastel.config;


import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String USUARIO = "ADMIN";
    private static final String CLAVE = "Duoc2026#123";
    private static final String SERVICIO = "basedatosdulcepastel_low";

    private static final String WALLET = "D:/EXAMEN_POO/Dulce_Pastel_Prototype/Wallet_BD_DulcePastel";

    public static Connection conectar() throws SQLException {
        System.setProperty("oracle.net.tns_admin", WALLET);
        String url = "jdbc:oracle:thin:@"+ SERVICIO;
        return DriverManager.getConnection(url, USUARIO, CLAVE);
    }



}

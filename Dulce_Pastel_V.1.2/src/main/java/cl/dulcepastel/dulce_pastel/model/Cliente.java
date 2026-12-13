package cl.dulcepastel.dulce_pastel.model;

public class Cliente {
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Cliente() {
    }

    public Cliente(String rut, String nombreCompleto, String telefono) throws NegocioException {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) throws NegocioException {
        if (rut == null || rut.trim().isEmpty()) {
            throw new NegocioException("El RUT del cliente no puede estar vacío.");
        }
        String rutLimpio = rut.trim().replace(".", "").toUpperCase();

        if (!rutLimpio.matches("^(\\d{1,2}\\.?\\d{3}\\.?\\d{3})-[\\dK]$")) {
            throw new NegocioException("El formato del RUT no es válido. Ejemplo: 12345678-9.");
        }
        this.rut = rutLimpio;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) throws NegocioException {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new NegocioException("El nombre completo del cliente no puede estar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) throws NegocioException {
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new NegocioException("El teléfono del cliente no puede estar vacío.");
        }
        String telLimpio = telefono.trim();
        if (!telLimpio.matches("^\\d{9}$")) {
            throw new NegocioException("El teléfono debe tener exactamente 9 dígitos numéricos (ej: 912345678).");
        }
        this.telefono = telLimpio;
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}

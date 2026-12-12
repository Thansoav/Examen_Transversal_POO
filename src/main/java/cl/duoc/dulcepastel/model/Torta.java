package cl.duoc.dulcepastel.model;

import java.util.Arrays;
import java.util.List;

public class Torta extends Producto {

    private static final List<String> SABORES_VALIDOS = Arrays.asList(
            "Chocolate", "Vainilla", "Red Velvet", "Naranja"
    );

    private int cantidadPorciones;
    private String saborBizcocho;

    public Torta() {
        super();
    }

    public Torta(String codigo, String descripcion, String dedicatoria, boolean sinAzucar,
                 Cliente cliente, int cantidadPorciones, String saborBizcocho) throws NegocioException {
        super(codigo, descripcion, dedicatoria, sinAzucar, cliente);
        setCantidadPorciones(cantidadPorciones);
        setSaborBizcocho(saborBizcocho);
    }

    public int getCantidadPorciones() {
        return cantidadPorciones;
    }

    public void setCantidadPorciones(int cantidadPorciones) throws NegocioException {
        if (cantidadPorciones < 10 || cantidadPorciones > 50) {
            throw new NegocioException("La cantidad de porciones de la torta debe estar entre 10 y 50.");
        }
        this.cantidadPorciones = cantidadPorciones;
    }

    public String getSaborBizcocho() {
        return saborBizcocho;
    }

    public void setSaborBizcocho(String saborBizcocho) throws NegocioException {
        if (saborBizcocho == null || saborBizcocho.trim().isEmpty()) {
            throw new NegocioException("Debe seleccionar un sabor de bizcocho para la torta.");
        }
        String saborLimpio = saborBizcocho.trim();
        String saborEncontrado = null;
        for (String valido : SABORES_VALIDOS) {
            if (valido.equalsIgnoreCase(saborLimpio)) {
                saborEncontrado = valido;
                break;
            }
        }
        if (saborEncontrado == null) {
            throw new NegocioException("Sabor no válido. Elija entre: Chocolate, Vainilla, Red Velvet o Naranja.");
        }
        this.saborBizcocho = saborEncontrado;
    }

    @Override
    public double calcularPrecioTotal() {
        double total = cantidadPorciones * 2200.0;
        if (isSinAzucar()) {
            total += 4000.0;
        }
        return total;
    }

    @Override
    public String obtenerDetalleComanda() {
        String azucarTexto = isSinAzucar() ? "Sin azúcar" : "Con azúcar";
        return "Torta de " + saborBizcocho + " (" + cantidadPorciones + " porciones) - "
                + azucarTexto + " - Dedicatoria: " + getDedicatoria();
    }

    @Override
    public int calcularHorasAnticipacion() {
        if (isSinAzucar() || cantidadPorciones >= 30) {
            return 48;
        }
        return 24;
    }
}

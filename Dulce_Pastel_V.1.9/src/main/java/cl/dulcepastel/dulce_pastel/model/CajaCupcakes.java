package cl.dulcepastel.dulce_pastel.model;

import java.util.Arrays;
import java.util.List;

public class CajaCupcakes extends Producto{
    private static final List<Integer> UNIDADES_VALIDAS = Arrays.asList(6, 12, 24);
    private static final List<String> COBERTURAS_VALIDAS = Arrays.asList(
            "ButterCream", "Ganache", "Merengue", "Queso Crema"
    );

    private int cantidadUnidades;
    private String tipoCobertura;

    public CajaCupcakes() {
        super();
    }

    public CajaCupcakes(int codigo, String descripcion, String dedicatoria, boolean sinAzucar,
                        Cliente cliente, int cantidadUnidades, String tipoCobertura) throws NegocioException {
        super(codigo, descripcion, dedicatoria, sinAzucar, cliente);
        setCantidadUnidades(cantidadUnidades);
        setTipoCobertura(tipoCobertura);
    }

    public int getCantidadUnidades() {
        return cantidadUnidades;
    }

    public void setCantidadUnidades(int cantidadUnidades) throws NegocioException {
        if (!UNIDADES_VALIDAS.contains(cantidadUnidades)) {
            throw new NegocioException("La cantidad de unidades de cupcakes debe ser 6, 12 o 24.");
        }
        this.cantidadUnidades = cantidadUnidades;
    }

    public String getTipoCobertura() {
        return tipoCobertura;
    }

    public void setTipoCobertura(String tipoCobertura) throws NegocioException {
        if (tipoCobertura == null || tipoCobertura.trim().isEmpty()) {
            throw new NegocioException("Debe seleccionar un tipo de cobertura para los cupcakes.");
        }
        String coberturaLimpia = tipoCobertura.trim();
        String coberturaEncontrada = null;
        for (String valida : COBERTURAS_VALIDAS) {
            if (valida.equalsIgnoreCase(coberturaLimpia)) {
                coberturaEncontrada = valida;
                break;
            }
        }
        if (coberturaEncontrada == null) {
            throw new NegocioException("Cobertura no válida. Elija entre: ButterCream, Ganache, Merengue o Queso Crema.");
        }
        this.tipoCobertura = coberturaEncontrada;
    }

    @Override
    public double calcularPrecioTotal() {
        double total = cantidadUnidades * 1500.0;
        if ("Ganache".equalsIgnoreCase(tipoCobertura) || "Queso Crema".equalsIgnoreCase(tipoCobertura)) {
            total += 2500.0;
        }
        return total;
    }

    @Override
    public String obtenerDetalleComanda() {
        String azucarTexto = isSinAzucar() ? "Sin azúcar" : "Con azúcar";
        return "Caja de " + cantidadUnidades + " cupcakes con cobertura " + tipoCobertura
                + " - " + azucarTexto + " - Dedicatoria: " + getDedicatoria();
    }

    @Override
    public int calcularHorasAnticipacion() {
        if ("Ganache".equalsIgnoreCase(tipoCobertura) || "Queso Crema".equalsIgnoreCase(tipoCobertura) || isSinAzucar()) {
            return 36;
        }
        return 24;
    }

}

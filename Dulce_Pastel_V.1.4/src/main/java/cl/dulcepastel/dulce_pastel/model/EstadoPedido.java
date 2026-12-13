package cl.dulcepastel.dulce_pastel.model;

public enum EstadoPedido {

    RECIBIDO("Recibido"),
    EN_HORNO("En horno"),
    LISTO_PARA_LA_ENTREGA("Listo para la entrega"),
    ENTREGADO("Entregado");

    private final String etiqueta;

    EstadoPedido(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}

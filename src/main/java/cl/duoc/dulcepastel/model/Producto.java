package cl.duoc.dulcepastel.model;

public abstract class Producto implements Preparable {

    private String codigo;
    private String descripcion;
    private String dedicatoria;
    private boolean sinAzucar;
    private EstadoPedido estado;
    private Cliente cliente;

    protected Producto() {
        this.estado = EstadoPedido.RECIBIDO;
        this.dedicatoria = "Sin dedicatoria";
    }

    protected Producto(String codigo, String descripcion, String dedicatoria, boolean sinAzucar, Cliente cliente)
            throws NegocioException {
        this.estado = EstadoPedido.RECIBIDO;
        setCodigo(codigo);
        setDescripcion(descripcion);
        setDedicatoria(dedicatoria);
        setSinAzucar(sinAzucar);
        setCliente(cliente);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) throws NegocioException {
        if (this.codigo != null) {
            throw new NegocioException("El código del producto no puede modificarse una vez registrado.");
        }
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new NegocioException("El código del producto no puede estar vacío.");
        }
        String codigoLimpio = codigo.trim();
        if (!codigoLimpio.matches("^\\d{4}$")) {
            throw new NegocioException("El código debe tener exactamente 4 dígitos numéricos (ej: 1024 o 4580).");
        }
        this.codigo = codigoLimpio;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) throws NegocioException {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new NegocioException("La descripción del producto no puede estar vacía.");
        }
        this.descripcion = descripcion.trim();
    }

    public String getDedicatoria() {
        return dedicatoria;
    }

    public void setDedicatoria(String dedicatoria) {
        if (dedicatoria == null || dedicatoria.trim().isEmpty()) {
            this.dedicatoria = "Sin dedicatoria";
        } else {
            this.dedicatoria = dedicatoria.trim();
        }
    }

    public boolean isSinAzucar() {
        return sinAzucar;
    }

    public void setSinAzucar(boolean sinAzucar) {
        this.sinAzucar = sinAzucar;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public void setEstado(EstadoPedido estado) throws NegocioException {
        if (estado == null) {
            throw new NegocioException("Debe seleccionar un estado válido para el pedido.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) throws NegocioException {
        if (cliente == null) {
            throw new NegocioException("Debe asociar un cliente válido al producto.");
        }
        this.cliente = cliente;
    }

    public abstract double calcularPrecioTotal();

    @Override
    public String toString() {
        String clienteTexto = (cliente != null) ? cliente.getNombreCompleto() : "Sin cliente";
        String estadoTexto = (estado != null) ? estado.getEtiqueta() : "";
        return "[" + codigo + "] " + descripcion + " - " + clienteTexto + " (" + estadoTexto + ")";
    }
}

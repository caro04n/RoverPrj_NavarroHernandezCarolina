import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Random;

public class Rover {

  // Atributos de clase (Estáticos)
  private static int cantidadRoversCreados = 0;

  // Atributos de instancia
  private String codigoRover;
  private String nombrePropio;
  private double potenciaInicial;
  private double potenciaDisponible;
  private int recargasDisponibles;
  private int cantidadDetecciones;
  private int posicionInicialX;
  private int posicionInicialY;
  private int posicionActualX;
  private int posicionActualY;
  private ArrayList<ArrayList<String>> mandatosExitosos;
  private ArrayList<ArrayList<String>> mandatosFallidos;
  private double costoMovimiento;
  private double costoDeteccion;
  private int recargasMaximas;

  // Constructor con nombre de pila y potencia inicial por defecto (100.0)
  public Rover(String nombrePila) {
    this(nombrePila, 100.0);
  }

  // Constructor con nombre de pila y potencia inicial personalizada
  public Rover(String nombrePila, double potenciaInicial) {
    cantidadRoversCreados++;
    this.codigoRover = "ROVER-" + cantidadRoversCreados;
    this.nombrePropio = nombrePila;
    this.potenciaInicial = potenciaInicial;
    this.potenciaDisponible = potenciaInicial;
    this.recargasMaximas = 5;
    this.recargasDisponibles = this.recargasMaximas;
    this.cantidadDetecciones = 0;
    this.posicionInicialX = 0;
    this.posicionInicialY = 0;
    this.posicionActualX = 0;
    this.posicionActualY = 0;
    this.mandatosExitosos = new ArrayList<>();
    this.mandatosFallidos = new ArrayList<>();
    this.costoMovimiento = 0.5;
    this.costoDeteccion = 0.25;
  }


  public void moverAdelante() {
    ejecutarMovimiento(0, 1, "Mover Adelante");
  }

  public void moverAtras() {
    ejecutarMovimiento(0, -1, "Mover Atrás");
  }

  public void moverDerecha() {
    ejecutarMovimiento(1, 0, "Mover Derecha");
  }

  public void moverIzquierda() {
    ejecutarMovimiento(-1, 0, "Mover Izquierda");
  }

  // Realiza el intento de desplazamiento validando potencia y fugas de calor
  private void ejecutarMovimiento(int deltaX, int deltaY, String nombreMovimiento) {
    if (!validarPotenciaActual()) {
      registrarMandato(nombreMovimiento, "No posible: potencia insuficiente");
      return;
    }

    if (detectarFuga()) {
      registrarMandato(nombreMovimiento, "No posible: fuga detectada");
      return;
    }

    this.posicionActualX += deltaX;
    this.posicionActualY += deltaY;
    this.potenciaDisponible -= this.costoMovimiento;
    registrarMandato(nombreMovimiento, "Posible");
  }


  public void recargarPotencia(double cantidad) {
    if (validarRecarga()) {
      this.potenciaDisponible += cantidad;
      this.recargasDisponibles--;
      registrarMandato("Recarga (" + cantidad + " u)", "Posible");
    } else {
      registrarMandato("Recarga (" + cantidad + " u)", "No posible: recargas agotadas");
    }
  }

  public String verPosicionActual() {
    return "(" + this.posicionActualX + ", " + this.posicionActualY + ")";
  }

  public double verPotenciaDisponible() {
    return this.potenciaDisponible;
  }

  public static int obtenerCantidadRoversCreados() {
    return cantidadRoversCreados;
  }

  public String verEstadoRover() {
    StringBuilder sb = new StringBuilder();
    sb.append("========== ESTADO DEL ROVER ==========\n");
    sb.append("Código: ").append(this.codigoRover).append("\n");
    sb.append("Nombre: ").append(this.nombrePropio).append("\n");
    sb.append("Potencia Inicial: ").append(this.potenciaInicial).append("\n");
    sb.append("Potencia Disponible: ").append(this.potenciaDisponible).append("\n");
    sb.append("Recargas Disponibles: ").append(this.recargasDisponibles).append(" / ")
      .append(this.recargasMaximas).append("\n");
    sb.append("Cantidad Detecciones Calor: ").append(this.cantidadDetecciones).append("\n");
    sb.append("Posición Inicial: (").append(this.posicionInicialX).append(", ")
      .append(this.posicionInicialY).append(")\n");
    sb.append("Posición Actual: ").append(verPosicionActual()).append("\n\n");

    sb.append(" REGISTRO DE MANDATOS EXITOSOS \n");
    appendListaMandatos(sb, this.mandatosExitosos);

    sb.append("\n REGISTRO DE MANDATOS FALLIDOS \n");
    appendListaMandatos(sb, this.mandatosFallidos);

    return sb.toString();
  }


  private boolean detectarFuga() {
    this.cantidadDetecciones++;
    this.potenciaDisponible -= this.costoDeteccion;
    Random random = new Random();
    return random.nextDouble() >= 0.5;
  }

  private boolean validarPotenciaActual() {
    double costoTotalRequerido = this.costoMovimiento + this.costoDeteccion;
    return this.potenciaDisponible >= costoTotalRequerido;
  }

  private boolean validarRecarga() {
    return this.recargasDisponibles > 0;
  }

  private void registrarMandato(String tipoMandato, String estatusMandato) {
    ArrayList<String> registro = new ArrayList<>();
    registro.add(tipoMandato);
    registro.add(estatusMandato);
    registro.add(determinarFechaHoraActual());

    if (estatusMandato.equals("Posible")) {
      this.mandatosExitosos.add(registro);
    } else {
      this.mandatosFallidos.add(registro);
    }
  }

  private String determinarFechaHoraActual() {
    Date fechaActual = new Date(System.currentTimeMillis());
    DateFormat formato = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
    return formato.format(fechaActual);
  }

  private void appendListaMandatos(StringBuilder sb, ArrayList<ArrayList<String>> lista) {
    if (lista.isEmpty()) {
      sb.append(" (sin registros)\n");
      return;
    }

    sb.append(String.format(" %-4s %-20s %-25s %-30s%n", "N°", "Fecha/Hora", "Tipo", "Estatus"));
    for (int i = 0; i < lista.size(); i++) {
      ArrayList<String> m = lista.get(i);
      sb.append(String.format(" %-4d %-20s %-25s %-30s%n", (i + 1), m.get(2), m.get(0), m.get(1)));
    }
  }
}
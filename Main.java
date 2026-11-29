import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

// 1. Objeto Cotizacion que contiene los datos de la divisa
class Cotizacion {
    private String divisa;
    private double precioActual;
    private double variacionPorcentual;

    public Cotizacion(String divisa, double precioActual, double variacionPorcentual) {
        this.divisa = divisa;
        this.precioActual = precioActual;
        this.variacionPorcentual = variacionPorcentual;
    }

    public String getDivisa() {
        return divisa;
    }

    public double getPrecioActual() {
        return precioActual;
    }

    public double getVariacionPorcentual() {
        return variacionPorcentual;
    }
}

// 2. Interfaz del Observador
interface ObservadorDivisa {
    void actualizarCotizacion(Cotizacion cotizacion);
}

// 3. Interfaz del Sujeto
interface SujetoDivisa {
    void registrarObservador(ObservadorDivisa o);
    void desvincularObservador(ObservadorDivisa o);
    void notificarObservadores(Cotizacion cotizacion);
}

// 4. Sujeto Concreto con coleccion segura para modificaciones simultaneas
class MonitorCotizacionDivisas implements SujetoDivisa {
    private String divisa;
    private double precioActual;
    // CopyOnWriteArrayList previene errores ante modificaciones simultaneas durante la notificacion
    private List<ObservadorDivisa> observadores;

    public MonitorCotizacionDivisas(String divisa, double precioInicial) {
        this.divisa = divisa;
        this.precioActual = precioInicial;
        this.observadores = new CopyOnWriteArrayList<>();
    }

    public String getDivisa() {
        return divisa;
    }

    public double getPrecioActual() {
        return precioActual;
    }

    @Override
    public void registrarObservador(ObservadorDivisa o) {
        observadores.add(o);
        System.out.println("[SISTEMA] Panel financiero registrado para la divisa: " + divisa);
    }

    @Override
    public void desvincularObservador(ObservadorDivisa o) {
        observadores.remove(o);
        System.out.println("[SISTEMA] Panel financiero desvinculado de la divisa: " + divisa);
    }

    @Override
    public void notificarObservadores(Cotizacion cotizacion) {
        for (ObservadorDivisa o : observadores) {
            o.actualizarCotizacion(cotizacion);
        }
    }

    // Actualizacion de precio y calculo de variacion porcentual
    public void actualizarPrecio(double nuevoPrecio) {
        double variacion = 0.0;
        if (precioActual > 0) {
            variacion = ((nuevoPrecio - precioActual) / precioActual) * 100.0;
        }
        this.precioActual = nuevoPrecio;
        Cotizacion cotizacion = new Cotizacion(divisa, precioActual, variacion);

        System.out.printf("\n[MERCADO DIVISAS] %s -> Nuevo Valor: $%.2f (Variacion: %.2f%%)\n",
                divisa, precioActual, variacion);
        notificarObservadores(cotizacion);
    }
}

// 5. Observadores Concretos
class GraficoTendencia implements ObservadorDivisa {
    @Override
    public void actualizarCotizacion(Cotizacion cotizacion) {
        System.out.printf("[GRAFICO TENDENCIA - %s] Renderizando punto de precio: $%.2f\n",
                cotizacion.getDivisa(), cotizacion.getPrecioActual());
    }
}

class TablaConversion implements ObservadorDivisa {
    @Override
    public void actualizarCotizacion(Cotizacion cotizacion) {
        String signo = cotizacion.getVariacionPorcentual() >= 0 ? "+" : "";
        System.out.printf("[TABLA CONVERSION - %s] Tasa actualizada: $%.2f | Cambio: %s%.2f%%\n",
                cotizacion.getDivisa(), cotizacion.getPrecioActual(), signo, cotizacion.getVariacionPorcentual());
    }
}

class AlarmaLimite implements ObservadorDivisa {
    private double limiteVariacion;

    public AlarmaLimite(double limiteVariacion) {
        this.limiteVariacion = limiteVariacion;
    }

    @Override
    public void actualizarCotizacion(Cotizacion cotizacion) {
        if (Math.abs(cotizacion.getVariacionPorcentual()) >= limiteVariacion) {
            System.out.printf("[ALARMA LIMITE - %s] ALERTA: Variacion de %.2f%% supero el limite del %.2f%%\n",
                    cotizacion.getDivisa(), cotizacion.getVariacionPorcentual(), limiteVariacion);
        }
    }
}

// 6. Clase Principal Ejecutable
public class Main {
    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("   PANEL FINANCIERO DE DIVISAS - OBSERVER         ");
        System.out.println("==================================================\n");

        MonitorCotizacionDivisas monitorUSD = new MonitorCotizacionDivisas("USD/EUR", 0.92);

        ObservadorDivisa grafico = new GraficoTendencia();
        ObservadorDivisa tabla = new TablaConversion();
        ObservadorDivisa alarma = new AlarmaLimite(1.5); // Alerta si varia 1.5% o mas

        System.out.println("--- Suscribiendo paneles de visualizacion ---");
        monitorUSD.registrarObservador(grafico);
        monitorUSD.registrarObservador(tabla);
        monitorUSD.registrarObservador(alarma);

        // Movimiento 1: Subida leve (+1.09%)
        monitorUSD.actualizarPrecio(0.93);

        // Movimiento 2: Caida fuerte (-3.23%) -> Dispara alarma de limite
        monitorUSD.actualizarPrecio(0.90);

        // Desvincular grafico de tendencia
        System.out.println("\n--- Desvinculando Grafico de Tendencia ---");
        monitorUSD.desvincularObservador(grafico);

        // Movimiento 3: Subida fuerte (+2.22%) -> Dispara alarma de limite
        monitorUSD.actualizarPrecio(0.92);
    }
}
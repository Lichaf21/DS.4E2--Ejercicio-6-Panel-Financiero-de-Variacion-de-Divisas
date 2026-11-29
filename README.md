# DS.4E2--Ejercicio-6-Panel-Financiero-de-Variaci-n-de-Divisas

##  Explicacion y Razonamiento de la Solucion

Para resolver este ejercicio del panel financiero de divisas, aplique el patron Observer combinando la encapsulacion de los datos de cotizacion en un objeto dedicado con el uso de colecciones seguras para entornos multihilo.

El razonamiento de la solucion fue el siguiente:

* La clase Cotizacion: Encapsula el simbolo de la divisa (por ejemplo, USD/EUR), el precio actual y el calculo de la variacion porcentual respecto al ciclo anterior.
* La interfaz (ObservadorDivisa): Define el contrato comun mediante el metodo actualizarCotizacion, el cual recibe el objeto Cotizacion con los parametros necesarios para que cada panel redibuje su interfaz sin sobrecargar la memoria.
* La interfaz (SujetoDivisa): Declara los metodos para registrar, desvincular y notificar a los observadores.
* El Sujeto Concreto (MonitorCotizacionDivisas): Almacena la divisa y el precio actual. Utiliza una lista CopyOnWriteArrayList para gestionar la suscripcion de observadores, garantizando que el envio de notificaciones sea seguro ante modificaciones simultaneas durante la ejecucion. Al actualizar el precio mediante el metodo actualizarPrecio, calcula la diferencia porcentual y notifica a los observadores registrados.
* Los Observadores Concretos (GraficoTendencia, TablaConversion y AlarmaLimite): Implementan la interfaz para procesar la informacion. El grafico renderiza la tendencia, la tabla muestra la tasa convertida y la alarma evalua si la variacion supera un umbral tolerable.

Con este diseno se logra la propagacion eficiente de datos numericos desacoplando la fuente de cotizacion de los paneles de los operadores.

<img width="857" height="696" alt="image" src="https://github.com/user-attachments/assets/66eb269e-bdcc-4dba-a2bb-d1fcec2955a5" />

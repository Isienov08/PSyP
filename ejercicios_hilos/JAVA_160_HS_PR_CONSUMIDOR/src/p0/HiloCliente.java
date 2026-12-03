// Crear la clase HiloCliente de la misma forma que se explico con el hilo
// del camarero, pèro prestando atención a la siguiente salvedad (de lo
// contrario nos encontraremos con que el programa no termina núnca):
// 1.   Partimos de que el vaso está vacio, por lo que independientemente
//      del hilo que entre primero en ejecución (start), será siempre el
//      camarero el que comience (si entra cliente, lo primero que hará
//      será un wait, dando paso como ya hemos dicho al camarero para que
//      llene el vaso).
// 2.   Es lógico pensar que si el camarero empieza, será el cliente el que
//      transcurridas las 3 veces termine. Así, SE DEBE AÑADIR EN EL HILO
//      CLIENTE, A CONTINUACIÓN DEL WHILE QUE CONTROLA ESAS 3 VECES, UN
//      NOTIFY QUE PERMITA AL HILO CAMARERO TERMINAR, YA QUE DE LO CONTRARIO
//      ESTE QUEDARÁ EN UNA ESPERA INFINITA. Según se ha planteado el ejercicio
//      es el hilo cliente el que incrementa el total de veces. Superado el 3
//      no hay forma de que el camarero salga del bucle while si no es a través
//      de esa notificación adicional, en la que se comprobará que veces es > 3
//      y por tanto la condición while(veces <= 3) ya no se cumplirá, finalizando
//      ambos hilos y por tanto el programa.
// De plantearse la solución de forma distinta, comprobar que no se entra
// en una situación de espera infinita. Todos los hilos en ejecución deben 
// terminar para que la aplicación (no confundirlo con el método main), pueda
// terminar.
package p0;

public class HiloCliente extends Thread {

    // recurso compartido.
    private Vaso vaso;
    private String nombre; // <--- Nuevo atributo

    public HiloCliente(Vaso vaso, String nombre) {
        this.vaso = vaso;
        this.nombre = nombre;
    }

    @Override
    public void run() {
        while (vaso.consultarVeces() < 3) {
            synchronized (vaso) {
                // Si el vaso está vacío y la práctica aún no ha terminado
                while (!vaso.estaLLeno() && vaso.consultarVeces() < 3) {
                    System.out.println("\n EL CLIENTE " + nombre + " DICE QUE EL VASO ESTA VACIO");
                    vaso.notifyAll(); // Despierta al camarero
                    try {
                        vaso.wait();  // Libera el vaso y espera a que lo llenen
                    } catch (InterruptedException e) {
                        System.out.println(e);
                    }
                }  

                // Si se despertó y el vaso está lleno, bebe
                if (vaso.estaLLeno() && vaso.consultarVeces() < 3) {
                    System.out.println("\n >>>> " + (vaso.consultarVeces() + 1) + " >>>> EL CLIENTE " + nombre + " SE BEBE EL VASO ... GLU-GLU-GLU .. HIP!!!");
                    vaso.vaciarVaso();
                    vaso.incrementarVeces();
                    vaso.notifyAll(); // Avisa al camarero de que el vaso ya se vació
                }
            }
            
            // Retardo fuera del bloqueo para dar oportunidad a otros hilos
            vaso.retardar();
        }

        System.out.println("\n >>>>>>>>> EL CLIENTE " + nombre + " ESTA TROMPA, PAGA Y SE VA A CASA. FIN DEL HILO CLIENTE.");
    }

}

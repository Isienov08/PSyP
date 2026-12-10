package sockets1.NotasAlumnos;


 
import java.net.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
 
public class Servidor {
 
    private Socket socket;
    private ServerSocket serverSocket;
    private DataInputStream bufferDeEntrada = null;
    private DataOutputStream bufferDeSalida = null;
    final String COMANDO_TERMINACION = "salir()";
 
    // Fichero donde se guardan los alumnos y sus notas
    private static final String FICHERO = "D:\\Users\\Alumno Mañana\\Documents\\IdairaSierraNovo\\Repo_Github_PSyP\\PSyP\\Tema2\\notas.txt";
 
    // Nombre del alumno -> sus notas (no distingue mayúsculas de minúsculas)
    private final Map<String, List<Double>> alumnos = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
 
    // Al crear el servidor se cargan las notas guardadas
    public Servidor() {
        cargarNotas();
    }
 
    // Lee notas.txt al arrancar y rellena el mapa
    // Formato de cada línea: nombre;nota1;nota2;...
    private void cargarNotas() {
        Path ruta = Paths.get(FICHERO);
        if (!Files.exists(ruta)) return; // primera vez: no hay fichero todavía
        try {
            for (String linea : Files.readAllLines(ruta)) {
                String[] partes = linea.split(";");
                if (partes.length < 2) continue; // línea vacía o mal formada
                List<Double> notas = new ArrayList<>();
                for (int i = 1; i < partes.length; i++) {
                    notas.add(Double.parseDouble(partes[i]));
                }
                alumnos.put(partes[0], notas);
            }
            mostrarTexto("Notas cargadas desde " + FICHERO + "\n");
        } catch (IOException | NumberFormatException e) {
            mostrarTexto("Error al cargar las notas: " + e.getMessage() + "\n");
        }
    }
 
    // Escribe todo el mapa en notas.txt (sobrescribe el fichero)
    private void guardarNotas() {
        List<String> lineas = new ArrayList<>();
        for (Map.Entry<String, List<Double>> e : alumnos.entrySet()) {
            StringBuilder sb = new StringBuilder(e.getKey());
            for (double n : e.getValue()) {
                sb.append(";").append(n);
            }
            lineas.add(sb.toString());
        }
        try {
            Files.write(Paths.get(FICHERO), lineas);
        } catch (IOException e) {
            mostrarTexto("Error al guardar las notas: " + e.getMessage() + "\n");
        }
    }
 
    public void levantarConexion(int puerto) {
        try {
            serverSocket = new ServerSocket(puerto);
            mostrarTexto("Esperando conexión entrante en el puerto " + puerto + "...\n");
            socket = serverSocket.accept();
            mostrarTexto("Conexión establecida con: " + socket.getInetAddress().getHostName() + "\n");
        } catch (Exception e) {
            mostrarTexto("Error en levantarConexion(): " + e.getMessage() + "\n");
            System.exit(0);
        }
    }
 
    public void flujos() {
        try {
            bufferDeEntrada = new DataInputStream(socket.getInputStream());
            bufferDeSalida = new DataOutputStream(socket.getOutputStream());
            bufferDeSalida.flush();
        } catch (IOException e) {
            mostrarTexto("Error en la apertura de flujos\n");
        }
    }
 
    public void recibirDatos() {
        try {
            while (true) {
                String mensaje = bufferDeEntrada.readUTF();
                if (mensaje.equalsIgnoreCase(COMANDO_TERMINACION)) {
                    break;
                }
                mostrarTexto("\n[Cliente] => " + mensaje);
                String respuesta = procesar(mensaje);
                enviar(respuesta);
                mostrarTexto("\n[Servidor respondió] => " + respuesta + "\n");
            }
        } catch (IOException e) {
            mostrarTexto("El cliente se ha desconectado\n");
        }
    }
 
    // Formato de los mensajes: ADD;nombre;nota  |  LISTA  |  ALUMNO;nombre  |  MEDIA
    public String procesar(String mensaje) {
        String[] partes = mensaje.split(";");
        switch (partes[0]) {
            case "ADD":
                return partes.length == 3 ? anadirNota(partes[1], partes[2]) : "Datos incompletos";
            case "LISTA":
                return listarNotas();
            case "ALUMNO":
                return partes.length == 2 ? notaAlumno(partes[1]) : "Datos incompletos";
            case "MEDIA":
                return calcularMedia();
            default:
                return "Comando no reconocido";
        }
    }
 
    public String anadirNota(String nombre, String texto) {
        try {
            double nota = Double.parseDouble(texto.trim().replace(',', '.'));
            if (!(nota >= 0 && nota <= 10)) {
                return "La nota debe estar entre 0 y 10";
            }
            alumnos.computeIfAbsent(nombre.trim(), k -> new ArrayList<>()).add(nota);
            guardarNotas(); // se guarda en notas.txt cada vez que se añade una nota
            return "Nota " + nota + " añadida a " + nombre.trim();
        } catch (NumberFormatException e) {
            return "La nota no es un número válido";
        }
    }
 
    private double media(List<Double> notas) {
        double suma = 0;
        for (double n : notas) {
            suma += n;
        }
        return suma / notas.size();
    }
 
    private String ficha(String nombre) {
        List<Double> notas = alumnos.get(nombre);
        return nombre + ": notas " + notas + " - media " + String.format("%.2f", media(notas));
    }
 
    public String listarNotas() {
        if (alumnos.isEmpty()) return "Todavía no hay notas";
        StringBuilder sb = new StringBuilder();
        for (String nombre : alumnos.keySet()) {
            sb.append("\n  ").append(ficha(nombre));
        }
        return sb.toString();
    }
 
    public String notaAlumno(String nombre) {
        if (!alumnos.containsKey(nombre.trim())) return "No existe el alumno " + nombre.trim();
        return ficha(nombre.trim());
    }
 
    // Media de la clase: media de las medias de cada alumno
    public String calcularMedia() {
        if (alumnos.isEmpty()) return "Todavía no hay notas";
        double suma = 0;
        for (List<Double> notas : alumnos.values()) {
            suma += media(notas);
        }
        return "La media de los " + alumnos.size() + " alumnos es: "
                + String.format("%.2f", suma / alumnos.size());
    }
 
    public void enviar(String s) {
        try {
            bufferDeSalida.writeUTF(s);
            bufferDeSalida.flush();
        } catch (IOException e) {
            mostrarTexto("Error en enviar(): " + e.getMessage() + "\n");
        }
    }
 
    public static void mostrarTexto(String s) {
        System.out.print(s);
    }
 
    public void cerrarConexion() {
        try {
            if (bufferDeEntrada != null) bufferDeEntrada.close();
            if (bufferDeSalida != null) bufferDeSalida.close();
            if (socket != null) socket.close();
            if (serverSocket != null) serverSocket.close();
        } catch (IOException e) {
            mostrarTexto("Excepción en cerrarConexion(): " + e.getMessage() + "\n");
        } finally {
            mostrarTexto("Servidor finalizado....\n");
            System.exit(0);
        }
    }
 
    public void ejecutarConexion(int puerto) {
        Thread hilo = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    levantarConexion(puerto);
                    flujos();
                    recibirDatos();
                } finally {
                    cerrarConexion();
                }
            }
        });
        hilo.start();
    }
 
    public static void main(String[] args) {
        Servidor s = new Servidor();
        Scanner sc = new Scanner(System.in);
 
        mostrarTexto("Ingresa el puerto [5050 por defecto]: ");
        String puerto = sc.nextLine();
        if (puerto.length() <= 0) puerto = "5050";
        s.ejecutarConexion(Integer.parseInt(puerto));
    }
}



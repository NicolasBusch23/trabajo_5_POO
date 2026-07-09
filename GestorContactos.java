import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;

public class GestorContactos {
    private static final String ARCHIVO_PRINCIPAL = "contactos.txt";
    private static final String ARCHIVO_TEMPORAL = "temporal.txt";

    // CREATE: Registrar un nuevo contacto
    public String agregarContacto(String nuevoNombre, long nuevoTelefono) throws IOException {
        File archivo = new File(ARCHIVO_PRINCIPAL);
        if (!archivo.exists()) {
            archivo.createNewFile();
        }

        try (RandomAccessFile raf = new RandomAccessFile(archivo, "rw")) {
            boolean encontrado = false;

            while (raf.getFilePointer() < raf.length()) {
                String lineaString = raf.readLine();
                if (lineaString == null || lineaString.trim().isEmpty()) continue;
                
                String[] datosSeparados = lineaString.split("!");
                String nombreExistente = datosSeparados[0];
                long telefonoExistente = Long.parseLong(datosSeparados[1]);

                if (nombreExistente.equalsIgnoreCase(nuevoNombre) || telefonoExistente == nuevoTelefono) {
                    encontrado = true;
                    break;
                }
            }

            if (!encontrado) {
                String nuevaLinea = nuevoNombre + "!" + nuevoTelefono;
                raf.writeBytes(nuevaLinea);
                raf.writeBytes(System.lineSeparator());
                return "¡Contacto agregado con éxito!";
            } else {
                return "Atención: El nombre o el número ya se encuentran registrados.";
            }
        }
    }

    // READ
    public List<String> obtenerContactos() throws IOException {
        List<String> listaContactos = new ArrayList<>();
        File archivo = new File(ARCHIVO_PRINCIPAL);
        if (!archivo.exists()) {
            return listaContactos;
        }

        try (RandomAccessFile raf = new RandomAccessFile(archivo, "r")) {
            while (raf.getFilePointer() < raf.length()) {
                String lineaString = raf.readLine();
                if (lineaString == null || lineaString.trim().isEmpty()) continue;

                String[] datosSeparados = lineaString.split("!");
                listaContactos.add("Nombre: " + datosSeparados[0] + " | Teléfono: " + datosSeparados[1]);
            }
        }
        return listaContactos;
    }

    // UPDATE: Actualizar el número de un contacto existente
    public String actualizarContacto(String nombreBuscar, long nuevoTelefono) throws IOException {
        File archivo = new File(ARCHIVO_PRINCIPAL);
        if (!archivo.exists()) return "El archivo de contactos no existe todavía.";

        boolean encontrado = false;
        try (RandomAccessFile raf = new RandomAccessFile(archivo, "rw")) {
            while (raf.getFilePointer() < raf.length()) {
                String lineaString = raf.readLine();
                if (lineaString == null) continue;
                String[] datosSeparados = lineaString.split("!");
                if (datosSeparados[0].equalsIgnoreCase(nombreBuscar)) {
                    encontrado = true;
                    break;
                }
            }

            if (encontrado) {
                File archivoTemp = new File(ARCHIVO_TEMPORAL);
                try (RandomAccessFile tmpraf = new RandomAccessFile(archivoTemp, "rw")) {
                    raf.seek(0);
                    while (raf.getFilePointer() < raf.length()) {
                        String lineaString = raf.readLine();
                        if (lineaString == null) continue;
                        
                        int indiceSeparador = lineaString.indexOf('!');
                        String nombre = lineaString.substring(0, indiceSeparador);

                        if (nombre.equalsIgnoreCase(nombreBuscar)) {
                            lineaString = nombre + "!" + nuevoTelefono;
                        }

                        tmpraf.writeBytes(lineaString);
                        tmpraf.writeBytes(System.lineSeparator());
                    }

                    raf.seek(0);
                    tmpraf.seek(0);
                    while (tmpraf.getFilePointer() < tmpraf.length()) {
                        raf.writeBytes(tmpraf.readLine());
                        raf.writeBytes(System.lineSeparator());
                    }
                    raf.setLength(tmpraf.length());
                }
                archivoTemp.delete();
                return "¡Contacto actualizado correctamente!";
            } else {
                return "El nombre ingresado no se encontró en los registros.";
            }
        }
    }

    // DELETE: Borrar un contacto de la lista
    public String eliminarContacto(String nombreBuscar) throws IOException {
        File archivo = new File(ARCHIVO_PRINCIPAL);
        if (!archivo.exists()) return "El archivo de contactos no existe.";

        boolean encontrado = false;
        try (RandomAccessFile raf = new RandomAccessFile(archivo, "rw")) {
            while (raf.getFilePointer() < raf.length()) {
                String lineaString = raf.readLine();
                if (lineaString == null) continue;
                String[] datosSeparados = lineaString.split("!");
                if (datosSeparados[0].equalsIgnoreCase(nombreBuscar)) {
                    encontrado = true;
                    break;
                }
            }

            if (encontrado) {
                File archivoTemp = new File(ARCHIVO_TEMPORAL);
                try (RandomAccessFile tmpraf = new RandomAccessFile(archivoTemp, "rw")) {
                    raf.seek(0);
                    while (raf.getFilePointer() < raf.length()) {
                        String lineaString = raf.readLine();
                        if (lineaString == null) continue;

                        int indiceSeparador = lineaString.indexOf('!');
                        String nombre = lineaString.substring(0, indiceSeparador);

                        if (nombre.equalsIgnoreCase(nombreBuscar)) {
                            continue; // Omitir para eliminar
                        }

                        tmpraf.writeBytes(lineaString);
                        tmpraf.writeBytes(System.lineSeparator());
                    }

                    raf.seek(0);
                    tmpraf.seek(0);
                    while (tmpraf.getFilePointer() < tmpraf.length()) {
                        raf.writeBytes(tmpraf.readLine());
                        raf.writeBytes(System.lineSeparator());
                    }
                    raf.setLength(tmpraf.length());
                }
                archivoTemp.delete();
                return "¡Contacto eliminado con éxito!";
            } else {
                return "El nombre ingresado no existe en los registros.";
            }
        }
    }

}
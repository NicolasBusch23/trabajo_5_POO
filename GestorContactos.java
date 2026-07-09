import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;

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
}
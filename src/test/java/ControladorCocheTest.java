import org.example.controlador.ControladorCliente;
import org.example.controlador.ControladorCoche;
import org.example.modelo.Cliente;
import org.example.modelo.Coche;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ControladorCocheTest {
    private ControladorCoche controladorCoche;
    private ControladorCliente controladorCliente;

    @BeforeEach
    void setUp() throws SQLException {
        controladorCoche = new ControladorCoche();
        controladorCliente = new ControladorCliente();
    }

    @Test
    void guardarCoche() throws SQLException {
        String dni = "12345678A";
        String nombre = "Juan";
        String apellido = "Pérez";
        String telefono = "123456789";

        Cliente cliente = new Cliente(dni, nombre, apellido, telefono);

        Coche coche1 = new Coche("1123HAR", "Ford", "Fiesta", new Date(), cliente);
        coche1 = controladorCoche.guardarCoche(coche1);

        Coche coche2 = new Coche(
                "999HAR", "Opel", "Corsa", new Date(), coche1.getPropietario()
        );
        coche2 = controladorCoche.guardarCoche(coche2);

        // Comprobar que ambos coches se han guardado.
        assertTrue(coche1.getId() > 0);
        assertTrue(coche2.getId() > 0);

        // Comprobar que tienen el mismo propietario.
        assertEquals(
                coche1.getPropietario().getId(),
                coche2.getPropietario().getId()
        );

        // Comprobar que ambos aparecen asociados al cliente.
        List<Coche> coches = controladorCoche.buscarPorPropietario(coche1.getPropietario());

        assertEquals(2, coches.size());
    }

    @Test
    void leerCoche() throws SQLException {
        String dni = "12345678A";
        String nombre = "Juan";
        String apellido = "Pérez";
        String telefono = "123456789";
        String matricula = "1123HAR";
        Cliente cliente = new Cliente(dni, nombre, apellido, telefono);
        Coche coche = new Coche(matricula, "Ford", "Fiesta", new Date(), cliente);
        controladorCoche.guardarCoche(coche);
        coche = controladorCoche.buscarPorMatricula(matricula);
    }

    @Test
    void updateCoche() throws SQLException {
        // Crear cliente
        String dni = "12345678A";
        String nombre = "Juan";
        String apellido = "Pérez";
        String telefono = "123456789";
        Cliente cliente = new Cliente(dni, nombre, apellido, telefono);

        // Registrar cliente (simulando que ya está guardado en la base de datos)
        cliente = controladorCliente.registrarCliente(cliente);


        // Crear coche asociado al cliente
        Coche coche = new Coche("1123HAR", "Ford", "Fiesta", new Date(), cliente);

        // Registrar el coche en la base de datos
        controladorCoche.guardarCoche(coche);

        // Verificar que el coche se guardó correctamente
        Coche cocheGuardado = controladorCoche.buscarPorMatricula("1123HAR");
        assertNotNull(cocheGuardado, "El coche debería estar guardado en la base de datos.");

        // Actualizar coche
        cocheGuardado.setMatricula("2222XYZ");
        cocheGuardado.setMarca("Toyota");
        cocheGuardado.setModelo("Corolla");

        // Llamar al método update para guardar los cambios
        controladorCoche.actualizarCoche(cocheGuardado);

        // Verificar que los cambios se han guardado correctamente
        Coche cocheActualizado = controladorCoche.buscarPorMatricula("2222XYZ");
        assertNotNull(cocheActualizado, "El coche debería estar actualizado en la base de datos.");

        // Verificar que los nuevos detalles se han persistido
        assertEquals("Toyota", cocheActualizado.getMarca(), "La marca debería ser 'Toyota'.");
        assertEquals("Corolla", cocheActualizado.getModelo(), "El modelo debería ser 'Corolla'.");
        assertEquals("2222XYZ", cocheActualizado.getMatricula(), "La matrícula debería ser '2222XYZ'.");

        // Verificar que el coche original con la matrícula anterior ya no existe
        assertThrows(IllegalArgumentException.class,
                () -> controladorCoche.buscarPorMatricula("1123HAR"),
                "El coche con la matrícula original ya no debería existir.");
    }

    @Test
    void borrarCoche() throws SQLException {
        Coche coche1 = new Coche("1123HAR", "Ford", "Focus", new Date());
        Coche coche2 = new Coche("999HAR", "Opel", "Moka", new Date());
        controladorCoche.guardarCoche(coche1);
        controladorCoche.guardarCoche(coche2);
        controladorCoche.eliminarCoche(coche1);
    }

    @Test
    void quitarCocheCliente() throws SQLException {
        String dni = "12345678A";
        String nombre = "Juan";
        String apellido = "Pérez";
        String telefono = "123456789";
        Cliente cliente = new Cliente(dni, nombre, apellido, telefono);
        cliente = controladorCliente.registrarCliente(cliente);
        Coche coche1 = new Coche("1123HAR", "Ford", "Fiesta", new Date(), cliente);
        Coche coche2 = new Coche("999HAR", "Opel", "Corsa", new Date(), cliente);
        controladorCoche.guardarCoche(coche1);
        controladorCoche.guardarCoche(coche2);
        controladorCoche.eliminarCoche(coche1);
    }



}
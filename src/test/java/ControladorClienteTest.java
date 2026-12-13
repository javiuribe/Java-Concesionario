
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

public class ControladorClienteTest {

    private ControladorCliente controladorCliente;
    private ControladorCoche controladorCoche;

    @BeforeEach
    void setUp() throws SQLException {
        controladorCoche = new ControladorCoche();
        controladorCliente = new ControladorCliente();
    }

    @Test
    void testRegistrarCliente() throws SQLException {
        Cliente cliente = new Cliente(
                "12345678A", "Juan", "Pérez", "123456789"
        );

        Cliente clienteGuardado = controladorCliente.registrarCliente(cliente);

        assertNotNull(clienteGuardado);
        assertTrue(clienteGuardado.getId() > 0);

        Cliente clienteEncontrado =
                controladorCliente.buscarPorId(clienteGuardado.getId());

        assertEquals(clienteGuardado.getId(), clienteEncontrado.getId());
        assertEquals("12345678A", clienteEncontrado.getDni());
        assertEquals("Juan", clienteEncontrado.getNombre());
        assertEquals("Pérez", clienteEncontrado.getApellidos());
        assertEquals("123456789", clienteEncontrado.getTelefono());
    }

    @Test
    void testRegistrarClienteConCoches() throws SQLException {
        Cliente cliente = new Cliente(
                "12345679B", "Ana", "Rodríguez", "123456780"
        );

        cliente.addCoche(new Coche(
                "1123HAR", "Ferrari", "Focus", new Date()
        ));
        cliente.addCoche(new Coche(
                "9999HAR", "Opel", "Astra", new Date()
        ));

        Cliente clienteGuardado = controladorCliente.registrarCliente(cliente);

        assertTrue(clienteGuardado.getId() > 0);

        Cliente clienteEncontrado =
                controladorCliente.buscarPorId(clienteGuardado.getId());

        assertEquals(2, clienteEncontrado.getCoches().size());

        assertTrue(clienteEncontrado.getCoches().stream()
                .anyMatch(c -> c.getMatricula().equals("1123HAR")));

        assertTrue(clienteEncontrado.getCoches().stream()
                .anyMatch(c -> c.getMatricula().equals("9999HAR")));

        for (Coche coche : clienteEncontrado.getCoches()) {
            assertEquals(clienteGuardado.getId(),
                    coche.getPropietario().getId());
        }
    }

    @Test
    void testRegistrarClienteConCocheDetached() throws SQLException {

        // 1. Guardar previamente un coche.
        Coche coche = new Coche(
                "2222HAR", "Ford", "Focus", new Date()
        );
        controladorCoche.guardarCoche(coche);

        // 2. Recuperarlo. Al cerrarse el EntityManager queda detached.
        Coche cocheDetached =
                controladorCoche.buscarPorMatricula("2222HAR");

        // 3. Crear un cliente nuevo y asociarle el coche detached.
        Cliente cliente = new Cliente(
                "12345680C", "Carlos", "López", "123456781"
        );
        cliente.addCoche(cocheDetached);

        // 4. Registrar el cliente.
        Cliente clienteGuardado =
                assertDoesNotThrow(() ->
                        controladorCliente.registrarCliente(cliente));

        assertTrue(clienteGuardado.getId() > 0);

        // 5. Comprobar que se ha establecido la relación.
        Cliente clienteEncontrado =
                controladorCliente.buscarPorId(clienteGuardado.getId());

        assertEquals(1, clienteEncontrado.getCoches().size());

        Coche cocheEncontrado = clienteEncontrado.getCoches().get(0);

        assertEquals("2222HAR", cocheEncontrado.getMatricula());
        assertEquals("Ford", cocheEncontrado.getMarca());
        assertEquals("Focus", cocheEncontrado.getModelo());
        assertEquals(clienteGuardado.getId(),
                cocheEncontrado.getPropietario().getId());

        // 6. Comprobar que no se ha duplicado el coche.
        List<Coche> coches = controladorCoche.buscarPorPropietario(
                clienteEncontrado
        );

        assertEquals(1, coches.size());
    }

    @Test
    void testBuscarClienteCorrecto() throws SQLException {
        Cliente cliente = new Cliente(
                "12345681D", "Juan", "Pérez", "123456782"
        );

        Cliente clienteGuardado = controladorCliente.registrarCliente(cliente);

        Cliente clienteEncontrado =
                controladorCliente.buscarPorId(clienteGuardado.getId());

        assertEquals(clienteGuardado.getId(), clienteEncontrado.getId());
        assertEquals(clienteGuardado.getDni(), clienteEncontrado.getDni());
        assertEquals(clienteGuardado.getNombre(), clienteEncontrado.getNombre());
    }

    @Test
    void buscarClientePorNombre() throws SQLException {
        Cliente cliente = new Cliente(
                "12345682E", "Juan", "Pérez", "123456783"
        );

        Cliente clienteGuardado = controladorCliente.registrarCliente(cliente);

        List<Cliente> clientes =
                controladorCliente.buscarPorNombre("Juan");

        assertFalse(clientes.isEmpty());

        assertTrue(clientes.stream().anyMatch(c ->
                c.getId() == clienteGuardado.getId()
        ));
    }

    @Test
    void testBuscarClienteIncorrecto() throws SQLException {
        Cliente cliente = new Cliente(
                "12345683F", "Juan", "Pérez", "123456784"
        );

        controladorCliente.registrarCliente(cliente);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> controladorCliente.buscarPorId(-1)
        );

        assertEquals(
                "No se encontró el cliente con el id:-1",
                exception.getMessage()
        );
    }

    @Test
    void testActualizarCliente() throws SQLException {
        Cliente cliente = new Cliente(
                "12345684G", "Juan", "Pérez", "123456785"
        );

        Cliente clienteGuardado = controladorCliente.registrarCliente(cliente);

        // Recuperarlo para trabajar con una entidad detached.
        Cliente clienteDetached =
                controladorCliente.buscarPorId(clienteGuardado.getId());

        clienteDetached.setNombre("Carlos");
        clienteDetached.setTelefono("987654321");

        clienteDetached.addCoche(new Coche(
                "3333HAR", "Ferrari", "Focus", new Date()
        ));

        controladorCliente.actualizarCliente(clienteDetached);

        Cliente clienteActualizado =
                controladorCliente.buscarPorId(clienteGuardado.getId());

        assertEquals("Carlos", clienteActualizado.getNombre());
        assertEquals("987654321", clienteActualizado.getTelefono());
        assertEquals(1, clienteActualizado.getCoches().size());
        assertEquals("3333HAR",
                clienteActualizado.getCoches().get(0).getMatricula());
    }

    @Test
    void buscarClientesConFordFocus() throws SQLException {
        Cliente cliente = new Cliente(
                "12345685H", "Ana", "Rodríguez", "123456786"
        );

        cliente.addCoche(new Coche(
                "4444HAR", "Ford", "Focus", new Date()
        ));
        cliente.addCoche(new Coche(
                "5555HAR", "Opel", "Astra", new Date()
        ));

        Cliente clienteGuardado = controladorCliente.registrarCliente(cliente);

        List<Cliente> clientes =
                controladorCliente.buscarPorModelo("Ford", "Focus");

        assertEquals(1, clientes.size());
        assertEquals(clienteGuardado.getId(), clientes.get(0).getId());

        // La consulta utiliza JOIN FETCH: también recupera sus coches.
        assertEquals(2, clientes.get(0).getCoches().size());
    }

    @Test
    void borrarCliente() throws SQLException {
        Cliente cliente = new Cliente(
                "12345686J", "Juan", "Pérez", "123456787"
        );

        cliente.addCoche(new Coche(
                "6666HAR", "Seat", "León", new Date()
        ));

        Cliente clienteGuardado = controladorCliente.registrarCliente(cliente);

        int idCliente = clienteGuardado.getId();

        controladorCliente.deleteCliente(clienteGuardado);

        // Comprobar que el cliente ya no existe.
        assertThrows(
                IllegalArgumentException.class,
                () -> controladorCliente.buscarPorId(idCliente)
        );

        // Comprobar que el coche también se ha eliminado por cascada.
        assertThrows(
                IllegalArgumentException.class,
                () -> controladorCoche.buscarPorMatricula("6666HAR")
        );
    }
}

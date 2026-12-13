
import org.example.controlador.ControladorCliente;
import org.example.controlador.ControladorCoche;
import org.example.modelo.Cliente;
import org.example.modelo.Coche;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.Date;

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
        Cliente cliente = new Cliente(
                "11111111A", "Juan", "Pérez", "123456789"
        );

        Coche coche1 = new Coche(
                "1111AAA", "Ford", "Fiesta", new Date(), cliente
        );

        controladorCoche.guardarCoche(coche1);

        // Comprobar que el primer coche se ha guardado.
        Coche cocheGuardado1 =
                controladorCoche.buscarPorMatricula("1111AAA");

        assertNotNull(cocheGuardado1);
        assertEquals("Ford", cocheGuardado1.getMarca());
        assertEquals("Fiesta", cocheGuardado1.getModelo());
        assertEquals("11111111A",
                cocheGuardado1.getPropietario().getDni());

        // Guardar un segundo coche con el mismo propietario.
        Coche coche2 = new Coche(
                "2222AAA", "Opel", "Corsa", new Date(),
                cocheGuardado1.getPropietario()
        );

        controladorCoche.guardarCoche(coche2);

        // Comprobar que también se ha guardado.
        Coche cocheGuardado2 =
                controladorCoche.buscarPorMatricula("2222AAA");

        assertNotNull(cocheGuardado2);
        assertEquals("Opel", cocheGuardado2.getMarca());
        assertEquals("Corsa", cocheGuardado2.getModelo());
        assertEquals("11111111A",
                cocheGuardado2.getPropietario().getDni());

        // Comprobar que no se permiten matrículas duplicadas.
        Coche cocheDuplicado = new Coche(
                "1111AAA", "Seat", "Ibiza", new Date()
        );

        assertThrows(IllegalArgumentException.class,
                () -> controladorCoche.guardarCoche(cocheDuplicado));
    }

    @Test
    void leerCoche() throws SQLException {
        Cliente cliente = new Cliente(
                "22222222B", "Ana", "López", "987654321"
        );

        Coche coche = new Coche(
                "3333BBB", "Renault", "Clio", new Date(), cliente
        );

        controladorCoche.guardarCoche(coche);

        Coche cocheLeido =
                controladorCoche.buscarPorMatricula("3333BBB");

        assertNotNull(cocheLeido);
        assertEquals("3333BBB", cocheLeido.getMatricula());
        assertEquals("Renault", cocheLeido.getMarca());
        assertEquals("Clio", cocheLeido.getModelo());
        assertEquals("22222222B",
                cocheLeido.getPropietario().getDni());
    }

    @Test
    void updateCoche() throws SQLException {
        Cliente cliente = new Cliente(
                "33333333C", "Pedro", "García", "123456789"
        );

        controladorCliente.registrarCliente(cliente);

        Coche coche = new Coche(
                "4444CCC", "Ford", "Fiesta", new Date(), cliente
        );

        controladorCoche.guardarCoche(coche);

        Coche cocheGuardado =
                controladorCoche.buscarPorMatricula("4444CCC");

        // Modificar sus datos.
        cocheGuardado.setMatricula("5555CCC");
        cocheGuardado.setMarca("Toyota");
        cocheGuardado.setModelo("Corolla");

        controladorCoche.actualizarCoche(cocheGuardado);

        // Comprobar los datos actualizados.
        Coche cocheActualizado =
                controladorCoche.buscarPorMatricula("5555CCC");

        assertNotNull(cocheActualizado);
        assertEquals("5555CCC", cocheActualizado.getMatricula());
        assertEquals("Toyota", cocheActualizado.getMarca());
        assertEquals("Corolla", cocheActualizado.getModelo());

        // Comprobar que la matrícula anterior ya no existe.
        assertThrows(IllegalArgumentException.class,
                () -> controladorCoche.buscarPorMatricula("4444CCC"));
    }

    @Test
    void borrarCoche() throws SQLException {
        Coche coche1 = new Coche(
                "6666DDD", "Ford", "Focus", new Date()
        );

        Coche coche2 = new Coche(
                "7777DDD", "Opel", "Mokka", new Date()
        );

        controladorCoche.guardarCoche(coche1);
        controladorCoche.guardarCoche(coche2);

        controladorCoche.eliminarCoche(coche1);

        // Comprobar que el coche eliminado ya no existe.
        assertThrows(IllegalArgumentException.class,
                () -> controladorCoche.buscarPorMatricula("6666DDD"));

        // Comprobar que el otro coche sigue existiendo.
        Coche cocheRestante =
                controladorCoche.buscarPorMatricula("7777DDD");

        assertNotNull(cocheRestante);
        assertEquals("Opel", cocheRestante.getMarca());
    }

    @Test
    void quitarCocheCliente() throws SQLException {
        Cliente cliente = new Cliente(
                "44444444D", "Luis", "Martínez", "123456789"
        );

        controladorCliente.registrarCliente(cliente);

        Coche coche1 = new Coche(
                "8888EEE", "Ford", "Fiesta", new Date(), cliente
        );

        Coche coche2 = new Coche(
                "9999EEE", "Opel", "Corsa", new Date(), cliente
        );

        controladorCoche.guardarCoche(coche1);
        controladorCoche.guardarCoche(coche2);

        controladorCoche.eliminarCoche(coche1);

        // El primer coche debe haber desaparecido.
        assertThrows(IllegalArgumentException.class,
                () -> controladorCoche.buscarPorMatricula("8888EEE"));

        // El segundo coche debe seguir existiendo.
        Coche cocheRestante =
                controladorCoche.buscarPorMatricula("9999EEE");

        assertNotNull(cocheRestante);

        // El propietario debe seguir asociado al segundo coche.
        assertNotNull(cocheRestante.getPropietario());
        assertEquals("44444444D",
                cocheRestante.getPropietario().getDni());
    }
}

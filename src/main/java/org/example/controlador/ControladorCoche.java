package org.example.controlador;

import org.example.controlador.dao.CocheDao;
import org.example.controlador.dao.impl.JpaCocheDao;
import org.example.modelo.Cliente;
import org.example.modelo.Coche;

import java.sql.SQLException;
import java.util.List;

public class ControladorCoche {

    private final CocheDao cocheDao;

    public ControladorCoche() {
        this.cocheDao = new JpaCocheDao();
    }

    public Coche guardarCoche(Coche coche) throws SQLException {
        if (cocheDao.findByMatricula(coche.getMatricula()).isPresent()) {
            throw new IllegalArgumentException(
                    "El coche con matrícula " + coche.getMatricula() + " ya existe."
            );
        }

        return cocheDao.save(coche);
    }

    public Coche buscarPorMatricula(String matricula) throws SQLException {
        return cocheDao.findByMatricula(matricula)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe ningún coche con matrícula " + matricula + "."
                ));
    }

    public void actualizarCoche(Coche coche) throws SQLException {
        cocheDao.update(coche);
    }

    public void eliminarCoche(Coche coche) throws SQLException {
        if (cocheDao.findByMatricula(coche.getMatricula()).isEmpty()) {
            throw new IllegalArgumentException(
                    "No existe ningún coche con matrícula " + coche.getMatricula() + "."
            );
        }

        cocheDao.delete(coche);
    }

    public List<Coche> buscarPorPropietario(Cliente propietario) throws SQLException {
        return cocheDao.findByPropietario(propietario);
    }
}
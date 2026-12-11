package org.example.controlador;

import org.example.controlador.dao.CocheDao;
import org.example.controlador.dao.impl.JpaCocheDao;
import org.example.modelo.Coche;

import java.sql.SQLException;
import java.util.Optional;

public class ControladorCoche {
    private CocheDao cocheDao;

    public ControladorCoche() {
        this.cocheDao = new JpaCocheDao();
    }

    public void guardarCoche(Coche coche) throws SQLException {
        Coche cocheExistente = cocheDao.findByMatricula(coche.getMatricula()).orElseThrow(()->new IllegalArgumentException("El coche con matrícula " + coche.getMatricula() + " ya existe."));
        cocheDao.save(cocheExistente);
    }

    public Coche buscarPorMatricula(String matricula) throws SQLException {
        return cocheDao.findByMatricula(matricula).get();
    }

    public void actualizarCoche(Coche coche) throws SQLException {
        cocheDao.update(coche);
    }

    public void eliminarCoche(Coche coche) throws SQLException {
        cocheDao.delete(coche);
    }

}

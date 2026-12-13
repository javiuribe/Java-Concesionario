package org.example.controlador;

import org.example.controlador.dao.ClienteDao;
import org.example.controlador.dao.impl.JpaClienteDao;
import org.example.modelo.Cliente;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ControladorCliente {
    private final ClienteDao clienteDao;

    public ControladorCliente() throws SQLException {
        this.clienteDao = new JpaClienteDao();
    }

    public Cliente registrarCliente(Cliente cliente) throws SQLException {
        return clienteDao.save(cliente);
    }

    public Cliente buscarPorId(int id) throws SQLException {
        return clienteDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el cliente con el id:" + id
                ));
    }

    public List<Cliente> buscarPorNombre(String nombre) {
        return clienteDao.findByNombre(nombre);
    }

    public void updateCliente(Cliente cliente) throws SQLException {
        clienteDao.update(cliente);
    }

    public void deleteCliente(Cliente cliente) throws SQLException {
        clienteDao.delete(cliente);
    }

    public void actualizarCliente(Cliente cliente) throws SQLException {
        clienteDao.update(cliente);
    }

    public List<Cliente> buscarPorModelo(String marca, String modelo) throws SQLException {
        return clienteDao.findByModelo(marca, modelo);
    }
}

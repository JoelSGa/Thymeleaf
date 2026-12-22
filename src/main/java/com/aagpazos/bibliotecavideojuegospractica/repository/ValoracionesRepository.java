package com.aagpazos.bibliotecavideojuegospractica.repository;

import com.aagpazos.bibliotecavideojuegospractica.dto.ValoracionDTO;
import com.aagpazos.bibliotecavideojuegospractica.exception.AccesoDatosException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;

@Repository
public class ValoracionesRepository {
    private static final Logger logger = LoggerFactory.getLogger(ValoracionesRepository.class);

    private final DataSource dataSource;

    public ValoracionesRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public ArrayList<ValoracionDTO> buscar(Integer idVideojuego, Integer idSocio, Integer puntuacionMinima) {
        String sqlBase = "SELECT v.id, v.id_socio, CONCAT(s.nombre, ' ', s.apellidos) AS nombre_socio, "
                + "v.id_videojuego, vj.titulo, v.puntuacion, v.comentario, v.fecha "
                + "FROM valoraciones v "
                + "JOIN socios s ON v.id_socio = s.id "
                + "JOIN videojuegos vj ON v.id_videojuego = vj.id";

        StringBuilder consultaSql = new StringBuilder(sqlBase).append(" WHERE 1 = 1");
        ArrayList<Object> parametros = new ArrayList<>();

        if (idVideojuego != null) {
            consultaSql.append(" AND v.id_videojuego = ?");
            parametros.add(idVideojuego);
        }
        if (idSocio != null) {
            consultaSql.append(" AND v.id_socio = ?");
            parametros.add(idSocio);
        }
        if (puntuacionMinima != null) {
            consultaSql.append(" AND v.puntuacion >= ?");
            parametros.add(puntuacionMinima);
        }
        consultaSql.append(" ORDER BY v.fecha DESC, v.id DESC");

        ArrayList<ValoracionDTO> listaValoraciones = new ArrayList<>();
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(consultaSql.toString())) {
            asignarParametros(sentencia, parametros);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    listaValoraciones.add(mapear(resultado));
                }
            }
        } catch (SQLException excepcion) {
            logger.error("Error al buscar valoraciones", excepcion);
            throw new AccesoDatosException("Error al buscar valoraciones", excepcion);
        }
        return listaValoraciones;
    }

    public ValoracionDTO buscarPorId(int id) {
        String sql = "SELECT v.id, v.id_socio, CONCAT(s.nombre, ' ', s.apellidos) AS nombre_socio, "
                + "v.id_videojuego, vj.titulo, v.puntuacion, v.comentario, v.fecha "
                + "FROM valoraciones v "
                + "JOIN socios s ON v.id_socio = s.id "
                + "JOIN videojuegos vj ON v.id_videojuego = vj.id "
                + "WHERE v.id = ?";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return mapear(resultado);
                } else {
                    return null;
                }
            }
        } catch (SQLException excepcion) {
            logger.error("Error al buscar la valoración {}", id, excepcion);
            throw new AccesoDatosException("Error al buscar la valoración", excepcion);
        }
    }

    public boolean haDevueltoVideojuego(int idSocio, int idVideojuego) {
        String sql = "SELECT COUNT(*) FROM prestamos p "
                + "JOIN copias c ON p.id_copia = c.id "
                + "WHERE p.id_socio = ? AND c.id_videojuego = ? AND p.fecha_devolucion IS NOT NULL";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idSocio);
            sentencia.setInt(2, idVideojuego);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() && resultado.getInt(1) > 0;
            }
        } catch (SQLException excepcion) {
            logger.error("Error al comprobar las devoluciones del socio {} del videojuego {}", idSocio, idVideojuego, excepcion);
            throw new AccesoDatosException("Error al comprobar las devoluciones", excepcion);
        }
    }

    public boolean existeValoracion(int idSocio, int idVideojuego) {
        String sql = "SELECT COUNT(*) FROM valoraciones WHERE id_socio = ? AND id_videojuego = ?";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idSocio);
            sentencia.setInt(2, idVideojuego);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() && resultado.getInt(1) > 0;
            }
        } catch (SQLException excepcion) {
            logger.error("Error al comprobar la valoración del socio {} al videojuego {}", idSocio, idVideojuego, excepcion);
            throw new AccesoDatosException("Error al comprobar la valoración", excepcion);
        }
    }

    public int insertar(ValoracionDTO valoracion) {
        String sql = "INSERT INTO valoraciones (id_socio, id_videojuego, puntuacion, comentario, fecha) VALUES (?, ?, ?, ?, ?)";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setInt(1, valoracion.getIdSocio());
            sentencia.setInt(2, valoracion.getIdVideojuego());
            sentencia.setDouble(3, valoracion.getPuntuacion());
            sentencia.setString(4, valoracion.getComentario());
            sentencia.setDate(5, Date.valueOf(valoracion.getFecha()));

            sentencia.executeUpdate();
            try (ResultSet clavesGeneradas = sentencia.getGeneratedKeys()) {
                if (clavesGeneradas.next()) {
                    return clavesGeneradas.getInt(1);
                } else {
                    return 0;
                }
            }
        } catch (SQLException excepcion) {
            logger.error("Error al insertar la valoración", excepcion);
            throw new AccesoDatosException("Error al insertar la valoración", excepcion);
        }
    }

    public void borrar(int id) {
        String sql = "DELETE FROM valoraciones WHERE id = ?";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            sentencia.executeUpdate();
        } catch (SQLException excepcion) {
            logger.error("Error al borrar la valoración {}", id, excepcion);
            throw new AccesoDatosException("Error al borrar la valoración", excepcion);
        }
    }

    private ValoracionDTO mapear(ResultSet resultado) throws SQLException {
        return new ValoracionDTO(
                resultado.getInt("id"),
                resultado.getInt("id_socio"),
                resultado.getString("nombre_socio"),
                resultado.getInt("id_videojuego"),
                resultado.getString("titulo"),
                resultado.getDouble("puntuacion"),
                resultado.getString("comentario"),
                resultado.getDate("fecha").toLocalDate());
    }

    public void asignarParametros(PreparedStatement sentencia, ArrayList<Object> parametros) throws SQLException {
        for (int indice = 0; indice < parametros.size(); indice++) {
            sentencia.setObject(indice + 1, parametros.get(indice));
        }
    }
}

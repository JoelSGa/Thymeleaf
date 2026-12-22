package com.aagpazos.bibliotecavideojuegospractica.service;

import com.aagpazos.bibliotecavideojuegospractica.dao.interfaces.ISocioDAO;
import com.aagpazos.bibliotecavideojuegospractica.dao.interfaces.IValoracionDAO;
import com.aagpazos.bibliotecavideojuegospractica.dao.interfaces.IVideojuegoDAO;
import com.aagpazos.bibliotecavideojuegospractica.dto.SocioDTO;
import com.aagpazos.bibliotecavideojuegospractica.dto.ValoracionDTO;
import com.aagpazos.bibliotecavideojuegospractica.dto.VideojuegoDTO;
import com.aagpazos.bibliotecavideojuegospractica.exception.ConflictoException;
import com.aagpazos.bibliotecavideojuegospractica.exception.DatosInvalidosException;
import com.aagpazos.bibliotecavideojuegospractica.exception.RecursoNoEncontradoException;
import com.aagpazos.bibliotecavideojuegospractica.exception.ReglaNegocioException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;

@Service
public class ValoracionService {
    private final IValoracionDAO valoracionDAO;
    private final ISocioDAO socioDAO;
    private final IVideojuegoDAO videojuegoDAO;

    public ValoracionService(IValoracionDAO valoracionDAO, ISocioDAO socioDAO, IVideojuegoDAO videojuegoDAO) {
        this.valoracionDAO = valoracionDAO;
        this.socioDAO = socioDAO;
        this.videojuegoDAO = videojuegoDAO;
    }

    public ArrayList<ValoracionDTO> listar(Integer idVideojuego, Integer idSocio, Integer puntuacionMinima) {
        return valoracionDAO.buscar(idVideojuego, idSocio, puntuacionMinima);
    }

    public ValoracionDTO obtener(int id) {
        ValoracionDTO valoracion = valoracionDAO.buscarPorId(id);
        if (valoracion == null) {
            throw new RecursoNoEncontradoException("Valoracion no encontrada");
        }
        return valoracion;
    }

    public ValoracionDTO registrar(ValoracionDTO peticion) {
        if (peticion == null || peticion.getIdSocio() == null || peticion.getIdVideojuego() == null) {
            throw new DatosInvalidosException("idSocio e idVideojuego son obligatorios");
        }

        SocioDTO socio = socioDAO.buscarPorId(peticion.getIdSocio());
        if (socio == null) {
            throw new RecursoNoEncontradoException("No existe el socio con id " + peticion.getIdSocio());
        }

        VideojuegoDTO videojuego = videojuegoDAO.buscarPorId(peticion.getIdVideojuego());
        if (videojuego == null) {
            throw new RecursoNoEncontradoException("No existe el videojuego con id " + peticion.getIdVideojuego());
        }

        Double puntuacion = peticion.getPuntuacion();
        if (puntuacion == null || puntuacion < 1 || puntuacion > 5) {
            throw new DatosInvalidosException("La puntuacion debe estar entre 1 y 5");
        }

        String comentario = peticion.getComentario();
        if (comentario != null) {
            comentario = comentario.trim();
            if (comentario.isEmpty()) {
                comentario = null;
            } else if (comentario.length() > 255) {
                throw new DatosInvalidosException("El comentario no puede superar los 255 caracteres");
            }
        }

        if (!Boolean.TRUE.equals(socio.isActivo())) {
            throw new ReglaNegocioException("RN-V1", "RN-V1: el socio " + socio.getId() + " no está activo");
        }

        if (!valoracionDAO.haDevueltoVideojuego(socio.getId(), videojuego.getId())) {
            throw new ReglaNegocioException("RN-V2", "RN-V2: el socio " + socio.getId() + " no ha devuelto ninguna copia de ese juego");
        }

        if (valoracionDAO.existeValoracion(socio.getId(), videojuego.getId())) {
            throw new ConflictoException("RN-V3: el socio " + socio.getId() + " ya ha valorado ese videojuego");
        }

        ValoracionDTO nuevaValoracion = new ValoracionDTO(
                null,
                socio.getId(),
                null,
                videojuego.getId(),
                null,
                puntuacion,
                comentario,
                LocalDate.now()
        );
        int idGenerado = valoracionDAO.insertar(nuevaValoracion);
        return obtener(idGenerado);
    }

    public ValoracionDTO registrarRest(ValoracionDTO peticion) {
        try {
            return registrar(peticion);
        } catch (RecursoNoEncontradoException excepcion) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, excepcion.getMessage());
        } catch (DatosInvalidosException excepcion) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, excepcion.getMessage());
        } catch (ReglaNegocioException excepcion) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, excepcion.getMessage());
        } catch (ConflictoException excepcion) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, excepcion.getMessage());
        }
    }

    public void borrar(int id) {
        obtener(id);
        valoracionDAO.borrar(id);
    }

    public void borrarRest(int id) {
        try {
            borrar(id);
        } catch (RecursoNoEncontradoException excepcion) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, excepcion.getMessage());
        }
    }
}

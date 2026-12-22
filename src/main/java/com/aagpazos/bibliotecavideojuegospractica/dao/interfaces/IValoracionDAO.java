package com.aagpazos.bibliotecavideojuegospractica.dao.interfaces;

import com.aagpazos.bibliotecavideojuegospractica.dto.ValoracionDTO;

import java.util.ArrayList;

public interface IValoracionDAO {
    ArrayList<ValoracionDTO> buscar(Integer idVideojuego, Integer idSocio, Integer puntuacionMinima);
    ValoracionDTO buscarPorId(int id);
    boolean haDevueltoVideojuego(int idSocio, int idVideojuego);
    boolean existeValoracion(int idSocio, int idVideojuego);
    int insertar(ValoracionDTO valoracion);
    void borrar(int id);
}

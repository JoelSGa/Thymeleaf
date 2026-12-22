package com.aagpazos.bibliotecavideojuegospractica.controller.rest;

import com.aagpazos.bibliotecavideojuegospractica.dto.VideojuegoDTO;
import com.aagpazos.bibliotecavideojuegospractica.service.VideojuegoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/api")
public class VideojuegoRestController {
    private final VideojuegoService videojuegoService;

    public VideojuegoRestController(VideojuegoService videojuegoService) {
        this.videojuegoService = videojuegoService;
    }

    // RF-01. Todos los filtros son opcionales y combinables.
    // Integer (no int) para que "no enviado" llegue como null y el Repository sepa que no debe filtrar.
    @GetMapping("/videojuegos")
    public ResponseEntity<ArrayList<VideojuegoDTO>> listarVideojuegos(
            @RequestParam(defaultValue = "") String titulo,
            @RequestParam(required = false) Integer idDesarrolladora,
            @RequestParam(required = false) Integer añoDesde,
            @RequestParam(required = false) Integer pegiMax,
            @RequestParam(defaultValue = "false") Boolean soloDisponibles) {

        VideojuegoDTO videojuegoFiltro = new VideojuegoDTO(titulo, idDesarrolladora, añoDesde, pegiMax, soloDisponibles);
        ArrayList<VideojuegoDTO> videojuegos = videojuegoService.listar(videojuegoFiltro);
        return new ResponseEntity<>(videojuegos, HttpStatus.OK);
    }

    // RF-02. 404 si no existe (lo lanza el Service).
    @GetMapping("/videojuegos/{id}")
    public ResponseEntity<VideojuegoDTO> buscarVideojuegoPorId(@PathVariable int id) {
        return new ResponseEntity<>(videojuegoService.obtenerRest(id), HttpStatus.OK);
    }

    // RF-03. Primero 400 (validaciones de 3.3) y después 404 (desarrolladora inexistente), en el Service.
    @PostMapping("/videojuegos")
    public ResponseEntity<VideojuegoDTO> insertarVideojuego(@RequestBody VideojuegoDTO videojuego) {
        VideojuegoDTO videojuegoInsertado = videojuegoService.crearRest(videojuego);
        return new ResponseEntity<>(videojuegoInsertado, HttpStatus.CREATED);
    }



}

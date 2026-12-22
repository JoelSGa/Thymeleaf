package com.aagpazos.bibliotecavideojuegospractica.controller.rest;

import com.aagpazos.bibliotecavideojuegospractica.dto.ValoracionDTO;
import com.aagpazos.bibliotecavideojuegospractica.service.ValoracionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/api")
public class ValoracionRestController {
    private final ValoracionService valoracionService;

    public ValoracionRestController(ValoracionService valoracionService) {
        this.valoracionService = valoracionService;
    }

    @GetMapping("/valoraciones")
    public ResponseEntity<ArrayList<ValoracionDTO>> listarValoraciones(
            @RequestParam(required = false) Integer idVideojuego,
            @RequestParam(required = false) Integer idSocio,
            @RequestParam(required = false) Integer puntuacionMinima) {
        ArrayList<ValoracionDTO> valoraciones = valoracionService.listar(idVideojuego, idSocio, puntuacionMinima);
        return new ResponseEntity<>(valoraciones, HttpStatus.OK);
    }

    @PostMapping("/valoraciones")
    public ResponseEntity<ValoracionDTO> registrarValoracion(@RequestBody ValoracionDTO peticion) {
        ValoracionDTO valoracionCreada = valoracionService.registrarRest(peticion);
        return new ResponseEntity<>(valoracionCreada, HttpStatus.CREATED);
    }

    @DeleteMapping("/valoraciones/{id}")
    public ResponseEntity<Void> borrarValoracion(@PathVariable int id) {
        valoracionService.borrarRest(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

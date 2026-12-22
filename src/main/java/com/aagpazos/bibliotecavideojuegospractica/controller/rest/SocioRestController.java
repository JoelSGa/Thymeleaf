package com.aagpazos.bibliotecavideojuegospractica.controller.rest;

import com.aagpazos.bibliotecavideojuegospractica.dto.SocioDTO;
import com.aagpazos.bibliotecavideojuegospractica.service.SocioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/api")
public class SocioRestController {
    private final SocioService socioService;

    public SocioRestController(SocioService socioService) {
        this.socioService = socioService;
    }

    // RF-04. Socios con filtros
    @GetMapping("/socios")
    public ResponseEntity<ArrayList<SocioDTO>> listarSocios(
            @RequestParam(defaultValue = "") String nombre,
            @RequestParam(defaultValue = "") String email,
            @RequestParam(required = false) Boolean activo) {

        SocioDTO socioFiltro = new SocioDTO(nombre, email, activo);
        ArrayList<SocioDTO> socios = socioService.listar(socioFiltro);
        return new ResponseEntity<>(socios, HttpStatus.OK);
    }

    // RF-05 - Un socio
    @GetMapping("/socios/{id}")
    public ResponseEntity<SocioDTO> buscarSocioPorId(@PathVariable int id) {
        return new ResponseEntity<>(socioService.obtenerRest(id), HttpStatus.OK);
    }

    // RF-06. 400 validaciones, 409 email repetido.
    @PostMapping("/socios")
    public ResponseEntity<SocioDTO> insertarSocio(@RequestBody SocioDTO socio) {
        SocioDTO socioInsertado = socioService.crearRest(socio);
        return new ResponseEntity<>(socioInsertado, HttpStatus.CREATED);
    }

    // RF-07.
    @PutMapping("/socios/{id}")
    public ResponseEntity<SocioDTO> actualizarSocio(@PathVariable int id, @RequestBody SocioDTO socio) {
        SocioDTO socioActualizado = socioService.actualizarRest(id, socio);
        return new ResponseEntity<>(socioActualizado, HttpStatus.OK);
    }

    // RF-08. 404 si no existe, 409 si tiene préstamos (lo comprueba el Service ANTES de borrar).
    @DeleteMapping("/socios/{id}")
    public ResponseEntity<Void> borrarSocio(@PathVariable int id) {
        socioService.borrarRest(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

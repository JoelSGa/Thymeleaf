package com.aagpazos.bibliotecavideojuegospractica.controller.rest;


import com.aagpazos.bibliotecavideojuegospractica.dto.CopiaDTO;
import com.aagpazos.bibliotecavideojuegospractica.dto.DesarrolladoraDTO;
import com.aagpazos.bibliotecavideojuegospractica.dto.ResumenDTO;
import com.aagpazos.bibliotecavideojuegospractica.service.DesarrolladoraService;
import com.aagpazos.bibliotecavideojuegospractica.service.PrestamoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;

@RestController
@RequestMapping("/api")
public class AuxiliaresRestController {
    private final DesarrolladoraService desarrolladoraService;
    private final PrestamoService prestamoService;

    public AuxiliaresRestController(DesarrolladoraService desarrolladoraService, PrestamoService prestamoService) {
        this.desarrolladoraService = desarrolladoraService;
        this.prestamoService = prestamoService;
    }


    //RF-13 - DESARROLLADORAS
    @GetMapping("/desarrolladoras")
    public ResponseEntity<ArrayList<DesarrolladoraDTO>> listarDesarrolladoras() {
        return new ResponseEntity<>(desarrolladoraService.listarDesarrolladoras(), HttpStatus.OK);
    }

    //R1-14 - RESUMEN
    @GetMapping("/estadisticas")
    public ResponseEntity<ResumenDTO> listarResumen() {
        return new ResponseEntity<>(prestamoService.resumen(), HttpStatus.OK);
    }


}

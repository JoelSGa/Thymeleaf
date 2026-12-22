package com.aagpazos.bibliotecavideojuegospractica.controller.rest;

import com.aagpazos.bibliotecavideojuegospractica.dto.PrestamoDTO;
import com.aagpazos.bibliotecavideojuegospractica.service.PrestamoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;


import java.time.LocalDate;
import java.util.ArrayList;

@RestController
@RequestMapping("/api")
public class PrestamoRestController {
    private final PrestamoService prestamoService;

    public PrestamoRestController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }

    // RF-09. "estado" se valida en el Service (EN_PLAZO / VENCIDO / DEVUELTO, si no 400).
    // fechaDesde con @DateTimeFormat: si llega "2026-13-45" Spring responde 400 solo.
    @Operation(summary = "Lista/busca préstamos",
            description = "Todos los filtros son opcionales y combinables. Incluye estado calculado y días de retraso")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de préstamos (vacía si no hay coincidencias)"),
            @ApiResponse(responseCode = "400", description = "Estado o fecha no válidos")
    })
    @GetMapping("/prestamos")
    public ResponseEntity<ArrayList<PrestamoDTO>> listarPrestamos(
            @Parameter(description = "Texto contenido en nombre o apellidos del socio", example = "Irene")
            @RequestParam(defaultValue = "") String socio,
            @Parameter(description = "Texto contenido en el título del juego", example = "Hollow")
            @RequestParam(defaultValue = "") String titulo,
            @Parameter(description = "EN_PLAZO, VENCIDO o DEVUELTO. Vacío = todos", example = "VENCIDO")
            @RequestParam(defaultValue = "") String estado,
            @Parameter(description = "Préstamos con fecha de préstamo >= esta fecha (YYYY-MM-DD)", example = "2026-07-01")
            @RequestParam(required = false) LocalDate fechaDesde) {

        PrestamoDTO prestamoFiltro = new PrestamoDTO(socio, titulo, estado, fechaDesde);
        ArrayList<PrestamoDTO> prestamos = prestamoService.listarRest(prestamoFiltro);
        return new ResponseEntity<>(prestamos, HttpStatus.OK);
    }

    // RF-10
    @Operation(summary = "Detalle de un préstamo")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Préstamo encontrado"),
            @ApiResponse(responseCode = "404", description = "Préstamo no encontrado")
    })
    @GetMapping("/prestamos/{id}")
    public ResponseEntity<PrestamoDTO> buscarPrestamoPorId(
            @Parameter(description = "Identificador del préstamo", example = "7", required = true)
            @PathVariable int id) {
        return new ResponseEntity<>(prestamoService.obtenerRest(id), HttpStatus.OK);
    }

    // RF-11. Orden en el Service: 404 (socio/copia) -> RN-1..RN-5 (422, la primera que falle).
    @Operation(summary = "Registra un préstamo",
            description = "Comprueba RN-1 a RN-5 en orden y calcula la fecha límite (7 días novedades, 15 resto)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Préstamo creado"),
            @ApiResponse(responseCode = "404", description = "El socio o la copia no existen"),
            @ApiResponse(responseCode = "422", description = "No se cumple una regla de negocio (RN-1 a RN-5)")
    })
    @PostMapping("/prestamos")
    public ResponseEntity<PrestamoDTO> registrarPrestamo(
            @RequestBody PrestamoDTO peticion) {
        PrestamoDTO prestamoCreado = prestamoService.registrarRest(new PrestamoDTO(peticion.getIdSocio(), peticion.getIdCopia()));
        return new ResponseEntity<>(prestamoCreado, HttpStatus.CREATED);
    }

    // RF-12. "devolucion" como subrecurso (sustantivo, nunca un verbo en la URL).
    @Operation(summary = "Devuelve un préstamo",
            description = "Calcula la multa (0,50 €/día de retraso). Si la copia vuelve dañada pasa a DAÑADO e inactiva, todo en una transacción")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Préstamo devuelto"),
            @ApiResponse(responseCode = "404", description = "Préstamo no encontrado"),
            @ApiResponse(responseCode = "409", description = "El préstamo ya estaba devuelto")
    })
    @PutMapping("/prestamos/{id}/devolucion")
    public ResponseEntity<PrestamoDTO> devolverPrestamo(
            @Parameter(description = "Identificador del préstamo", example = "7", required = true)
            @PathVariable int id,
            @Parameter(description = "Indica si la copia del préstamo está dañada")
            @RequestParam(defaultValue = "false") boolean copiaDañada) {

        PrestamoDTO prestamoDevuelto = prestamoService.devolverRest(id, copiaDañada);
        return new ResponseEntity<>(prestamoDevuelto, HttpStatus.OK);
    }

}

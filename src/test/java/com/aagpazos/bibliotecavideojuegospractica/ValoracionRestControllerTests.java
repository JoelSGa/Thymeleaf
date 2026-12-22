package com.aagpazos.bibliotecavideojuegospractica;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class ValoracionRestControllerTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void configurarMockMvc() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void endpointsExistentesResponden() throws Exception {
        mockMvc.perform(get("/api/desarrolladoras")).andExpect(status().isOk());
        mockMvc.perform(get("/api/estadisticas")).andExpect(status().isOk());
        mockMvc.perform(get("/api/videojuegos")).andExpect(status().isOk());
        mockMvc.perform(get("/api/socios")).andExpect(status().isOk());
        mockMvc.perform(get("/api/prestamos")).andExpect(status().isOk());
    }

    @Test
    void registrarConsultarDuplicarYBorrarValoracion() throws Exception {
        String cuerpoValido = """
                {
                    "idSocio": 2,
                    "idVideojuego": 14,
                    "puntuacion": 4,
                    "comentario": "Muy recomendable"
                }
                """;

        MvcResult resultado = mockMvc.perform(post("/api/valoraciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoValido))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.idSocio").value(2))
                .andExpect(jsonPath("$.nombreSocio").value("Marcos Gil Prieto"))
                .andExpect(jsonPath("$.idVideojuego").value(14))
                .andExpect(jsonPath("$.tituloVideojuego").value("Minecraft"))
                .andExpect(jsonPath("$.puntuacion").value(4.0))
                .andExpect(jsonPath("$.comentario").value("Muy recomendable"))
                .andExpect(jsonPath("$.fecha").value(LocalDate.now().toString()))
                .andReturn();

        JsonNode jsonRespuesta = objectMapper.readTree(resultado.getResponse().getContentAsString());
        int idValoracionCreada = jsonRespuesta.get("id").asInt();

        try {
            mockMvc.perform(post("/api/valoraciones")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(cuerpoValido))
                    .andExpect(status().isConflict())
                    .andExpect(status().reason(containsString("RN-V3")));
        } finally {
            mockMvc.perform(delete("/api/valoraciones/" + idValoracionCreada))
                    .andExpect(status().isNoContent())
                    .andExpect(content().string(""));
        }

        mockMvc.perform(delete("/api/valoraciones/" + idValoracionCreada))
                .andExpect(status().isNotFound());
    }

    @Test
    void registrarValoracionSinComentarioYComentarioVacio() throws Exception {
        String cuerpoSinComentario = """
                {
                    "idSocio": 2,
                    "idVideojuego": 14,
                    "puntuacion": 5
                }
                """;

        MvcResult resultadoSinComentario = mockMvc.perform(post("/api/valoraciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoSinComentario))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.comentario").value(nullValue()))
                .andExpect(jsonPath("$.fecha").value(LocalDate.now().toString()))
                .andReturn();

        int idCreadoPrimero = objectMapper.readTree(resultadoSinComentario.getResponse().getContentAsString()).get("id").asInt();
        mockMvc.perform(delete("/api/valoraciones/" + idCreadoPrimero))
                .andExpect(status().isNoContent());

        String cuerpoComentarioVacio = """
                {
                    "idSocio": 2,
                    "idVideojuego": 14,
                    "puntuacion": 3,
                    "comentario": "   "
                }
                """;

        MvcResult resultadoVacio = mockMvc.perform(post("/api/valoraciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoComentarioVacio))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.comentario").value(nullValue()))
                .andReturn();

        int idCreadoSegundo = objectMapper.readTree(resultadoVacio.getResponse().getContentAsString()).get("id").asInt();
        mockMvc.perform(delete("/api/valoraciones/" + idCreadoSegundo))
                .andExpect(status().isNoContent());
    }

    @Test
    void validacionesYOrdenDeErroresAlRegistrar() throws Exception {
        String socioInexistente = """
                {
                    "idSocio": 9999,
                    "idVideojuego": 9999,
                    "puntuacion": 99
                }
                """;
        mockMvc.perform(post("/api/valoraciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(socioInexistente))
                .andExpect(status().isNotFound());

        String videojuegoInexistente = """
                {
                    "idSocio": 2,
                    "idVideojuego": 9999,
                    "puntuacion": 99
                }
                """;
        mockMvc.perform(post("/api/valoraciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(videojuegoInexistente))
                .andExpect(status().isNotFound());

        String puntuacionFueraDeRangoAntesQueRnV1 = """
                {
                    "idSocio": 6,
                    "idVideojuego": 1,
                    "puntuacion": 6
                }
                """;
        mockMvc.perform(post("/api/valoraciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(puntuacionFueraDeRangoAntesQueRnV1))
                .andExpect(status().isBadRequest());

        String puntuacionCero = """
                {
                    "idSocio": 2,
                    "idVideojuego": 14,
                    "puntuacion": 0
                }
                """;
        mockMvc.perform(post("/api/valoraciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(puntuacionCero))
                .andExpect(status().isBadRequest());

        String socioInactivoRnV1 = """
                {
                    "idSocio": 6,
                    "idVideojuego": 1,
                    "puntuacion": 4
                }
                """;
        mockMvc.perform(post("/api/valoraciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(socioInactivoRnV1))
                .andExpect(status().isUnprocessableContent())
                .andExpect(status().reason(containsString("RN-V1")));

        String sinDevolucionRnV2 = """
                {
                    "idSocio": 2,
                    "idVideojuego": 6,
                    "puntuacion": 4
                }
                """;
        mockMvc.perform(post("/api/valoraciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(sinDevolucionRnV2))
                .andExpect(status().isUnprocessableContent())
                .andExpect(status().reason(containsString("RN-V2")));
    }

    @Test
    void listarValoracionesConFiltrosYOrden() throws Exception {
        mockMvc.perform(get("/api/valoraciones"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)))
                .andExpect(jsonPath("$[0].id").value(5))
                .andExpect(jsonPath("$[1].id").value(4))
                .andExpect(jsonPath("$[2].id").value(3))
                .andExpect(jsonPath("$[3].id").value(2))
                .andExpect(jsonPath("$[4].id").value(1));

        mockMvc.perform(get("/api/valoraciones").param("idVideojuego", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(2))
                .andExpect(jsonPath("$[1].id").value(1));

        mockMvc.perform(get("/api/valoraciones").param("idSocio", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(3))
                .andExpect(jsonPath("$[1].id").value(1));

        mockMvc.perform(get("/api/valoraciones").param("puntuacionMinima", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(5))
                .andExpect(jsonPath("$[1].id").value(1));

        mockMvc.perform(get("/api/valoraciones")
                        .param("idVideojuego", "3")
                        .param("idSocio", "2")
                        .param("puntuacionMinima", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(1));

        mockMvc.perform(get("/api/valoraciones").param("idVideojuego", "9999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(delete("/api/valoraciones/9999"))
                .andExpect(status().isNotFound());
    }
}

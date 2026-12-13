package co.com.unisabana.saludo;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
        "saludo.entorno=pruebas",
        "saludo.version=9.9.9",
        "saludo.pod=pod-de-prueba"
})
@AutoConfigureMockMvc
class SaludoControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void holaRespondeConLosDatosDelDespliegue() throws Exception {
        mvc.perform(get("/hola"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Hola"))
                .andExpect(jsonPath("$.version").value("9.9.9"))
                .andExpect(jsonPath("$.entorno").value("pruebas"))
                .andExpect(jsonPath("$.pod").value("pod-de-prueba"));
    }

    @Test
    void chaoSeDespide() throws Exception {
        mvc.perform(get("/chao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Chao"));
    }

    @Test
    void lasRutasDeLasSondasExisten() throws Exception {
        mvc.perform(get("/actuator/health/liveness")).andExpect(status().isOk());
        mvc.perform(get("/actuator/health/readiness")).andExpect(status().isOk());
    }
}

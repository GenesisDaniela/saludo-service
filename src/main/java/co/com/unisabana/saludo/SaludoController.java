package co.com.unisabana.saludo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SaludoController {

    private final SaludoProperties propiedades;

    public SaludoController(SaludoProperties propiedades) {
        this.propiedades = propiedades;
    }

    @GetMapping("/hola")
    public Saludo hola() {
        return responder("Hola");
    }

    @GetMapping("/chao")
    public Saludo chao() {
        return responder("Chao");
    }

    private Saludo responder(String mensaje) {
        return new Saludo(mensaje, propiedades.version(), propiedades.entorno(), propiedades.pod());
    }
}

package ec.rmdetalles.catalogo.api;

import ec.rmdetalles.catalogo.config.NegocioContext;
import ec.rmdetalles.catalogo.repository.ConfiguracionNegocioRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/catalogo/configuracion")
public class CatalogoConfiguracionController {
    private final ConfiguracionNegocioRepository configuraciones;

    public CatalogoConfiguracionController(ConfiguracionNegocioRepository configuraciones) {
        this.configuraciones = configuraciones;
    }

    @GetMapping
    public CatalogoConfiguracionResponse obtener() {
        String valor = configuraciones.buscarValor(
                NegocioContext.getRequired(), "catalogo.destacados.max_productos"
        ).orElseThrow(() -> new IllegalStateException(
                "Falta configurar catalogo.destacados.max_productos para el negocio."));
        try {
            int maximo = Integer.parseInt(valor);
            if (maximo <= 0) {
                throw new IllegalStateException("El máximo de destacados debe ser un entero positivo.");
            }
            return new CatalogoConfiguracionResponse(maximo);
        } catch (NumberFormatException exception) {
            throw new IllegalStateException("El máximo de destacados debe ser un entero positivo.", exception);
        }
    }
}

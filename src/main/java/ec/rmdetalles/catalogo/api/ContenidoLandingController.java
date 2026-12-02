package ec.rmdetalles.catalogo.api;

import ec.rmdetalles.catalogo.service.ContenidoLandingService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/catalogo/contenido")
public class ContenidoLandingController {
    private final ContenidoLandingService servicio;
    public ContenidoLandingController(ContenidoLandingService servicio){this.servicio=servicio;}
    @GetMapping public ContenidoLandingResponse actual(){return servicio.actual();}
}

package ec.rmdetalles.catalogo.api;

import java.util.List;

public record ContenidoLandingResponse(TemporadaLandingResponse temporada,List<PromocionLandingResponse> promociones) { }

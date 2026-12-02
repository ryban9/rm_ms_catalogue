package ec.rmdetalles.catalogo.api;

import java.math.BigDecimal;
import java.util.UUID;

public record PromocionLandingResponse(UUID id,UUID temporadaId,String temporadaNombre,String titulo,
        String descripcion,String botonTexto,BigDecimal precioPromocional,int orden,boolean publicado,String imagen,boolean permanente) { }

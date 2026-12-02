package ec.rmdetalles.catalogo.api;

import java.time.LocalDate;
import java.util.UUID;

public record TemporadaLandingResponse(UUID id,String nombre,String etiqueta,String titulo,String tituloAcento,
        String descripcion,String botonTexto,String destino,String tema,LocalDate desde,LocalDate hasta,
        int prioridad,boolean publicado,String imagenPrincipal,String imagenSecundaria) { }

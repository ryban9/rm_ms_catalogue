package ec.rmdetalles.catalogo.service;

import ec.rmdetalles.catalogo.api.*;
import ec.rmdetalles.catalogo.config.NegocioContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
public class ContenidoLandingService {
    private final JdbcTemplate jdbc;
    private final String url,bucket;
    public ContenidoLandingService(JdbcTemplate jdbc,@Value("${app.supabase.url}") String url,
            @Value("${app.supabase.storage-bucket}") String bucket){this.jdbc=jdbc;this.url=url.replaceAll("/+$","");this.bucket=bucket;}

    @Transactional(readOnly=true)
    public ContenidoLandingResponse actual() {
        UUID negocio=NegocioContext.getRequired();
        var temporadas=jdbc.query("""
            SELECT * FROM rm_detalles.temporadas_landing
            WHERE negocio_id=? AND publicado=TRUE AND imagen_principal IS NOT NULL
              AND (now() AT TIME ZONE 'America/Guayaquil')::date BETWEEN desde AND hasta
            ORDER BY prioridad DESC,actualizado_en DESC,id LIMIT 1
            """,(rs,i)->new TemporadaLandingResponse(rs.getObject("id",UUID.class),rs.getString("nombre"),rs.getString("etiqueta"),
                rs.getString("titulo"),rs.getString("titulo_acento"),rs.getString("descripcion"),rs.getString("boton_texto"),
                rs.getString("destino"),rs.getString("tema"),rs.getDate("desde").toLocalDate(),rs.getDate("hasta").toLocalDate(),
                rs.getInt("prioridad"),true,foto(rs.getString("imagen_principal")),foto(rs.getString("imagen_secundaria"))),negocio);
        var temporada=temporadas.isEmpty()?null:temporadas.getFirst();
        var promociones=jdbc.query("""
            SELECT p.*,coalesce(t.nombre,'Todo el año') AS temporada_nombre FROM rm_detalles.promociones_landing p
            LEFT JOIN rm_detalles.temporadas_landing t ON t.id=p.temporada_id AND t.negocio_id=p.negocio_id
            WHERE p.negocio_id=? AND p.publicado=TRUE AND (p.permanente=TRUE OR (p.temporada_id=? AND p.imagen IS NOT NULL))
            ORDER BY p.permanente DESC,p.orden,p.id LIMIT 12
            """,(rs,i)->new PromocionLandingResponse(rs.getObject("id",UUID.class),rs.getObject("temporada_id",UUID.class),
                rs.getString("temporada_nombre"),rs.getString("titulo"),rs.getString("descripcion"),rs.getString("boton_texto"),
                rs.getBigDecimal("precio_promocional"),rs.getInt("orden"),true,foto(rs.getString("imagen")),rs.getBoolean("permanente")),negocio,temporada==null?null:temporada.id());
        return new ContenidoLandingResponse(temporada,promociones);
    }

    private String foto(String ruta){return ruta==null?null:url+"/storage/v1/object/public/"+bucket+"/"+ruta;}
}

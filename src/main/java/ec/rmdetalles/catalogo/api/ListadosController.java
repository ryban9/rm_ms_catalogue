package ec.rmdetalles.catalogo.api;
import ec.rmdetalles.catalogo.config.NegocioContext;
import ec.rmdetalles.catalogo.service.PaginacionJdbc;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import ec.rmdetalles.catalogo.service.ProductoService;
import ec.rmdetalles.catalogo.repository.CategoriaRepository;
@RestController
@Transactional(readOnly=true)
public class ListadosController {
private final PaginacionJdbc paginas;private final ProductoService productos;private final CategoriaRepository categorias;
public ListadosController(PaginacionJdbc paginas,ProductoService productos,CategoriaRepository categorias){this.paginas=paginas;this.productos=productos;this.categorias=categorias;}

@GetMapping("/api/v1/productos/{id}")
public ProductoResponse producto(@PathVariable UUID id){return productos.obtenerAdministracion(id);}
@GetMapping("/api/v1/categorias/{id}")
public CategoriaResponse categoria(@PathVariable UUID id){return CategoriaResponse.from(categorias.findByIdAndNegocio_Id(id,NegocioContext.getRequired()).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND,"No se encontró la categoría.")));}
@GetMapping("/api/v1/productos/pagina")
public Pagina<ProductoResponse> productos(@RequestParam Map<String,String> consulta){return productosPagina(consulta,false);}
@GetMapping("/api/v1/catalogo/productos/pagina")
public Pagina<ProductoResponse> catalogo(@RequestParam Map<String,String> consulta){return productosPagina(consulta,true);}
private Pagina<ProductoResponse> productosPagina(Map<String,String> consulta,boolean publico){
 var f=paginas.filtro("FROM rm_detalles.productos p LEFT JOIN rm_detalles.categorias c ON c.id=p.categoria_id AND c.negocio_id=p.negocio_id","p.negocio_id=?",List.of(NegocioContext.getRequired()),consulta)
 .texto("p.nombre","p.codigo").uuid("categoria","p.categoria_id").fechas("p.creado_en");
 String categoriasFiltro=f.valor("categorias");
 if(!categoriasFiltro.isEmpty()){
  String[] codigos=categoriasFiltro.split(",",-1);
  if(codigos.length>100)throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST,"Selecciona hasta 100 categorías.");
  List<UUID> ids;
  try{ids=Arrays.stream(codigos).map(String::trim).map(UUID::fromString).distinct().toList();}
  catch(IllegalArgumentException ex){throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST,"Una de las categorías seleccionadas no es válida.");}
  f.condicion("p.categoria_id IN ("+String.join(",",Collections.nCopies(ids.size(),"?"))+")",ids.toArray());
 }
 if(publico)f.condicion("p.activo=TRUE AND p.publicado=TRUE AND (c.id IS NULL OR c.activa=TRUE)");
 switch(f.valor("estado")){
 case "activos"->f.condicion("p.activo=TRUE");case "publicados"->f.condicion("p.activo=TRUE AND p.publicado=TRUE");
 case "borradores"->f.condicion("p.activo=TRUE AND p.publicado=FALSE");case "inactivos"->f.condicion("p.activo=FALSE");
 case "destacados"->f.condicion("p.activo=TRUE AND p.publicado=TRUE AND p.destacado=TRUE");default->{} }
 return f.pagina("p.id","p.nombre,p.id",publico?productos::obtenerPublicado:productos::obtenerAdministracion,
 "count(*) FILTER(WHERE p.activo AND p.publicado) AS \"publicados\",count(*) FILTER(WHERE p.activo AND p.publicado AND p.destacado) AS \"destacados\"");
}
@GetMapping({"/api/v1/categorias/pagina","/api/v1/catalogo/categorias/pagina"})
public Pagina<CategoriaResponse> categorias(@RequestParam Map<String,String> consulta,jakarta.servlet.http.HttpServletRequest request){
 var f=paginas.filtro("FROM rm_detalles.categorias c","c.negocio_id=?",List.of(NegocioContext.getRequired()),consulta).texto("c.nombre","c.descripcion").fechas("c.creado_en");
 if(request.getRequestURI().startsWith("/api/v1/catalogo/")||f.valor("estado").equals("activas")||f.valor("estado").equals("activos"))f.condicion("c.activa=TRUE");
 if(!request.getRequestURI().startsWith("/api/v1/catalogo/")&&(f.valor("estado").equals("inactivas")||f.valor("estado").equals("inactivos")))f.condicion("c.activa=FALSE");
 return f.pagina("c.id","c.nombre,c.id",id->categoria(id),"count(*) FILTER(WHERE c.activa) AS \"activas\"");
}
}

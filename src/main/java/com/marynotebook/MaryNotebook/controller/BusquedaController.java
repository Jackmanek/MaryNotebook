package com.marynotebook.MaryNotebook.controller;

@RestController
@RequestMapping("/api/v1/buscar")
@CrossOrigin(origins = "*")
@Validated
@Slf4j
public class BusquedaController {

    private final BusquedaService busquedaService;
    private final JwtTokenProvider tokenProvider;

    public BusquedaController(BusquedaService busquedaService, JwtTokenProvider tokenProvider) {
        this.busquedaService = busquedaService;
        this.tokenProvider = tokenProvider;
    }

    /**
     * Búsqueda general de recuerdos
     */
    @GetMapping("/recuerdos")
    public ResponseEntity<ApiResponse<List<RecuerdoDTO>>> buscarRecuerdos(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest request) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(request);

            List<RecuerdoDTO> resultados = busquedaService.buscarRecuerdos(usuarioId, query, page, size);

            return ResponseEntity.ok(ApiResponse.success(resultados,
                    "Búsqueda completada. Encontrados: " + resultados.size() + " recuerdos"));

        } catch (Exception e) {
            log.error("Error en búsqueda de recuerdos", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error en la búsqueda: " + e.getMessage()));
        }
    }

    /**
     * Búsqueda por rango de fechas
     */
    @GetMapping("/fechas")
    public ResponseEntity<ApiResponse<List<RecuerdoDTO>>> buscarPorFechas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            HttpServletRequest request) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(request);

            List<RecuerdoDTO> resultados = busquedaService.buscarPorRangoFechas(usuarioId, desde, hasta);

            return ResponseEntity.ok(ApiResponse.success(resultados,
                    "Recuerdos encontrados en el rango de fechas. Total: " + resultados.size()));

        } catch (Exception e) {
            log.error("Error en búsqueda por fechas", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error en búsqueda por fechas: " + e.getMessage()));
        }
    }

    /**
     * Búsqueda por múltiples categorías
     */
    @PostMapping("/categorias")
    public ResponseEntity<ApiResponse<List<RecuerdoDTO>>> buscarPorCategorias(
            @RequestBody List<Long> categoriaIds,
            HttpServletRequest request) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(request);

            List<RecuerdoDTO> resultados = busquedaService.buscarPorCategorias(usuarioId, categoriaIds);

            return ResponseEntity.ok(ApiResponse.success(resultados,
                    "Recuerdos encontrados por categorías. Total: " + resultados.size()));

        } catch (Exception e) {
            log.error("Error en búsqueda por categorías", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error en búsqueda por categorías: " + e.getMessage()));
        }
    }

    private Long obtenerUsuarioIdDelToken(HttpServletRequest request) {
        String token = tokenProvider.resolveToken(request);
        if (token != null && tokenProvider.validateToken(token)) {
            return tokenProvider.getUserIdFromToken(request);
        }
        throw new IllegalArgumentException("Token inválido o no proporcionado");
    }
}

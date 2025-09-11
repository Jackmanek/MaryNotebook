package com.marynotebook.MaryNotebook.service;

@Service
@Transactional
@Slf4j
public class ImagenService {

    private final ImagenRecuerdoRepository imagenRepository;
    private final RecuerdoRepository recuerdoRepository;
    private final StorageService storageService;
    private final ModelMapper modelMapper;

    public ImagenService(ImagenRecuerdoRepository imagenRepository,
                         RecuerdoRepository recuerdoRepository,
                         StorageService storageService,
                         ModelMapper modelMapper) {
        this.imagenRepository = imagenRepository;
        this.recuerdoRepository = recuerdoRepository;
        this.storageService = storageService;
        this.modelMapper = modelMapper;
    }

    /**
     * Subir imagen a un recuerdo
     */
    public ImagenRecuerdoDTO subirImagen(Long usuarioId, Long recuerdoId, MultipartFile archivo, String descripcion, Boolean esPrincipal) {
        // Verificar que el recuerdo pertenece al usuario
        Recuerdo recuerdo = recuerdoRepository.findById(recuerdoId)
                .orElseThrow(() -> new IllegalArgumentException("Recuerdo no encontrado"));

        if (!recuerdo.getUsuario().getId().equals(usuarioId)) {
            throw new IllegalArgumentException("Recuerdo no pertenece al usuario");
        }

        // Validar archivo
        validarArchivo(archivo);

        // Si es imagen principal, desmarcar la anterior
        if (esPrincipal) {
            desmarcarImagenPrincipalAnterior(recuerdoId);
        }

        try {
            // Guardar archivo
            String rutaArchivo = storageService.guardarImagen(archivo, usuarioId, recuerdoId);

            // Calcular siguiente orden
            List<ImagenRecuerdo> imagenesExistentes = imagenRepository.findByRecuerdoIdOrderByOrdenVisualizacion(recuerdoId);
            int siguienteOrden = imagenesExistentes.size() + 1;

            // Crear entidad imagen
            ImagenRecuerdo imagen = ImagenRecuerdo.builder()
                    .nombreArchivo(archivo.getOriginalFilename())
                    .rutaArchivo(rutaArchivo)
                    .tipoMime(archivo.getContentType())
                    .tamanio(archivo.getSize())
                    .descripcion(descripcion)
                    .esPrincipal(esPrincipal)
                    .ordenVisualizacion(siguienteOrden)
                    .recuerdo(recuerdo)
                    .build();

            ImagenRecuerdo imagenGuardada = imagenRepository.save(imagen);
            log.info("Imagen guardada con éxito: {} para recuerdo: {}", imagenGuardada.getId(), recuerdoId);

            return modelMapper.map(imagenGuardada, ImagenRecuerdoDTO.class);

        } catch (Exception e) {
            log.error("Error al guardar imagen para recuerdo: {}", recuerdoId, e);
            throw new RuntimeException("Error al procesar la imagen", e);
        }
    }

    /**
     * Obtener todas las imágenes de un recuerdo
     */
    @Transactional(readOnly = true)
    public List<ImagenRecuerdoDTO> obtenerImagenesRecuerdo(Long usuarioId, Long recuerdoId) {
        // Verificar pertenencia del recuerdo
        Recuerdo recuerdo = recuerdoRepository.findById(recuerdoId)
                .orElseThrow(() -> new IllegalArgumentException("Recuerdo no encontrado"));

        if (!recuerdo.getUsuario().getId().equals(usuarioId)) {
            throw new IllegalArgumentException("Recuerdo no pertenece al usuario");
        }

        List<ImagenRecuerdo> imagenes = imagenRepository.findByRecuerdoIdOrderByOrdenVisualizacion(recuerdoId);

        return imagenes.stream()
                .map(imagen -> modelMapper.map(imagen, ImagenRecuerdoDTO.class))
                .collect(Collectors.toList());
    }

    /**
     * Establecer imagen como principal
     */
    public ImagenRecuerdoDTO establecerImagenPrincipal(Long usuarioId, Long recuerdoId, Long imagenId) {
        // Verificar pertenencia
        ImagenRecuerdo imagen = verificarPerteneciaimagen(usuarioId, recuerdoId, imagenId);

        // Desmarcar imagen principal anterior
        desmarcarImagenPrincipalAnterior(recuerdoId);

        // Marcar nueva imagen como principal
        imagen.setEsPrincipal(true);
        ImagenRecuerdo imagenActualizada = imagenRepository.save(imagen);

        return modelMapper.map(imagenActualizada, ImagenRecuerdoDTO.class);
    }

    /**
     * Reordenar imágenes
     */
    public List<ImagenRecuerdoDTO> reordenarImagenes(Long usuarioId, Long recuerdoId, List<Long> nuevoOrden) {
        // Verificar que el recuerdo pertenece al usuario
        Recuerdo recuerdo = recuerdoRepository.findById(recuerdoId)
                .orElseThrow(() -> new IllegalArgumentException("Recuerdo no encontrado"));

        if (!recuerdo.getUsuario().getId().equals(usuarioId)) {
            throw new IllegalArgumentException("Recuerdo no pertenece al usuario");
        }

        List<ImagenRecuerdo> imagenes = imagenRepository.findByRecuerdoIdOrderByOrdenVisualizacion(recuerdoId);

        // Validar que todas las imágenes pertenecen al recuerdo
        Set<Long> imagenesIds = imagenes.stream().map(ImagenRecuerdo::getId).collect(Collectors.toSet());
        if (!imagenesIds.equals(new HashSet<>(nuevoOrden))) {
            throw new IllegalArgumentException("Lista de imágenes no coincide");
        }

        // Reordenar
        for (int i = 0; i < nuevoOrden.size(); i++) {
            Long imagenId = nuevoOrden.get(i);
            ImagenRecuerdo imagen = imagenes.stream()
                    .filter(img -> img.getId().equals(imagenId))
                    .findFirst()
                    .orElseThrow();

            imagen.setOrdenVisualizacion(i + 1);
        }

        List<ImagenRecuerdo> imagenesActualizadas = imagenRepository.saveAll(imagenes);

        return imagenesActualizadas.stream()
                .map(imagen -> modelMapper.map(imagen, ImagenRecuerdoDTO.class))
                .collect(Collectors.toList());
    }

    /**
     * Eliminar imagen
     */
    public void eliminarImagen(Long usuarioId, Long recuerdoId, Long imagenId) {
        ImagenRecuerdo imagen = verificarPerteneciaimagen(usuarioId, recuerdoId, imagenId);

        try {
            // Eliminar archivo físico
            storageService.eliminarImagen(imagen.getRutaArchivo());

            // Eliminar registro de BD
            imagenRepository.delete(imagen);

            log.info("Imagen eliminada correctamente: {}", imagenId);

        } catch (Exception e) {
            log.error("Error al eliminar imagen: {}", imagenId, e);
            throw new RuntimeException("Error al eliminar la imagen", e);
        }
    }

    // Métodos auxiliares
    private void validarArchivo(MultipartFile archivo) {
        if (archivo.isEmpty()) {
            throw new IllegalArgumentException("El archivo está vacío");
        }

        if (archivo.getSize() > 10 * 1024 * 1024) { // 10MB
            throw new IllegalArgumentException("El archivo es demasiado grande (máximo 10MB)");
        }

        String contentType = archivo.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("El archivo debe ser una imagen");
        }
    }

    private void desmarcarImagenPrincipalAnterior(Long recuerdoId) {
        Optional<ImagenRecuerdo> imagenPrincipalAnterior = imagenRepository.findByRecuerdoIdAndEsPrincipalTrue(recuerdoId);
        if (imagenPrincipalAnterior.isPresent()) {
            ImagenRecuerdo imagen = imagenPrincipalAnterior.get();
            imagen.setEsPrincipal(false);
            imagenRepository.save(imagen);
        }
    }

    private ImagenRecuerdo verificarPerteneciaimagen(Long usuarioId, Long recuerdoId, Long imagenId) {
        ImagenRecuerdo imagen = imagenRepository.findById(imagenId)
                .orElseThrow(() -> new IllegalArgumentException("Imagen no encontrada"));

        if (!imagen.getRecuerdo().getId().equals(recuerdoId) ||
                !imagen.getRecuerdo().getUsuario().getId().equals(usuarioId)) {
            throw new IllegalArgumentException("Imagen no pertenece al usuario o recuerdo");
        }

        return imagen;
    }
}

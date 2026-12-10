package com.microservicioHSest.api.controller;

import com.microservicioHSest.api.dto.ApiResponse;
import com.microservicioHSest.api.dto.PageResponse;
import com.microservicioHSest.api.exception.BadRequestException;
import com.microservicioHSest.api.model.Cerdo;
import com.microservicioHSest.api.service.CerdoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cerdos")
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})
public class CerdoController {

    private static final Logger logger = LoggerFactory.getLogger(CerdoController.class);

    private final CerdoService cerdoService;

    public CerdoController(CerdoService cerdoService) {
        this.cerdoService = cerdoService;
    }

    /**
     * Endpoint para consultar cerdos con paginación.
     *
     * @param page Número de página (base 0, por defecto 0)
     * @param size Cantidad de elementos por página (por defecto 10)
     * @return ResponseEntity con ApiResponse conteniendo la lista paginada y metadatos
     */
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<Cerdo>>> consultarCerdos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        logger.info("Recibida petición GET /api/cerdos?page={}&size={}", page, size);

        try {
            PageResponse<Cerdo> resultado = cerdoService.consultarCerdos(page, size);
            logger.info("Consulta de cerdos realizada con éxito para la página {} y tamaño {}", page, size);
            return ResponseEntity.ok(ApiResponse.success("Consulta de cerdos realizada exitosamente", resultado));
        } catch (BadRequestException e) {
            logger.warn("Error 400 Bad Request en consultarCerdos: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(HttpStatus.BAD_REQUEST.value(), e.getMessage()));
        } catch (Exception e) {
            logger.error("Error 500 Internal Server Error en consultarCerdos: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error interno al procesar la consulta de cerdos: " + e.getMessage()));
        }
    }

    /**
     * Endpoint para consultar un cerdo por su ID.
     *
     * @param id Identificador numérico del cerdo
     * @return ResponseEntity con ApiResponse conteniendo el cerdo encontrado
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Cerdo>> consultarCerdoPorId(@PathVariable int id) {
        logger.info("Recibida petición GET /api/cerdos/{}", id);

        try {
            Cerdo cerdo = cerdoService.consultarCerdoPorId(id);
            logger.info("Cerdo con ID {} consultado exitosamente", id);
            return ResponseEntity.ok(ApiResponse.success("Cerdo encontrado exitosamente", cerdo));
        } catch (BadRequestException e) {
            logger.warn("Error 400 Bad Request en consultarCerdoPorId con id={}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(HttpStatus.BAD_REQUEST.value(), e.getMessage()));
        } catch (Exception e) {
            logger.error("Error 500 Internal Server Error en consultarCerdoPorId con id={}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error interno al consultar el cerdo con ID " + id + ": " + e.getMessage()));
        }
    }

    /**
     * Endpoint para crear un nuevo cerdo.
     *
     * @param cerdo Datos del cerdo a crear
     * @return ResponseEntity con ApiResponse conteniendo el cerdo creado
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Cerdo>> crearCerdo(@RequestBody Cerdo cerdo) {
        logger.info("Recibida petición POST /api/cerdos");

        try {
            Cerdo creado = cerdoService.crearCerdo(cerdo);
            logger.info("Cerdo creado exitosamente con ID {}", creado.getId());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse<>(HttpStatus.CREATED.value(), "Cerdo creado exitosamente", creado));
        } catch (BadRequestException e) {
            logger.warn("Error 400 Bad Request en crearCerdo: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(HttpStatus.BAD_REQUEST.value(), e.getMessage()));
        } catch (Exception e) {
            logger.error("Error 500 Internal Server Error en crearCerdo: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error interno al crear el cerdo: " + e.getMessage()));
        }
    }

    /**
     * Endpoint para actualizar un cerdo existente por su ID.
     *
     * @param id Identificador numérico del cerdo
     * @param cerdo Nuevos datos del cerdo
     * @return ResponseEntity con ApiResponse conteniendo el cerdo actualizado
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Cerdo>> actualizarCerdo(@PathVariable int id, @RequestBody Cerdo cerdo) {
        logger.info("Recibida petición PUT /api/cerdos/{}", id);

        try {
            Cerdo actualizado = cerdoService.actualizarCerdo(id, cerdo);
            logger.info("Cerdo con ID {} actualizado exitosamente", id);
            return ResponseEntity.ok(ApiResponse.success("Cerdo con ID " + id + " actualizado exitosamente", actualizado));
        } catch (BadRequestException e) {
            logger.warn("Error 400 Bad Request en actualizarCerdo con id={}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(HttpStatus.BAD_REQUEST.value(), e.getMessage()));
        } catch (Exception e) {
            logger.error("Error 500 Internal Server Error en actualizarCerdo con id={}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error interno al actualizar el cerdo con ID " + id + ": " + e.getMessage()));
        }
    }

    /**
     * Endpoint para eliminar un cerdo por su ID.
     *
     * @param id Identificador numérico del cerdo
     * @return ResponseEntity con ApiResponse indicando el resultado de la eliminación
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminarCerdo(@PathVariable int id) {
        logger.info("Recibida petición DELETE /api/cerdos/{}", id);

        try {
            cerdoService.eliminarCerdo(id);
            logger.info("Cerdo con ID {} eliminado exitosamente desde el controlador", id);
            return ResponseEntity.ok(ApiResponse.success("Cerdo con ID " + id + " eliminado exitosamente", null));
        } catch (BadRequestException e) {
            logger.warn("Error 400 Bad Request en eliminarCerdo con id={}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(HttpStatus.BAD_REQUEST.value(), e.getMessage()));
        } catch (Exception e) {
            logger.error("Error 500 Internal Server Error en eliminarCerdo con id={}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error interno al eliminar el cerdo con ID " + id + ": " + e.getMessage()));
        }
    }
}

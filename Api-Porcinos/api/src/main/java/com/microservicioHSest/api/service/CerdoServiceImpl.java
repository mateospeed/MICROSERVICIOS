package com.microservicioHSest.api.service;

import com.microservicioHSest.api.dto.PageResponse;
import com.microservicioHSest.api.exception.BadRequestException;
import com.microservicioHSest.api.model.Cerdo;
import com.microservicioHSest.api.repository.CerdoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CerdoServiceImpl implements CerdoService {

    private static final Logger logger = LoggerFactory.getLogger(CerdoServiceImpl.class);

    private final CerdoRepository cerdoRepository;

    public CerdoServiceImpl(CerdoRepository cerdoRepository) {
        this.cerdoRepository = cerdoRepository;
    }

    @Override
    public PageResponse<Cerdo> consultarCerdos(int page, int size) {
        logger.info("Iniciando consulta paginada de cerdos - Página: {}, Tamaño: {}", page, size);

        // Validación de parámetros para código 400
        if (page < 0) {
            logger.warn("Parámetro inválido: página negativa ({})", page);
            throw new BadRequestException("El número de página no puede ser menor a 0.");
        }

        if (size <= 0) {
            logger.warn("Parámetro inválido: tamaño menor o igual a cero ({})", size);
            throw new BadRequestException("El tamaño de página debe ser un número mayor a 0.");
        }

        try {
            List<Cerdo> cerdos = cerdoRepository.findAll(page, size);
            long total = cerdoRepository.count();

            logger.info("Consulta paginada exitosa. Se encontraron {} cerdos de un total de {}.", cerdos.size(), total);
            return new PageResponse<>(cerdos, page, size, total);
        } catch (DataAccessException e) {
            logger.error("Error de acceso a datos al consultar cerdos paginados: {}", e.getMessage(), e);
            throw new RuntimeException("Error en la base de datos al consultar los cerdos: " + e.getMostSpecificCause().getMessage(), e);
        } catch (Exception e) {
            logger.error("Error inesperado al consultar cerdos paginados: {}", e.getMessage(), e);
            throw new RuntimeException("Error inesperado en el servidor al consultar los cerdos.", e);
        }
    }

    @Override
    public Cerdo consultarCerdoPorId(int id) {
        logger.info("Iniciando consulta del cerdo con ID: {}", id);

        if (id <= 0) {
            logger.warn("Parámetro de ID inválido: {}", id);
            throw new BadRequestException("El ID del cerdo debe ser un entero positivo mayor a 0.");
        }

        try {
            return cerdoRepository.findById(id)
                    .orElseThrow(() -> {
                        logger.warn("No se encontró ningún cerdo con el ID: {}", id);
                        return new BadRequestException("No existe ningún cerdo con el ID " + id + ".");
                    });
        } catch (BadRequestException e) {
            throw e;
        } catch (DataAccessException e) {
            logger.error("Error de acceso a datos al consultar el cerdo con ID {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Error en la base de datos al consultar el cerdo: " + e.getMostSpecificCause().getMessage(), e);
        } catch (Exception e) {
            logger.error("Error inesperado al consultar el cerdo con ID {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Error inesperado en el servidor al consultar el cerdo.", e);
        }
    }

    @Override
    public Cerdo crearCerdo(Cerdo cerdo) {
        logger.info("Iniciando creación de cerdo");
        validarCerdo(cerdo);

        try {
            Cerdo creado = cerdoRepository.save(cerdo);
            logger.info("Cerdo creado exitosamente con ID: {}", creado.getId());
            return creado;
        } catch (DataAccessException e) {
            logger.error("Error de acceso a datos al crear el cerdo: {}", e.getMessage(), e);
            throw new RuntimeException("Error en la base de datos al crear el cerdo: " + e.getMostSpecificCause().getMessage(), e);
        } catch (Exception e) {
            logger.error("Error inesperado al crear el cerdo: {}", e.getMessage(), e);
            throw new RuntimeException("Error inesperado en el servidor al crear el cerdo.", e);
        }
    }

    @Override
    public Cerdo actualizarCerdo(int id, Cerdo cerdo) {
        logger.info("Iniciando actualización para el cerdo con ID: {}", id);

        if (id <= 0) {
            logger.warn("Parámetro de ID inválido: {}", id);
            throw new BadRequestException("El ID del cerdo debe ser un entero positivo mayor a 0.");
        }
        validarCerdo(cerdo);

        try {
            boolean existe = cerdoRepository.existsById(id);
            if (!existe) {
                logger.warn("Intento de actualizar cerdo inexistente con ID: {}", id);
                throw new BadRequestException("No se puede actualizar el cerdo: No existe ningún cerdo con el ID " + id + ".");
            }

            cerdo.setId(id);
            int filasAfectadas = cerdoRepository.update(cerdo);
            if (filasAfectadas > 0) {
                logger.info("Cerdo con ID {} actualizado exitosamente.", id);
                return cerdo;
            } else {
                logger.warn("No se pudo actualizar el cerdo con ID {}, no se afectaron filas.", id);
                throw new BadRequestException("No fue posible actualizar el cerdo con ID " + id + ".");
            }
        } catch (BadRequestException e) {
            throw e;
        } catch (DataAccessException e) {
            logger.error("Error de acceso a datos al actualizar el cerdo con ID {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Error en la base de datos al actualizar el cerdo: " + e.getMostSpecificCause().getMessage(), e);
        } catch (Exception e) {
            logger.error("Error inesperado al actualizar el cerdo con ID {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Error inesperado en el servidor al actualizar el cerdo.", e);
        }
    }

    private void validarCerdo(Cerdo cerdo) {
        if (cerdo == null) {
            throw new BadRequestException("Los datos del cerdo son obligatorios.");
        }
        if (cerdo.getArete() == null || cerdo.getArete().trim().isEmpty()) {
            throw new BadRequestException("El arete (código de identificación) del cerdo es obligatorio.");
        }
        if (cerdo.getRaza() == null || cerdo.getRaza().trim().isEmpty()) {
            throw new BadRequestException("La raza del cerdo es obligatoria.");
        }
        if (cerdo.getSexo() == null
                || !(cerdo.getSexo().equalsIgnoreCase("Macho") || cerdo.getSexo().equalsIgnoreCase("Hembra"))) {
            throw new BadRequestException("El sexo debe ser 'Macho' o 'Hembra'.");
        }
        if (cerdo.getPeso() <= 0) {
            throw new BadRequestException("El peso del cerdo debe ser mayor a 0 kg.");
        }
    }

    @Override
    public void eliminarCerdo(int id) {
        logger.info("Iniciando proceso de eliminación para el cerdo con ID: {}", id);

        // Validación de parámetro para código 400
        if (id <= 0) {
            logger.warn("Parámetro de ID inválido: {}", id);
            throw new BadRequestException("El ID del cerdo debe ser un entero positivo mayor a 0.");
        }

        try {
            boolean existe = cerdoRepository.existsById(id);
            if (!existe) {
                logger.warn("Intento de eliminar cerdo inexistente con ID: {}", id);
                throw new BadRequestException("No se puede eliminar el cerdo: No existe ningún cerdo con el ID " + id + ".");
            }

            int filasAfectadas = cerdoRepository.deleteById(id);
            if (filasAfectadas > 0) {
                logger.info("Cerdo con ID {} eliminado exitosamente.", id);
            } else {
                logger.warn("No se pudo eliminar el cerdo con ID {}, no se afectaron filas.", id);
                throw new BadRequestException("No fue posible eliminar el cerdo con ID " + id + ".");
            }
        } catch (BadRequestException e) {
            // Se propaga para ser manejada como 400
            throw e;
        } catch (DataAccessException e) {
            logger.error("Error de acceso a datos al eliminar el cerdo con ID {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Error en la base de datos al eliminar el cerdo: " + e.getMostSpecificCause().getMessage(), e);
        } catch (Exception e) {
            logger.error("Error inesperado al eliminar el cerdo con ID {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Error inesperado en el servidor al eliminar el cerdo.", e);
        }
    }
}

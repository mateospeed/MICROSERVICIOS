package com.microservicioHSest.api.service;

import com.microservicioHSest.api.dto.PageResponse;
import com.microservicioHSest.api.model.Cerdo;

public interface CerdoService {
    PageResponse<Cerdo> consultarCerdos(int page, int size);
    Cerdo consultarCerdoPorId(int id);
    Cerdo crearCerdo(Cerdo cerdo);
    Cerdo actualizarCerdo(int id, Cerdo cerdo);
    void eliminarCerdo(int id);
}

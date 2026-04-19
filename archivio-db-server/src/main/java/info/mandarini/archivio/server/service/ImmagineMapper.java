package info.mandarini.archivio.server.service;

import info.mandarini.archivio.server.dto.ImmagineRequest;
import info.mandarini.archivio.server.dto.ImmagineResponse;
import info.mandarini.archivio.server.entity.ImmagineEntity;

import java.time.OffsetDateTime;

public final class ImmagineMapper {

    private ImmagineMapper() {
    }

    public static ImmagineEntity toEntity(ImmagineRequest request) {
        ImmagineEntity entity = new ImmagineEntity();
        entity.setFileName(request.getFileName());
        entity.setData(request.getData());
        entity.setNumberOfRow(request.getNumberOfRow());
        entity.setTimestamp(OffsetDateTime.now());
        return entity;
    }

    public static ImmagineResponse toResponse(ImmagineEntity entity) {
        ImmagineResponse response = new ImmagineResponse();
        response.setId(entity.getId());
        response.setFileName(entity.getFileName());
        response.setData(entity.getData());
        response.setNumberOfRow(entity.getNumberOfRow());
        response.setTimestamp(entity.getTimestamp());
        return response;
    }
}

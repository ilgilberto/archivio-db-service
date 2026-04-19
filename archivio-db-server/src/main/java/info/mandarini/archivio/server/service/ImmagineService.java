package info.mandarini.archivio.server.service;

import info.mandarini.archivio.server.dto.ImmagineMetadataUpdateRequest;
import info.mandarini.archivio.server.dto.ImmagineRequest;
import info.mandarini.archivio.server.dto.ImmagineResponse;
import info.mandarini.archivio.server.entity.ImmagineEntity;
import info.mandarini.archivio.server.repository.ImmagineRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@Transactional
public class ImmagineService {

    private final ImmagineRepository repository;

    public ImmagineService(ImmagineRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Page<ImmagineResponse> search(Long id, String fileName, Integer numberOfRow, Pageable pageable) {
        Specification<ImmagineEntity> specification = (root, query, cb) -> {
            var predicates = new ArrayList<Predicate>();
            if (id != null) {
                predicates.add(cb.equal(root.get("id"), id));
            }
            if (fileName != null && !fileName.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("fileName")), fileName.trim().toLowerCase()));
            }
            if (numberOfRow != null) {
                predicates.add(cb.equal(root.get("numberOfRow"), numberOfRow));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
        return repository.findAll(specification, pageable).map(ImmagineMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public ImmagineResponse findById(Long id) {
        return ImmagineMapper.toResponse(load(id));
    }

    public ImmagineResponse create(ImmagineRequest request) {
        ImmagineEntity saved = repository.save(ImmagineMapper.toEntity(request));
        return ImmagineMapper.toResponse(saved);
    }
    
    public ImmagineResponse createMultipart(MultipartFile file, String fileName, Integer numberOfRow) {
        try {
            if (file == null || file.isEmpty()) {
                throw new IllegalArgumentException("Il file caricato è vuoto o assente");
            }

            String effectiveFileName = (fileName != null && !fileName.isBlank())
                    ? fileName
                    : file.getOriginalFilename();

            if (effectiveFileName == null || effectiveFileName.isBlank()) {
                throw new IllegalArgumentException("Nome file non disponibile");
            }

            ImmagineRequest request = new ImmagineRequest();
            request.setFileName(effectiveFileName);
            request.setData(file.getBytes());
            request.setNumberOfRow(numberOfRow);

            return create(request);
        } catch (Exception ex) {
            throw new IllegalArgumentException("Errore durante la lettura del file caricato", ex);
        }
    }

    public ImmagineResponse updateMetadata(Long id, ImmagineMetadataUpdateRequest request) {
        ImmagineEntity entity = load(id);
        entity.setFileName(request.getFileName());
        entity.setNumberOfRow(request.getNumberOfRow());
        return ImmagineMapper.toResponse(repository.save(entity));
    }

    public ImmagineResponse replace(Long id, ImmagineRequest request) {
        ImmagineEntity entity = load(id);
        entity.setFileName(request.getFileName());
        entity.setData(request.getData());
        entity.setNumberOfRow(request.getNumberOfRow());
        return ImmagineMapper.toResponse(repository.save(entity));
    }

    public void delete(Long id) {
        repository.delete(load(id));
    }

    @Transactional(readOnly = true)
    public Integer nextRowNumber() {
        return repository.findNextRowNumber();
    }

    private ImmagineEntity load(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Immagine con id " + id + " non trovata"));
    }
}

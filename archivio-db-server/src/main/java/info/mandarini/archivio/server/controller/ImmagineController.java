package info.mandarini.archivio.server.controller;

import info.mandarini.archivio.server.dto.ImmagineMetadataUpdateRequest;
import info.mandarini.archivio.server.dto.ImmagineRequest;
import info.mandarini.archivio.server.dto.ImmagineResponse;
import info.mandarini.archivio.server.service.ImmagineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/immagini")
@Validated
@Tag(
        name = "Immagini",
        description = """
                API REST per la gestione dell'archivio immagini.

                Funzioni disponibili:
                - ricerca paginata con filtri opzionali
                - dettaglio per id
                - calcolo del prossimo numero di riga
                - inserimento nuova immagine tramite upload multipart
                - sostituzione completa di una immagine esistente
                - aggiornamento dei soli metadati
                - eliminazione
                """
)
public class ImmagineController {

    private final ImmagineService service;

    public ImmagineController(ImmagineService service) {
        this.service = service;
    }

    @Operation(
            summary = "Ricerca immagini",
            description = """
                    Restituisce l'elenco paginato delle immagini presenti in archivio.

                    Filtri opzionali:
                    - id: identificativo univoco
                    - fileName: nome file
                    - numberOfRow: numero riga logica

                    Ordinamento di default: id ascendente.
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ricerca eseguita correttamente"),
            @ApiResponse(responseCode = "400", description = "Parametri di ricerca non validi", content = @Content)
    })
    @GetMapping
    public Page<ImmagineResponse> search(
            @Parameter(name = "id", in = ParameterIn.QUERY, description = "Identificativo immagine", example = "12")
            @RequestParam(name = "id", required = false) Long id,

            @Parameter(name = "fileName", in = ParameterIn.QUERY, description = "Nome file immagine", example = "foto-estate.jpg")
            @RequestParam(name = "fileName", required = false) String fileName,

            @Parameter(name = "numberOfRow", in = ParameterIn.QUERY, description = "Numero riga logica", example = "3")
            @RequestParam(name = "numberOfRow", required = false) Integer numberOfRow,

            @ParameterObject
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC)
            Pageable pageable) {
        return service.search(id, fileName, numberOfRow, pageable);
    }

    @Operation(
            summary = "Recupera immagine per id",
            description = "Restituisce il dettaglio di una immagine esistente."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Immagine trovata"),
            @ApiResponse(responseCode = "404", description = "Immagine non trovata", content = @Content)
    })
    @GetMapping("/{id}")
    public ImmagineResponse getById(
            @Parameter(name = "id", description = "Identificativo immagine", required = true, example = "22")
            @PathVariable("id") Long id) {
        return service.findById(id);
    }

    @Operation(
            summary = "Recupera il prossimo numero di riga",
            description = "Restituisce il prossimo numero di riga disponibile."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Numero di riga restituito correttamente")
    })
    @GetMapping("/next-row")
    public Integer getNextRowNumber() {
        return service.nextRowNumber();
    }

    @Operation(
            summary = "Crea una nuova immagine tramite upload multipart",
            description = """
                    Inserisce una nuova immagine in archivio tramite richiesta multipart/form-data.

                    Parti richieste:
                    - file: contenuto binario del file
                    - numberOfRow: numero riga logica

                    Parte opzionale:
                    - fileName: nome logico del file; se assente può essere derivato dal filename originale caricato
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Immagine creata correttamente"),
            @ApiResponse(responseCode = "400", description = "Richiesta multipart non valida", content = @Content)
    })
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ImmagineResponse createMultipart(
            @Parameter(
                    name = "file",
                    description = "File binario da caricare",
                    required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE,
                            schema = @Schema(type = "string", format = "binary"))
            )
            @RequestPart("file") MultipartFile file,

            @Parameter(
                    name = "fileName",
                    description = "Nome logico del file; se omesso può essere usato il nome originale del file caricato",
                    example = "test.jpg"
            )
            @RequestParam(name = "fileName", required = false) String fileName,

            @Parameter(
                    name = "numberOfRow",
                    description = "Numero riga logica associata all'immagine",
                    required = true,
                    example = "1"
            )
            @RequestParam(name = "numberOfRow") @NotNull @Min(1) Integer numberOfRow) {

        return service.createMultipart(file, fileName, numberOfRow);
    }

    @Operation(
            summary = "Sostituisce integralmente una immagine",
            description = """
                    Aggiorna integralmente una immagine esistente usando payload JSON.
                    Questo endpoint resta utile se vuoi mantenere anche la modalità non-multipart.
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Immagine aggiornata correttamente"),
            @ApiResponse(responseCode = "400", description = "Payload non valido", content = @Content),
            @ApiResponse(responseCode = "404", description = "Immagine non trovata", content = @Content)
    })
    @PutMapping("/{id}")
    public ImmagineResponse replace(
            @Parameter(name = "id", description = "Identificativo immagine", required = true, example = "22")
            @PathVariable("id") Long id,
            @Valid @RequestBody ImmagineRequest request) {
        return service.replace(id, request);
    }

    @Operation(
            summary = "Aggiorna solo i metadati dell'immagine",
            description = "Aggiorna esclusivamente i metadati di una immagine esistente."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Metadati aggiornati correttamente"),
            @ApiResponse(responseCode = "400", description = "Payload non valido", content = @Content),
            @ApiResponse(responseCode = "404", description = "Immagine non trovata", content = @Content)
    })
    @PutMapping("/{id}/metadata")
    public ImmagineResponse updateMetadata(
            @Parameter(name = "id", description = "Identificativo immagine", required = true, example = "22")
            @PathVariable("id") Long id,
            @Valid @RequestBody ImmagineMetadataUpdateRequest request) {
        return service.updateMetadata(id, request);
    }

    @Operation(
            summary = "Elimina una immagine",
            description = "Rimuove definitivamente una immagine esistente dall'archivio."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Immagine eliminata correttamente"),
            @ApiResponse(responseCode = "404", description = "Immagine non trovata", content = @Content)
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @Parameter(name = "id", description = "Identificativo immagine", required = true, example = "22")
            @PathVariable("id") Long id) {
        service.delete(id);
    }
}
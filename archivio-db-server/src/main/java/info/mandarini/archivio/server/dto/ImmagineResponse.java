package info.mandarini.archivio.server.dto;

import java.time.OffsetDateTime;
import java.util.Base64;

public class ImmagineResponse {

    private Long id;
    private String fileName;
    private byte[] data;
    private String base64;
    private Integer numberOfRow;
    private OffsetDateTime timestamp;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public byte[] getData() {
        return data;
    }

    public void setData(byte[] data) {
        this.data = data;
        this.base64 = data == null ? null : Base64.getEncoder().encodeToString(data);
    }

    public String getBase64() {
        return base64;
    }

    public Integer getNumberOfRow() {
        return numberOfRow;
    }

    public void setNumberOfRow(Integer numberOfRow) {
        this.numberOfRow = numberOfRow;
    }

    public OffsetDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(OffsetDateTime timestamp) {
        this.timestamp = timestamp;
    }
}

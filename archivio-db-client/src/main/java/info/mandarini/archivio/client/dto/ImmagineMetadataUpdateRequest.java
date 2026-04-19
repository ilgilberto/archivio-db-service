package info.mandarini.archivio.client.dto;

public class ImmagineMetadataUpdateRequest {

    private String fileName;
    private Integer numberOfRow;

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public Integer getNumberOfRow() {
        return numberOfRow;
    }

    public void setNumberOfRow(Integer numberOfRow) {
        this.numberOfRow = numberOfRow;
    }
}

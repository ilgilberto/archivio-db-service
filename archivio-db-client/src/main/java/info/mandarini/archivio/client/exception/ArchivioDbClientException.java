package info.mandarini.archivio.client.exception;

public class ArchivioDbClientException extends RuntimeException {

    public ArchivioDbClientException(String message, Throwable cause) {
        super(message, cause);
    }

    public ArchivioDbClientException(String message) {
        super(message);
    }
}

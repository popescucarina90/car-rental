package ro.unibuc.carrental.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String resource, Long id) {
        this(resource + " with id " + id + " was not found");
    }
}

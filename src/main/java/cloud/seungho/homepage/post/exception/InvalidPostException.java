package cloud.seungho.homepage.post.exception;

public class InvalidPostException extends IllegalArgumentException {

    public InvalidPostException(String message) {
        super(message);
    }
}

package ha.org.hk.memms.exception;

public class GenericException extends Exception {

    public GenericException(Exception e) {
        super(e);
    }

    public GenericException(String message) {
        super(message);
    }
}

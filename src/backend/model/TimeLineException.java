package backend.model;

public class TimeLineException extends RuntimeException {

    private static final String MESSAGE = "Yo, can't go ";

    public TimeLineException(String dir) {
        super(MESSAGE + dir);
    }

}

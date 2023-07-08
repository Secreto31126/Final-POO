package backend;

public class TimeLineException extends RuntimeException {

    private static final String MESSAGE = "Yo, can't go ";

    TimeLineException(String dir) {
        super(MESSAGE + dir);
    }

}

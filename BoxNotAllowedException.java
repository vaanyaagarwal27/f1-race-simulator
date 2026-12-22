// Custom (user-defined) exception thrown when a pit-box request cannot be honoured
class BoxNotAllowedException extends Exception {

    // super(msg) passes the message up to the parent Exception class
    BoxNotAllowedException(String msg) {
        super(msg);
    }
}

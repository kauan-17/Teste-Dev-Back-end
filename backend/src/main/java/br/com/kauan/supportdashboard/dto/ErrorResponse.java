package br.com.kauan.supportdashboard.dto;

public class ErrorResponse {
    private String timestamp;
    private int status;
    private String error;
    private String message;
    private String path;

    public static ErrorResponse of(int status, String error, String message, String path) {
        ErrorResponse r = new ErrorResponse();
        r.timestamp = java.time.OffsetDateTime.now().toString();
        r.status = status;
        r.error = error;
        r.message = message;
        r.path = path;
        return r;
    }

    public String getTimestamp() { return timestamp; }
    public int getStatus() { return status; }
    public String getError() { return error; }
    public String getMessage() { return message; }
    public String getPath() { return path; }
}
package pettopia.api.com.dtos;

import java.time.LocalDateTime;
import java.util.List;

public class ApiErrorDTO {
    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;

    // For 406 mostly
    private List<String> supported;

    // For validation/type errors
    private List<String> details;

    public LocalDateTime getTimestamp() { return timestamp; }
    public int getStatus() { return status; }
    public String getError() { return error; }
    public String getMessage() { return message; }
    public String getPath() { return path; }
    public List<String> getSupported() { return supported; }
    public List<String> getDetails() { return details; }

    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    public void setStatus(int status) { this.status = status; }
    public void setError(String error) { this.error = error; }
    public void setMessage(String message) { this.message = message; }
    public void setPath(String path) { this.path = path; }
    public void setSupported(List<String> supported) { this.supported = supported; }
    public void setDetails(List<String> details) { this.details = details; }
}

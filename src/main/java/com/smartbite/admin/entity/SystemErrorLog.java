package com.smartbite.admin.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "system_error_logs")
public class SystemErrorLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "error_source", nullable = false, length = 100)
    private String errorSource;

    @Column(name = "error_message", nullable = false, columnDefinition = "NVARCHAR(MAX)")
    private String errorMessage;

    @Column(name = "stack_trace", columnDefinition = "NVARCHAR(MAX)")
    private String stackTrace;

    @Column(nullable = false)
    private LocalDateTime timestamp = LocalDateTime.now();

    public SystemErrorLog() {}

    public SystemErrorLog(String errorSource, String errorMessage, String stackTrace) {
        this.errorSource = errorSource;
        this.errorMessage = errorMessage;
        this.stackTrace = stackTrace;
        this.timestamp = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getErrorSource() { return errorSource; }
    public void setErrorSource(String errorSource) { this.errorSource = errorSource; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public String getStackTrace() { return stackTrace; }
    public void setStackTrace(String stackTrace) { this.stackTrace = stackTrace; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}

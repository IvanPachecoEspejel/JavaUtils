package mx.ipe.software.dto;

import java.io.Serializable;
import java.util.Date;

import org.springframework.http.HttpStatus;
import org.springframework.lang.Nullable;

import jakarta.servlet.http.HttpServletResponse;

public class LiverpoolResponse<T> implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 684714283501242914L;

    private HttpStatus status;
    private String message;
    private T data;
    private Date date;
    transient private HttpServletResponse response;

    public LiverpoolResponse() {
    }

    public LiverpoolResponse(HttpServletResponse response) {
        this.response = response;
        this.date = new Date();
    }

    public LiverpoolResponse(HttpServletResponse response, @Nullable T data, HttpStatus status) {
        this.status = status;
        this.data = data;
        this.response = response;
        this.date = new Date();
        
        this.response.setStatus(status.value());
    }

    public LiverpoolResponse(HttpServletResponse response, @Nullable T data, String message, HttpStatus status) {
        this.status = status;
        this.data = data;
        this.message = message;
        this.response = response;
        this.date = new Date();
        
        this.response.setStatus(status.value());
    }

    public HttpStatus getCode() {
        return status;
    }

    public void setCode(HttpStatus code) {
        this.status = code;
        this.response.setStatus(status.value());
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

}

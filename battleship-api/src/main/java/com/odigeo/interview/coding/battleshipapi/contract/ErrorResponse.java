package com.odigeo.interview.coding.battleshipapi.contract;
 
import java.util.List;
 
public class ErrorResponse {
 
    private String errorCode;
    private String error;
    private String message;
    private String shipType;
    private List<String> coordinates;
 
    public ErrorResponse() {
    }
 
    public ErrorResponse(String error, String message) {
        this.error = error;
        this.message = message;
    }
 
    public ErrorResponse(String errorCode, String error, String message) {
        this.errorCode = errorCode;
        this.error = error;
        this.message = message;
    }
 
    public ErrorResponse(String errorCode, String error, String message, String shipType, List<String> coordinates) {
        this.errorCode = errorCode;
        this.error = error;
        this.message = message;
        this.shipType = shipType;
        this.coordinates = coordinates;
    }
 
    public String getErrorCode() {
        return errorCode;
    }
 
    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }
 
    public String getError() {
        return error;
    }
 
    public void setError(String error) {
        this.error = error;
    }
 
    public String getMessage() {
        return message;
    }
 
    public void setMessage(String message) {
        this.message = message;
    }
 
    public String getShipType() {
        return shipType;
    }
 
    public void setShipType(String shipType) {
        this.shipType = shipType;
    }
 
    public List<String> getCoordinates() {
        return coordinates;
    }
 
    public void setCoordinates(List<String> coordinates) {
        this.coordinates = coordinates;
    }
}
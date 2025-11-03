package com.odigeo.interview.coding.battleshipservice.exception;
 
import java.util.List;
 
public class ShipDeploymentException extends BattleshipException {
 
    private final String shipType;
    private final List<String> coordinates;
    private final DeploymentErrorType errorType;
 
    public ShipDeploymentException(String shipType, List<String> coordinates, DeploymentErrorType errorType) {
        this(shipType, coordinates, errorType, null);
    }
 
    public ShipDeploymentException(String shipType, List<String> coordinates, DeploymentErrorType errorType, Throwable cause) {
        super(buildMessage(shipType, coordinates, errorType), cause);
        this.shipType = shipType;
        this.coordinates = coordinates;
        this.errorType = errorType;
    }
 
    public ShipDeploymentException(String message) {
        super(message);
        this.shipType = null;
        this.coordinates = null;
        this.errorType = DeploymentErrorType.GENERIC;
    }
 
    public ShipDeploymentException(DeploymentErrorType errorType, String customMessage) {
        super(customMessage);
        this.shipType = null;
        this.coordinates = null;
        this.errorType = errorType;
    }
 
    private static String buildMessage(String shipType, List<String> coordinates, DeploymentErrorType errorType) {
        return String.format("%s - Ship: %s, Coordinates: %s", 
            errorType.getMessage(), 
            shipType != null ? shipType : "Unknown", 
            coordinates != null ? coordinates : "[]");
    }
 
    public String getShipType() {
        return shipType;
    }
 
    public List<String> getCoordinates() {
        return coordinates;
    }
 
    public DeploymentErrorType getErrorType() {
        return errorType;
    }
 
    public enum DeploymentErrorType {
        WRONG_LENGTH("SHIP_001", "Ship length does not match the expected size for its type"),
        OUT_OF_GRID("SHIP_002", "Ship coordinates are outside the valid grid boundaries"),
        NOT_CONTIGUOUS("SHIP_003", "Ship coordinates are not contiguous (must be horizontal or vertical)"),
        OVERLAPPING("SHIP_004", "Ships cannot overlap with each other"),
        DUPLICATE_TYPE("SHIP_005", "Ship type has already been deployed"),
        WRONG_NUMBER("SHIP_006", "Incorrect number of ships deployed"),
        DIAGONAL("SHIP_007", "Ship cannot be placed diagonally"),
        L_SHAPED("SHIP_008", "Ship cannot be L-shaped"),
        HAS_GAPS("SHIP_009", "Ship coordinates have gaps between them"),
        GENERIC("SHIP_000", "Ship deployment error");
 
        private final String code;
        private final String message;
 
        DeploymentErrorType(String code, String message) {
            this.code = code;
            this.message = message;
        }
 
        public String getCode() {
            return code;
        }
 
        public String getMessage() {
            return message;
        }
    }
}
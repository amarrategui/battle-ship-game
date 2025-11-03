package com.odigeo.interview.coding.battleshipservice.util;

import com.odigeo.interview.coding.battleshipservice.exception.ShipDeploymentException;
import com.odigeo.interview.coding.battleshipservice.exception.ShipDeploymentException.DeploymentErrorType;
import com.odigeo.interview.coding.battleshipservice.model.Coordinate;
import com.odigeo.interview.coding.battleshipservice.model.ship.Ship;
import com.odigeo.interview.coding.battleshipservice.model.ship.ShipType;

import javax.inject.Singleton;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@Singleton
public class ShipDeploymentValidator {

    public void validate(List<Ship> ships) {
        validateShipsNotNull(ships);
        numberOfDeployedShips(ships);
        duplicatedDeployment(ships);
        shipsOverlap(ships);
        ships.forEach(ship -> {
            validateShipNotNull(ship);
            validateCoordinatesNotEmpty(ship);
            shipLengthIsWrong(ship);
            shipIsOutOfGrid(ship);
            shipIsNotContiguous(ship);
        });
    }

    private void validateShipsNotNull(List<Ship> ships) {
        if (ships == null) {
            throw new ShipDeploymentException(
                DeploymentErrorType.GENERIC,
                "Ship deployment list cannot be null"
            );
        }
    }
 
    private void validateShipNotNull(Ship ship) {
        if (ship == null) {
            throw new ShipDeploymentException(
                DeploymentErrorType.GENERIC,
                "Ship cannot be null"
            );
        }
    }
 
    private void validateCoordinatesNotEmpty(Ship ship) {
        if (ship.getCoordinates() == null || ship.getCoordinates().isEmpty()) {
            throw new ShipDeploymentException(
                ship.getShipType().getShipTypeName(),
                new ArrayList<>(),
                DeploymentErrorType.GENERIC
            );
        }
    }

    private void duplicatedDeployment(List<Ship> ships) {
        List<String> deployedTypes = new ArrayList<>();
        for (Ship ship: ships) {
            String shipType = ship.getShipType().getShipTypeName();
            if (deployedTypes.contains(shipType)) {
                throw new ShipDeploymentException(shipType, ship.getCoordinates().stream().map(Coordinate::getValue).collect(toList()), DeploymentErrorType.DUPLICATE_TYPE);
            }
            deployedTypes.add(shipType);
        }
    }

    private void numberOfDeployedShips(List<Ship> shipDeployments) {
        int requiredNumberOfDeployments = ShipType.values().length;
        int providedDeploymentsNumber = shipDeployments.size();
        if (providedDeploymentsNumber != requiredNumberOfDeployments) {
            throw new ShipDeploymentException(null, null, DeploymentErrorType.WRONG_NUMBER);
        }
    }

    private void shipLengthIsWrong(Ship ship) {
        // Use a set to account for overlapping coordinates
        boolean isLengthWrong = new HashSet<>(ship.getCoordinates()).size() != ship.getShipType().getShipLength();
        if (isLengthWrong) {
            throw new ShipDeploymentException(ship.getShipType().getShipTypeName(), ship.getCoordinates().stream().map(Coordinate::getValue).collect(toList()), DeploymentErrorType.WRONG_LENGTH);
        }
    }

    private void shipIsOutOfGrid(Ship ship) {
        boolean isShipOutOfGrid = ship.getCoordinates().stream().anyMatch(ShipDeploymentValidator::coordinateIsOutOfGrid);
        if (isShipOutOfGrid) {
            throw new ShipDeploymentException(ship.getShipType().getShipTypeName(), ship.getCoordinates().stream().map(Coordinate::getValue).collect(toList()), DeploymentErrorType.OUT_OF_GRID);
        }
    }

    private static boolean coordinateIsOutOfGrid(Coordinate coordinate) {
        return coordinate.getRow() < 0 ||
                coordinate.getColumn() < 0 ||
                coordinate.getRow() >= GameConfiguration.FIELD_HEIGHT ||
                coordinate.getColumn() >= GameConfiguration.FIELD_WIDTH;
    }

    private void shipIsNotContiguous(Ship ship) {
        List<Coordinate> coordinates = ship.getCoordinates();
        
        if (coordinates.size() <= 1) {
            return; // Un barco de 1 celda siempre es válido
        }
        
        // Validar que sea horizontal O vertical (no diagonal, no L-shaped)
        boolean 
        isHorizontal = isHorizontal(ship);
        boolean isVertical = isVertical(ship);
        
        if (!isHorizontal && !isVertical) {
            throw new ShipDeploymentException(
                ship.getShipType().getShipTypeName(),
                ship.getCoordinates().stream().map(Coordinate::getValue).collect(toList()),
                DeploymentErrorType.NOT_CONTIGUOUS
            );
        }
        
        // Validar que no tenga huecos
        if (hasGaps(ship)) {
            throw new ShipDeploymentException(
                ship.getShipType().getShipTypeName(),
                ship.getCoordinates().stream().map(Coordinate::getValue).collect(toList()),
                DeploymentErrorType.HAS_GAPS
            );
        }
    }

    private boolean isHorizontal(Ship ship) {
        List<Coordinate> coordinates = ship.getCoordinates();
        if (coordinates.isEmpty()) return false;
        
        int firstRow = coordinates.get(0).getRow();
        return coordinates.stream().allMatch(c -> c.getRow() == firstRow);
    }
    
    private boolean isVertical(Ship ship) {
        List<Coordinate> coordinates = ship.getCoordinates();
        if (coordinates.isEmpty()) return false;
        
        int firstColumn = coordinates.get(0).getColumn();
        return coordinates.stream().allMatch(c -> c.getColumn() == firstColumn);
    }
    
    private boolean hasGaps(Ship ship) {
        List<Coordinate> coordinates = new ArrayList<>(ship.getCoordinates());
        if (coordinates.size() <= 1) {
            return false;
        }
    
        if (isHorizontal(ship)) {
            List<Integer> columns = coordinates.stream()
                .map(Coordinate::getColumn)
                .sorted()
                .collect(toList());
            
            for (int i = 0; i < columns.size() - 1; i++) {
                if (columns.get(i + 1) - columns.get(i) != 1) {
                    return true;
                }
            }
        } else if (isVertical(ship)) {
            List<Integer> rows = coordinates.stream()
                .map(Coordinate::getRow)
                .sorted()
                .collect(toList());
            
            for (int i = 0; i < rows.size() - 1; i++) {
                if (rows.get(i + 1) - rows.get(i) != 1) {
                    return true;
                }
            }
        }
        
        return false;
    }

    private void shipsOverlap(List<Ship> ships) {
    Set<Coordinate> seenCoordinates = new HashSet<>();
    
    ships.stream()
            .filter(ship -> ship.getCoordinates().stream()
                    .anyMatch(coordinate -> !seenCoordinates.add(coordinate)))
            .findFirst()
            .ifPresent(ship -> {
                throw new ShipDeploymentException(
                    ship.getShipType().getShipTypeName(),
                    ship.getCoordinates().stream().map(Coordinate::getValue).collect(toList()),
                    DeploymentErrorType.OVERLAPPING
                );
            });
    }
}

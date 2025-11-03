package com.odigeo.interview.coding.battleshipservice.util;
 
import com.odigeo.interview.coding.battleshipservice.exception.ShipDeploymentException;
import com.odigeo.interview.coding.battleshipservice.exception.ShipDeploymentException.DeploymentErrorType;
import com.odigeo.interview.coding.battleshipservice.model.ship.Ship;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
 
import java.util.List;
 
import static org.testng.Assert.*;
 
public class ShipDeploymentValidatorTest {
    
    private ShipDeploymentValidator shipDeploymentValidator;
    
    @BeforeMethod
    public void setUp() {
        shipDeploymentValidator = new ShipDeploymentValidator();
    }
    
    @Test
    public void testValidateCorrectDeployment() {
        List<Ship> shipsDeployment = ShipDeploymentBuilder.buildValidDeployment();
        shipDeploymentValidator.validate(shipsDeployment);
        // No debe lanzar excepción
    }
    
    @Test
    public void testValidateWithWrongShipLength() {
        try {
            List<Ship> shipsDeployment = ShipDeploymentBuilder.buildWrongShipLengthDeployment();
            shipDeploymentValidator.validate(shipsDeployment);
            fail("Should have thrown ShipDeploymentException");
        } catch (ShipDeploymentException e) {
            assertEquals(e.getErrorType(), DeploymentErrorType.WRONG_LENGTH);
        }
    }
    
    @Test
    public void testValidateWithWrongShipOutOfGrid() {
        try {
            List<Ship> shipsDeployment = ShipDeploymentBuilder.buildShipOutOfGridDeployment();
            shipDeploymentValidator.validate(shipsDeployment);
            fail("Should have thrown ShipDeploymentException");
        } catch (ShipDeploymentException e) {
            assertEquals(e.getErrorType(), DeploymentErrorType.OUT_OF_GRID);
        }
    }
    
    @Test
    public void testValidateWithNonContiguousShip() {
        try {
            List<Ship> shipsDeployment = ShipDeploymentBuilder.buildShipNotContiguousDeployment();
            shipDeploymentValidator.validate(shipsDeployment);
            fail("Should have thrown ShipDeploymentException");
        } catch (ShipDeploymentException e) {
            assertEquals( e.getErrorType(), DeploymentErrorType.HAS_GAPS);
        }
    }
    
    @Test
    public void testValidateWithOverlappingShips() {
        try {
            List<Ship> shipsDeployment = ShipDeploymentBuilder.buildOverlappingShipsDeployment();
            shipDeploymentValidator.validate(shipsDeployment);
            fail("Should have thrown ShipDeploymentException");
        } catch (ShipDeploymentException e) {
            assertEquals(e.getErrorType(), DeploymentErrorType.OVERLAPPING);
        }
    }
    
    @Test
    public void testValidateWithDuplicateShipType() {
        try {
            List<Ship> shipsDeployment = ShipDeploymentBuilder.buildDuplicatedShipsDeployment();
            shipDeploymentValidator.validate(shipsDeployment);
            fail("Should have thrown ShipDeploymentException");
        } catch (ShipDeploymentException e) {
            assertEquals(e.getErrorType(), DeploymentErrorType.DUPLICATE_TYPE);
        }
    }
    
    @Test
    public void testValidateWithWrongNumberOfShips() {
        try {
            List<Ship> shipsDeployment = ShipDeploymentBuilder.buildWrongNumberOfShipsDeployment();
            shipDeploymentValidator.validate(shipsDeployment);
            fail("Should have thrown ShipDeploymentException");
        } catch (ShipDeploymentException e) {
            assertEquals(e.getErrorType(), DeploymentErrorType.WRONG_NUMBER);
        }
    }
}
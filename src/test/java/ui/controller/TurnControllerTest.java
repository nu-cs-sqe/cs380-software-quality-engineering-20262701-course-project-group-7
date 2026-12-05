package ui.controller;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TurnControllerTest {

    // POS-01
    @Test
    void isValidPositionReturnsTrueForTopOfPile() {
        assertTrue(TurnController.isValidPosition("0", 10));
    }

    // POS-02
    @Test
    void isValidPositionReturnsTrueForBottomOfPile() {
        assertTrue(TurnController.isValidPosition("10", 10));
    }

    // POS-03
    @Test
    void isValidPositionReturnsTrueForMiddleOfPile() {
        assertTrue(TurnController.isValidPosition("5", 10));
    }

    // POS-04
    @Test
    void isValidPositionReturnsFalseForNegativePosition() {
        assertFalse(TurnController.isValidPosition("-1", 10));
    }

    // POS-05
    @Test
    void isValidPositionReturnsFalseForPositionPastBottomOfPile() {
        assertFalse(TurnController.isValidPosition("11", 10));
    }

    // POS-06
    @Test
    void isValidPositionReturnsTrueForOnlyPositionOfEmptyPile() {
        assertTrue(TurnController.isValidPosition("0", 0));
    }

    // POS-07
    @Test
    void isValidPositionReturnsFalseForPositionPastBottomOfEmptyPile() {
        assertFalse(TurnController.isValidPosition("1", 0));
    }

    // POS-08
    @Test
    void isValidPositionReturnsFalseForEmptyText() {
        assertFalse(TurnController.isValidPosition("", 10));
    }

    // POS-09
    @Test
    void isValidPositionReturnsFalseForBlankText() {
        assertFalse(TurnController.isValidPosition(" ", 10));
    }

    // POS-10
    @Test
    void isValidPositionReturnsFalseForNonNumericText() {
        assertFalse(TurnController.isValidPosition("abc", 10));
    }

    // POS-11
    @Test
    void isValidPositionReturnsFalseForDecimal() {
        assertFalse(TurnController.isValidPosition("2.5", 10));
    }

    // POS-12
    @Test
    void isValidPositionReturnsFalseForNumberWithLeadingSpace() {
        assertFalse(TurnController.isValidPosition(" 3", 10));
    }

    // POS-13
    @Test
    void isValidPositionReturnsFalseForNumberTooLargeForInt() {
        assertFalse(TurnController.isValidPosition("99999999999", 10));
    }
}

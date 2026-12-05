package ui.controller;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TurnControllerTest {

    // POS-01
    @Test
    void isValidPositionReturnsTrueForTopOfPile() {
        assertTrue(TurnController.isValidPosition("0", 10));
    }
}

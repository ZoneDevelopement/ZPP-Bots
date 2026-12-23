package dev.nandi0813.zppbots.ai.mace;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SpearMaceControllerTest {

    @Test
    void chainsAirborneDashesAtHigherSpeed() {
        assertTrue(SpearMaceController.shouldChainDash(true, 0, 4, 0.2, 0.95, false));
        assertTrue(SpearMaceController.shouldChainDash(true, 1, 4, 0.85, 0.95, false));
        assertTrue(SpearMaceController.shouldChainDash(true, 2, 6, 0.90, 0.95, false));
        assertFalse(SpearMaceController.shouldChainDash(true, 1, 3, 0.2, 0.95, false));
        assertFalse(SpearMaceController.shouldChainDash(true, 1, 4, 0.96, 0.95, false));
    }

    @Test
    void respectsDashChainFlagAndGroundDashCap() {
        assertTrue(SpearMaceController.shouldChainDash(false, 0, 4, 0.2, 0.95, false));
        assertFalse(SpearMaceController.shouldChainDash(false, 1, 10, 0.2, 0.95, false));

        assertTrue(SpearMaceController.shouldChainDash(true, 0, 4, 0.2, 0.95, true));
        assertTrue(SpearMaceController.shouldChainDash(true, 1, 4, 0.7, 0.95, true));
        assertTrue(SpearMaceController.shouldChainDash(true, 2, 4, 0.7, 0.95, true));
        assertFalse(SpearMaceController.shouldChainDash(true, 3, 4, 0.2, 0.95, true));
    }

    @Test
    void sustainsMidAirAltitudeWhenFallingOutsideShortDashRange() {
        assertTrue(SpearMaceController.shouldSustainAltitude(true, true, 6.0, -0.30, 2));
        assertTrue(SpearMaceController.shouldSustainAltitude(true, true, 18.0, -0.50, 8));
        assertFalse(SpearMaceController.shouldSustainAltitude(false, true, 10.0, -0.40, 2));
        assertFalse(SpearMaceController.shouldSustainAltitude(true, false, 10.0, -0.40, 2));
        assertFalse(SpearMaceController.shouldSustainAltitude(true, true, 3.5, -0.40, 2));
        assertFalse(SpearMaceController.shouldSustainAltitude(true, true, 10.0, -0.25, 2));
        assertFalse(SpearMaceController.shouldSustainAltitude(true, true, 10.0, -0.40, -1));
        assertFalse(SpearMaceController.shouldSustainAltitude(true, true, 10.0, -0.40, 9));
    }

    @Test
    void needsAnotherDashClosesMidRangeWithoutOvershooting() {
        assertTrue(SpearMaceController.needsAnotherDash(10.0, 0.85, 1.8));
        assertTrue(SpearMaceController.needsAnotherDash(4.5, 0.30, 1.8));
        assertFalse(SpearMaceController.needsAnotherDash(3.5, 0.10, 1.8));
        assertFalse(SpearMaceController.needsAnotherDash(5.0, 0.90, 1.8));
    }
}

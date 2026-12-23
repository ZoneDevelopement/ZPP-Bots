package dev.nandi0813.zppbots.ai.ranged;

import dev.nandi0813.zppbots.settings.Difficulty;
import dev.nandi0813.zppbots.settings.PresetTuning;
import dev.nandi0813.zppbots.settings.TechniqueConfig.PearlCatchVariant;
import dev.nandi0813.zppbots.tuning.BotTuning;
import dev.nandi0813.zppbots.tuning.TuningKey;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PearlCatchControllerTest {

    @Test
    void smartVariantPicksByDistanceAndGround() {
        BotTuning.Profile profile = profile(PresetTuning.root(1));
        assertEquals(PearlCatchVariant.STANDARD, PearlCatchController.resolveType(profile, PearlCatchVariant.SMART, 1.5, true));
        assertEquals(PearlCatchVariant.HIGHER, PearlCatchController.resolveType(profile, PearlCatchVariant.SMART, 1.5, false));
        assertEquals(PearlCatchVariant.HIGHER, PearlCatchController.resolveType(profile, PearlCatchVariant.SMART, 4.0, true));
        assertEquals(PearlCatchVariant.ANGLE, PearlCatchController.resolveType(profile, PearlCatchVariant.SMART, 6.0, true));
        assertEquals(PearlCatchVariant.INSTANT, PearlCatchController.resolveType(profile, PearlCatchVariant.INSTANT, 9.0, true));
    }

    @Test
    void changedSmartHorizontalsControlVariant() {
        JSONObject angle = PresetTuning.root(2);
        set(angle, TuningKey.PEARL_CATCH_ANGLE_MIN_HORIZ, 4.0);
        assertEquals(PearlCatchVariant.ANGLE, PearlCatchController.resolveType(profile(angle), PearlCatchVariant.SMART, 4.0, true));

        JSONObject standard = PresetTuning.root(3);
        set(standard, TuningKey.PEARL_CATCH_STANDARD_MAX_HORIZ, 1.0);
        assertEquals(PearlCatchVariant.HIGHER, PearlCatchController.resolveType(profile(standard), PearlCatchVariant.SMART, 1.5, true));
    }

    @Test
    void leadTrustBoundsAreEnforced() {
        JSONObject root = PresetTuning.root(4);
        set(root, TuningKey.PEARL_LEAD_TRUST, 5);
        assertThrows(IllegalArgumentException.class, () -> profile(root));
    }

    @Test
    void wallProbeOffsetsFollowTheOctants() {
        assertArrayEquals(new int[] {0, 2}, PearlCatchController.probeOffset(0, 2));
        assertArrayEquals(new int[] {-3, 0}, PearlCatchController.probeOffset(2, 3));
        assertArrayEquals(new int[] {0, -1}, PearlCatchController.probeOffset(4, 1));
        assertArrayEquals(new int[] {3, 0}, PearlCatchController.probeOffset(6, 3));
    }

    @Test
    void angleWindChargePitchMatchesPearlArc() {
        assertEquals(-53.5F, PearlCatchController.computeAngleWcPitch(-55.0F), 1e-6F);
        assertEquals(-88.5F, PearlCatchController.computeAngleWcPitch(-90.0F), 1e-6F);
        assertEquals(90.0F, PearlCatchController.computeAngleWcPitch(89.5F), 1e-6F);
    }

    @Test
    void higherPearlWaitsForApexAndWindChargeCooldown() {
        assertFalse(PearlCatchController.readyForHigherPearl(0.25, false, 10));
        assertFalse(PearlCatchController.readyForHigherPearl(0.05, true, 6));
        assertTrue(PearlCatchController.readyForHigherPearl(0.05, true, 10));
        assertTrue(PearlCatchController.readyForHigherPearl(0.05, false, 6));
    }

    @Test
    void airborneFallingRejectsGroundedGravityAndEarlyLowDrop() {
        assertFalse(PearlCatchController.isAirborneFalling(true, -0.0784, 64.0, 64.0, 15));
        assertFalse(PearlCatchController.isAirborneFalling(false, 0.2, 70.0, 64.0, 15));
        assertFalse(PearlCatchController.isAirborneFalling(false, -0.2, 65.0, 64.0, 4));
        assertTrue(PearlCatchController.isAirborneFalling(false, -0.2, 67.0, 64.0, 4));
        assertTrue(PearlCatchController.isAirborneFalling(false, -0.2, 65.0, 64.0, 11));
    }

    @Test
    void wallAlignmentAcceptsFrontConeAndRejectsSideOrBackWalls() {
        assertTrue(PearlCatchController.isWallAlignedWithTarget(0.0F, 0.0F));
        assertTrue(PearlCatchController.isWallAlignedWithTarget(60.0F, 0.0F));
        assertTrue(PearlCatchController.isWallAlignedWithTarget(-60.0F, 0.0F));
        assertTrue(PearlCatchController.isWallAlignedWithTarget(315.0F, -45.0F));
        assertTrue(PearlCatchController.isWallAlignedWithTarget(350.0F, 10.0F));
        assertFalse(PearlCatchController.isWallAlignedWithTarget(65.0F, 0.0F));
        assertFalse(PearlCatchController.isWallAlignedWithTarget(90.0F, 0.0F));
        assertFalse(PearlCatchController.isWallAlignedWithTarget(180.0F, 0.0F));
        assertFalse(PearlCatchController.isWallAlignedWithTarget(270.0F, 0.0F));
    }

    private static BotTuning.Profile profile(JSONObject root) {
        return PresetTuning.profile(root, Difficulty.MEDIUM.level());
    }

    private static void set(JSONObject root, TuningKey key, Object value) {
        root.getJSONObject("defaults").put(key.key(), value);
    }
}

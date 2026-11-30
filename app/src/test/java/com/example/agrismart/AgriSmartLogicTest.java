package com.example.agrismart;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

/**
 * Tests unitaires des règles "pures" de l'application (sans téléphone ni Firebase) :
 * lecture des nombres saisis, prévision de récolte, étiquettes et traitements du diagnostic.
 * Lancer : clic droit sur ce fichier > Run 'AgriSmartLogicTest'.
 */
public class AgriSmartLogicTest {

    private static final double EPS = 1e-9;

    // ---------- AppHelper.parseNumber ----------

    @Test
    public void parseNumber_acceptsCommaAndDot() {
        assertEquals(3.5, AppHelper.parseNumber("3,5"), EPS);
        assertEquals(3.5, AppHelper.parseNumber("3.5"), EPS);
        assertEquals(12.5, AppHelper.parseNumber(" 12,5 "), EPS);
        assertEquals(1000.0, AppHelper.parseNumber("1 000"), EPS);
    }

    @Test
    public void parseNumber_acceptsArabicDigits() {
        assertEquals(3.5, AppHelper.parseNumber("٣٫٥"), EPS);          // ٣٫٥
        assertEquals(120.0, AppHelper.parseNumber("‏١٢٠"), EPS);  // marque RTL + ١٢٠
        assertEquals(25.0, AppHelper.parseNumber("۲۵"), EPS);               // ۲۵
    }

    @Test
    public void parseNumber_rejectsInvalidText() {
        assertNull(AppHelper.parseNumber(null));
        assertNull(AppHelper.parseNumber(""));
        assertNull(AppHelper.parseNumber("abc"));
        assertNull(AppHelper.parseNumber("NaN"));
        assertNull(AppHelper.parseNumber("Infinity"));
    }

    // ---------- HarvestActivity.weightedForecast ----------

    @Test
    public void forecast_matchesExampleInCode() {
        // (10,9 x 1 + 11,8 x 2 + 13,1 x 3) / 6 = 73,8 / 6 = 12,3
        assertEquals(12.3, HarvestActivity.weightedForecast(Arrays.asList(10.9, 11.8, 13.1)), 1e-6);
    }

    @Test
    public void forecast_usesOnlyLastFourSeasons() {
        // La 1re saison (1000) est ignorée : seules les 4 dernières comptent
        assertEquals(10.0, HarvestActivity.weightedForecast(Arrays.asList(1000.0, 10.0, 10.0, 10.0, 10.0)), EPS);
    }

    @Test
    public void forecast_singleSeasonIsItself() {
        assertEquals(5.0, HarvestActivity.weightedForecast(Collections.singletonList(5.0)), EPS);
    }

    // ---------- PlantScanActivity : étiquettes, traitements, cultures ----------

    @Test
    public void prettyLabel_and_speciesOf() {
        assertEquals("Tomato · Late blight", PlantScanActivity.prettyLabel("Tomato___Late_blight"));
        assertEquals("Pepper, bell", PlantScanActivity.speciesOf("Pepper,_bell___Bacterial_spot"));
        assertEquals("Corn", PlantScanActivity.speciesOf("Corn___Common_rust"));
    }

    @Test
    public void treatmentFor_mapsEachDiseaseFamily() {
        assertEquals(R.string.treat_healthy, PlantScanActivity.treatmentFor("Tomato___Healthy"));
        assertEquals(R.string.treat_healthy, PlantScanActivity.treatmentFor("Tomato · Healthy")); // libellé enregistré
        assertEquals(R.string.treat_virus, PlantScanActivity.treatmentFor("Tomato___Tomato_mosaic_virus"));
        assertEquals(R.string.treat_virus, PlantScanActivity.treatmentFor("Orange___Haunglongbing_(Citrus_greening)"));
        assertEquals(R.string.treat_powdery, PlantScanActivity.treatmentFor("Squash___Powdery_mildew"));
        assertEquals(R.string.treat_mildew, PlantScanActivity.treatmentFor("Potato___Late_blight"));
        assertEquals(R.string.treat_mildew, PlantScanActivity.treatmentFor("Mildiou"));
        assertEquals(R.string.treat_rust, PlantScanActivity.treatmentFor("Corn___Common_rust"));
        assertEquals(R.string.treat_bacterial, PlantScanActivity.treatmentFor("Peach___Bacterial_spot"));
        assertEquals(R.string.treat_mites, PlantScanActivity.treatmentFor("Tomato___Spider_mites Two-spotted_spider_mite"));
        assertEquals(R.string.treat_scab, PlantScanActivity.treatmentFor("Apple___Apple_scab"));
        assertEquals(R.string.treat_rot, PlantScanActivity.treatmentFor("Grape___Esca_(Black_Measles)"));
        assertEquals(R.string.treat_leaf_spot, PlantScanActivity.treatmentFor("Tomato___Leaf_Mold"));
        assertEquals(R.string.treat_generic, PlantScanActivity.treatmentFor("Inconnu"));
    }

    @Test
    public void speciesMatchesCrop_followsParcelCrop() {
        assertTrue(PlantScanActivity.speciesMatchesCrop("Tomato___Late_blight", "vegetable"));
        assertTrue(PlantScanActivity.speciesMatchesCrop("Pepper,_bell___Healthy", "vegetable"));
        assertTrue(PlantScanActivity.speciesMatchesCrop("Orange___Haunglongbing_(Citrus_greening)", "citrus"));
        assertTrue(PlantScanActivity.speciesMatchesCrop("Corn___Common_rust", "cereal"));
        assertFalse(PlantScanActivity.speciesMatchesCrop("Tomato___Late_blight", "olive"));
        assertFalse(PlantScanActivity.speciesMatchesCrop("Tomato___Late_blight", "citrus"));
        assertFalse(PlantScanActivity.speciesMatchesCrop("Grape___Black_rot", "date_palm"));
        assertTrue(PlantScanActivity.speciesMatchesCrop("Grape___Black_rot", "other"));
        assertTrue(PlantScanActivity.speciesMatchesCrop("Grape___Black_rot", null));
    }

    @Test
    public void cropWarningFor_onlyUncoveredCrops() {
        assertEquals(R.string.scan_crop_not_covered, PlantScanActivity.cropWarningFor("olive"));
        assertEquals(R.string.scan_crop_not_covered, PlantScanActivity.cropWarningFor("date_palm"));
        assertEquals(R.string.scan_crop_citrus, PlantScanActivity.cropWarningFor("citrus"));
        assertEquals(R.string.scan_crop_cereal, PlantScanActivity.cropWarningFor("cereal"));
        assertEquals(0, PlantScanActivity.cropWarningFor("vegetable"));
        assertEquals(0, PlantScanActivity.cropWarningFor("other"));
        assertEquals(0, PlantScanActivity.cropWarningFor(null));
    }
}

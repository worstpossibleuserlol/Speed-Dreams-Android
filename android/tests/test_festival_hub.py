import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[2]
HUB = ROOT / "android/app/src/main/java/org/speed_dreams/android/FestivalHubActivity.java"
MANIFEST = ROOT / "android/app/src/main/AndroidManifest.xml"
BOOTSTRAP = ROOT / "android/app/src/main/java/org/speed_dreams/android/BootstrapActivity.java"


class FestivalHubTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.hub = HUB.read_text(encoding="utf-8")
        cls.manifest = MANIFEST.read_text(encoding="utf-8")
        cls.bootstrap = BOOTSTRAP.read_text(encoding="utf-8")

    def test_festival_hub_is_registered_and_is_the_post_install_landing_screen(self):
        self.assertIn('android:name="org.speed_dreams.android.FestivalHubActivity"', self.manifest)
        self.assertIn("new Intent(this, FestivalHubActivity.class)", self.bootstrap)
        self.assertIn("new Intent(this, SpeedDreamsActivity.class)", self.hub)

    def test_original_festival_navigation_has_all_primary_sections(self):
        for tab in ('"HOME"', '"ARCADE"', '"SANDBOX"', '"GARAGE"', '"DEALERS"', '"MAP"'):
            self.assertIn(tab, self.hub)
        self.assertIn("HorizontalScrollView", self.hub)
        self.assertIn("KEYCODE_BUTTON_L1", self.hub)
        self.assertIn("KEYCODE_BUTTON_R1", self.hub)

    def test_arcade_lists_only_verified_tracks_under_engine_category_structure(self):
        self.assertIn("ARCADE_TRACK_LIMIT = 32", self.hub)
        self.assertIn("Math.min(ARCADE_TRACK_LIMIT, tracks.size())", self.hub)
        self.assertIn("listInstalledTracks()", self.hub)
        self.assertIn('new File(trackDirectory, id + ".xml")', self.hub)
        self.assertIn("readTrackModelName(descriptor)", self.hub)
        self.assertIn('"road/festival-island"', self.hub)

    def test_garage_reads_engine_car_model_directory_and_xml_descriptors(self):
        self.assertIn('new File(data, "cars/models")', self.hub)
        self.assertIn("listInstalledCars()", self.hub)
        self.assertIn('id + ".xml"', self.hub)
        self.assertIn("VERIFIED INSTALLED VEHICLE MODELS", self.hub)
        self.assertIn("A remembered shortcut does not replace the simulator", self.hub)
        self.assertIn('car + "-preview.jpg"', self.hub)
        self.assertIn("new VehiclePlaceholderView()", self.hub)

    def test_dealer_stock_is_unique_bounded_and_persisted_for_one_hour(self):
        self.assertIn("DEALER_REFRESH_MS = 60L * 60L * 1000L", self.hub)
        self.assertIn("Math.min(50, available.size())", self.hub)
        self.assertIn("1 + new Random().nextInt(upperBound)", self.hub)
        self.assertIn('putString(stockKey, saved)', self.hub)
        self.assertIn('putLong(expiryKey, expires)', self.hub)
        self.assertIn("Collections.shuffle(available", self.hub)
        self.assertIn("listInstalledCars()", self.hub)

    def test_multiple_dealers_have_independent_stock_keys(self):
        self.assertIn('"coast", "summit", "downtown"', self.hub)
        self.assertIn('"dealer_" + dealerId + "_stock"', self.hub)
        self.assertIn('"dealer_" + dealerId + "_expires"', self.hub)

    def test_dealer_countdown_stops_when_leaving_dealers_page(self):
        self.assertIn("startDealerTicker()", self.hub)
        self.assertIn("stopDealerTicker()", self.hub)
        self.assertIn('!"DEALERS".equals(currentPage)', self.hub)

    def test_sandbox_discloses_relief_track_and_free_roam_limit(self):
        self.assertIn("3D RELIEF INSTALLED", self.hub)
        self.assertIn("textured heightfield", self.hub)
        self.assertIn("matching non-flat physics profile", self.hub)
        self.assertIn("FREE-ROAM WORLD STREAMING: NOT YET AVAILABLE", self.hub)

    def test_map_is_rendered_from_heightfield_and_has_interactive_markers(self):
        self.assertIn("IslandMapView", self.hub)
        self.assertIn("terrainElevation(double x, double y)", self.hub)
        self.assertIn("drawRelief(Canvas canvas", self.hub)
        self.assertIn("final int columns = 72", self.hub)
        self.assertIn("final int rows = 78", self.hub)
        self.assertIn("festivalRoute(float width, float height)", self.hub)
        self.assertIn("segmentRoadElevation(distance, length, along)", self.hub)
        self.assertIn("segmentRoadElevation(distance, radius * arc, radius * angle)", self.hub)
        self.assertIn("onTouchEvent(android.view.MotionEvent event)", self.hub)
        self.assertIn("3D RELIEF PREVIEW", self.hub)

    def test_vehicle_track_shortcuts_do_not_claim_to_override_engine_setup(self):
        self.assertIn("remembered shortcut", self.hub)
        self.assertIn("Confirm the active car and track in Speed Dreams", self.hub)
        self.assertIn("new Intent(this, SpeedDreamsActivity.class)", self.hub)

    def test_focus_interactions_are_controller_friendly_and_subtle(self):
        self.assertIn("setOnFocusChangeListener", self.hub)
        self.assertIn("setElevation", self.hub)
        self.assertIn("scaleX(focused ? 1.025f : 1.0f)", self.hub)
        self.assertIn("HorizontalScrollView", self.hub)


if __name__ == "__main__":
    unittest.main()

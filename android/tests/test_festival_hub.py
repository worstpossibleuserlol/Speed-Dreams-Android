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

    def test_original_festival_navigation_has_all_primary_sections(self):
        for tab in ('"HOME"', '"ARCADE"', '"SANDBOX"', '"GARAGE"', '"DEALERS"', '"MAP"'):
            self.assertIn(tab, self.hub)

    def test_arcade_is_limited_to_32_real_installed_track_directories(self):
        self.assertIn("ARCADE_TRACK_LIMIT = 32", self.hub)
        self.assertIn("Math.min(ARCADE_TRACK_LIMIT, tracks.size())", self.hub)
        self.assertIn("listDirectories(tracksDirectory)", self.hub)

    def test_garage_only_lists_installed_car_directories_and_discloses_target_gap(self):
        self.assertIn("listDirectories(carsDirectory)", self.hub)
        self.assertIn("521 TARGET ROSTER", self.hub)
        self.assertIn("remaining roster slots do not", self.hub)
        self.assertIn("vehicle assets yet", self.hub)

    def test_dealer_stock_is_unique_bounded_and_persisted_for_one_hour(self):
        self.assertIn("DEALER_REFRESH_MS = 60L * 60L * 1000L", self.hub)
        self.assertIn("Math.min(50, available.size())", self.hub)
        self.assertIn("1 + new Random().nextInt(upperBound)", self.hub)
        self.assertIn('putString(stockKey, saved)', self.hub)
        self.assertIn('putLong(expiryKey, expires)', self.hub)
        self.assertIn("Collections.shuffle(available", self.hub)

    def test_multiple_dealers_have_independent_stock_keys(self):
        self.assertIn('"coast", "summit", "downtown"', self.hub)
        self.assertIn('"dealer_" + dealerId + "_stock"', self.hub)
        self.assertIn('"dealer_" + dealerId + "_expires"', self.hub)

    def test_dealer_countdown_stops_when_leaving_dealers_page(self):
        self.assertIn("startDealerTicker()", self.hub)
        self.assertIn("stopDealerTicker()", self.hub)
        self.assertIn('!"DEALERS".equals(currentPage)', self.hub)

    def test_sandbox_is_honestly_marked_as_a_map_preview_not_playable_world(self):
        self.assertIn("MAP PREVIEW ONLY", self.hub)
        self.assertIn("drivable open world", self.hub)
        self.assertIn("OPEN-WORLD DRIVING: NOT YET AVAILABLE", self.hub)

    def test_map_is_original_and_has_interactive_activity_markers(self):
        self.assertIn("IslandMapView", self.hub)
        self.assertIn("onTouchEvent(android.view.MotionEvent event)", self.hub)
        self.assertIn("CONCEPT MAP", self.hub)
        self.assertIn("NOT THE FORZA HORIZON 1 MAP", self.hub)

    def test_selected_shortcuts_do_not_claim_to_override_engine_setup(self):
        self.assertIn("final race selection", self.hub)
        self.assertIn("Confirm your vehicle and track in the simulator setup", self.hub)
        self.assertIn("new Intent(this, SpeedDreamsActivity.class)", self.hub)


if __name__ == "__main__":
    unittest.main()

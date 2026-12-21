import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[2]
UI_SOURCE = ROOT / "android/app/src/main/java/org/speed_dreams/android/ConsoleHomeActivity.java"
BUILD_WORKFLOW = ROOT / ".github/workflows/build-android-engine.yml"


class ConsoleHomeUiTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.ui = UI_SOURCE.read_text(encoding="utf-8")
        cls.workflow = BUILD_WORKFLOW.read_text(encoding="utf-8")

    def test_garage_action_opens_installed_vehicle_and_track_lists(self):
        self.assertIn('Button garage = smallButton("GARAGE")', self.ui)
        self.assertIn("showLibraryBrowser()", self.ui)
        self.assertIn('new File(data, "cars")', self.ui)
        self.assertIn('new File(data, "tracks")', self.ui)
        self.assertIn("java.util.Arrays.sort(names, String.CASE_INSENSITIVE_ORDER)", self.ui)

    def test_collection_totals_are_read_from_real_directories(self):
        self.assertIn("countChildDirectories(cars)", self.ui)
        self.assertIn("countChildDirectories(tracks)", self.ui)
        self.assertIn("new File(directory, name).isDirectory()", self.ui)
        self.assertIn('" VEHICLES     " + trackCount + " LOCATIONS"', self.ui)

    def test_content_browser_does_not_claim_to_change_race_selection(self):
        self.assertIn("Choose a car from the simulator's own setup screen", self.ui)
        self.assertIn("Choose a location from the simulator's race setup screen", self.ui)

    def test_hero_animation_respects_background_and_user_preference(self):
        self.assertIn("heroArtwork.stopAnimation();", self.ui)
        self.assertIn("heroArtwork.startAnimation();", self.ui)
        self.assertIn("if (motion.isChecked())", self.ui)

    def test_console_focus_has_a_subtle_depth_cue(self):
        self.assertIn("view.setElevation(dp(hasFocus ? 5 : 0))", self.ui)

    def test_obb_verification_checks_files_not_optional_directory_entries(self):
        self.assertIn("name.startswith(prefix)", self.workflow)
        self.assertIn('assert found, f"No files found under {prefix}"', self.workflow)
        self.assertNotIn('"speed-dreams-data/cars" in archive.namelist()', self.workflow)
        self.assertNotIn('"speed-dreams-data/tracks" in archive.namelist()', self.workflow)


if __name__ == "__main__":
    unittest.main()

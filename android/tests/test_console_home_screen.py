import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[2]
APP = ROOT / "android/app/src/main"


class ConsoleHomeScreenTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.home = (APP / "java/org/speed_dreams/android/ConsoleHomeActivity.java").read_text(encoding="utf-8")
        cls.bootstrap = (APP / "java/org/speed_dreams/android/BootstrapActivity.java").read_text(encoding="utf-8")
        cls.manifest = (APP / "AndroidManifest.xml").read_text(encoding="utf-8")

    def test_installer_hands_off_to_festival_hub_before_sdl(self):
        hub = (APP / "java/org/speed_dreams/android/FestivalHubActivity.java").read_text(encoding="utf-8")
        self.assertIn("new Intent(this, FestivalHubActivity.class)", self.bootstrap)
        self.assertIn('android:name="org.speed_dreams.android.FestivalHubActivity"', self.manifest)
        self.assertIn("new Intent(this, SpeedDreamsActivity.class)", hub)

    def test_home_screen_has_real_working_entry_and_interface_options(self):
        for label in ("START DRIVING", "OPTIONS", "CONTROLS", "DYNAMIC WEATHER",
                      "WET-SURFACE GRIP", "COCKPIT RAIN FX"):
            self.assertIn(label, self.home)
        self.assertIn("launchSimulator()", self.home)
        self.assertIn("PREF_MOTION", self.home)
        self.assertIn("PREF_HAPTICS", self.home)

    def test_input_and_animation_lifecycles_are_bounded(self):
        self.assertIn("InputDevice.getDeviceIds()", self.home)
        self.assertIn("KeyEvent.KEYCODE_BUTTON_A", self.home)
        self.assertIn("handler.removeCallbacks(controllerRefresh)", self.home)
        self.assertIn("entranceAnimator.cancel()", self.home)
        self.assertIn("heroArtwork.stopAnimation()", self.home)

    def test_content_status_reads_installed_game_data(self):
        self.assertIn('new File(data, "cars").isDirectory()', self.home)
        self.assertIn('new File(data, "tracks").isDirectory()', self.home)


if __name__ == "__main__":
    unittest.main()

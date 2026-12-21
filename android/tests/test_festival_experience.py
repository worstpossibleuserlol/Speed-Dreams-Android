import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[2]
JAVA = ROOT / "android/app/src/main/java/org/speed_dreams/android"
HUB = JAVA / "FestivalHubActivity.java"
PREVIEW = JAVA / "CharacterPreviewView.java"
DIALOGUE = JAVA / "FestivalDialogue.java"


class FestivalExperienceTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.hub = HUB.read_text(encoding="utf-8")
        cls.preview = PREVIEW.read_text(encoding="utf-8")
        cls.dialogue = DIALOGUE.read_text(encoding="utf-8")

    def test_settings_customization_character_navigation_exists(self):
        self.assertIn('"SETTINGS"', self.hub)
        self.assertIn('case "SETTINGS": content = buildSettingsPage()', self.hub)
        self.assertIn('case "CUSTOMIZE": content = buildCustomizePage()', self.hub)
        self.assertIn('case "CHARACTER": content = buildCharacterPage()', self.hub)
        self.assertIn('PREF_CHARACTER_GENDER = "character_gender"', self.hub)
        self.assertIn('putString(PREF_CHARACTER_GENDER, "male")', self.hub)

    def test_both_character_options_share_fixed_black_outfit(self):
        self.assertIn('saveCharacterGender("male")', self.hub)
        self.assertIn('saveCharacterGender("female")', self.hub)
        self.assertIn("BLACK SHIRT + BLACK PANTS", self.hub)
        self.assertIn('0xff090b0f', self.preview)
        self.assertIn('0xff101216', self.preview)

    def test_avatar_preview_is_real_opengl_view_with_preview_animations(self):
        self.assertIn("extends GLSurfaceView", self.preview)
        self.assertIn("GLES20.GL_DEPTH_TEST", self.preview)
        self.assertIn("setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY)", self.preview)
        self.assertIn("setAnimation(int animation)", self.preview)
        self.assertIn('addAnimationButton(controls, "IDLE", 0)', self.hub)
        self.assertIn('addAnimationButton(controls, "WALK", 1)', self.hub)
        self.assertIn('addAnimationButton(controls, "EXIT VEHICLE", 2)', self.hub)
        self.assertIn('addAnimationButton(controls, "RUN", 3)', self.hub)
        self.assertIn('addAnimationButton(controls, "LOOK AROUND", 4)', self.hub)
        self.assertIn('addAnimationButton(controls, "CELEBRATE", 5)', self.hub)
        self.assertIn("Math.min(5, value)", self.preview)

    def test_vehicle_customizer_uses_black_fade_and_persists_presets(self):
        self.assertIn('case "CAR_CUSTOMIZE": content = buildCarCustomizationPage()', self.hub)
        self.assertIn("transitionToPage(\"CAR_CUSTOMIZE\")", self.hub)
        self.assertIn("blackout.animate().alpha(1.0f)", self.hub)
        self.assertIn('transitionToPage("GARAGE")', self.hub)
        for category in ('"paint"', '"wheels"', '"tint"', '"suspension"'):
            self.assertIn(category, self.hub)
        self.assertIn('putString(prefKey, option)', self.hub)
        self.assertIn("native vehicle mesh", self.hub)

    def test_activity_board_saves_briefing_and_venue(self):
        self.assertIn('"TIME ATTACK"', self.hub)
        self.assertIn('"HIGHLAND CLIMB"', self.hub)
        self.assertIn('"COASTLINE RUN"', self.hub)
        self.assertIn('"PRECISION DRIVE"', self.hub)
        self.assertIn('"OPEN PRACTICE"', self.hub)
        self.assertIn('"DRIFT PRACTICE"', self.hub)
        self.assertIn('"ENDURANCE RUN"', self.hub)
        self.assertIn('"WET-WEATHER"', self.hub)
        self.assertIn('"NIGHT SESSION"', self.hub)
        self.assertIn('"SPRINT CIRCUIT"', self.hub)
        self.assertIn('"RIVAL GHOST"', self.hub)
        self.assertIn('"PHOTO TOUR"', self.hub)
        self.assertIn("PREF_SELECTED_ACTIVITY", self.hub)
        self.assertIn('putString(PREF_SELECTED_TRACK, venue)', self.hub)
        self.assertIn("custom event scoring is not wired yet", self.hub)

    def test_dialogue_is_original_text_and_pedestrian_runtime_is_not_misrepresented(self):
        self.assertIn("nearMissLines()", self.dialogue)
        self.assertIn("marshalLines()", self.dialogue)
        self.assertIn("friendlyLines()", self.dialogue)
        self.assertIn("annoyedLines()", self.dialogue)
        self.assertIn("stepAsideLines()", self.dialogue)
        self.assertIn("reportIncidentLines()", self.dialogue)
        self.assertIn("PEDESTRIANS ARE NOT SPAWNED IN THIS ENGINE YET", self.hub)
        self.assertIn("Dialogue is text-only", self.hub)
        self.assertNotIn("TTS", self.hub)
        self.assertNotIn("Coqui", self.hub)

    def test_cinematic_activity_is_registered_and_launchable(self):
        self.assertIn('case "CINEMATICS": content = buildCinematicsPage()', self.hub)
        self.assertIn("launchCutscene()", self.hub)
        self.assertIn('android:name="org.speed_dreams.android.FestivalCutsceneActivity"', 
                      (ROOT / "android/app/src/main/AndroidManifest.xml").read_text(encoding="utf-8"))
        cutscene = (JAVA / "FestivalCutsceneActivity.java").read_text(encoding="utf-8")
        self.assertIn("postInvalidateOnAnimation()", cutscene)
        self.assertIn("FESTIVAL ISLAND", cutscene)
        self.assertIn("drawFestivalCrowd(canvas, elapsed)", cutscene)
        self.assertIn("restart()", cutscene)

    def test_old_free_roam_limitation_is_preserved(self):
        self.assertIn("FREE-ROAM WORLD STREAMING: NOT YET AVAILABLE", self.hub)
        self.assertIn("actual vehicle-exit control", self.hub)
        self.assertIn("gameplay animation system are not connected", self.hub)


if __name__ == "__main__":
    unittest.main()

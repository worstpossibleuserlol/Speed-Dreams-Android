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

    def test_both_character_options_use_black_clothing_overlays(self):
        self.assertIn('saveCharacterGender("male")', self.hub)
        self.assertIn('saveCharacterGender("female")', self.hub)
        self.assertIn("BLACK SHIRT + BLACK PANTS", self.hub)
        html = (ROOT / "android/app/src/main/assets/character-preview.html").read_text(encoding="utf-8")
        self.assertIn("0x080a0e", html)
        self.assertIn("T-shirt", html)

    def test_avatar_preview_uses_pinned_third_party_rigged_models(self):
        html = (ROOT / "android/app/src/main/assets/character-preview.html").read_text(encoding="utf-8")
        self.assertIn("extends WebView", self.preview)
        self.assertIn("setAllowFileAccessFromFileURLs(true)", self.preview)
        self.assertIn("setBlockNetworkLoads(true)", self.preview)
        self.assertIn("file:///android_asset/character-preview.html", self.preview)
        self.assertIn("setCrowdDemo(boolean enabled)", self.preview)
        self.assertIn("setReaction(int value)", self.preview)
        self.assertIn("THREE.GLTFLoader", html)
        self.assertIn("THREE.SkeletonUtils.clone", html)
        self.assertIn("Superhero_Male_FullBody.gltf", html)
        self.assertIn("Superhero_Female_FullBody.gltf", html)
        self.assertIn("setAnimation(int value)", self.preview)
        for label in ("IDLE", "WALK", "EXIT VEHICLE", "RUN", "LOOK AROUND", "CELEBRATE"):
            self.assertIn('"' + label + '"', self.hub)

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
        self.assertIn('"CONVOY CRUISE"', self.hub)
        self.assertIn('"PIT LANE PRACTICE"', self.hub)
        self.assertIn('"CLEAN LAP SERIES"', self.hub)
        self.assertIn('"DUSK SHOWCASE"', self.hub)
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

    def test_asset_stager_is_invoked_before_apk_packaging(self):
        prepare = (ROOT / "android/prepare-apk-assets.sh").read_text(encoding="utf-8")
        self.assertIn("stage-festival-character-assets.py", prepare)
        self.assertIn("android/app/src/main/assets", prepare)
        self.assertIn("release()", self.hub)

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

    def test_crowd_page_uses_safe_non_contact_reactions(self):
        self.assertIn('case "CROWD": content = buildCrowdPage()', self.hub)
        self.assertIn("setCrowdDemo(true)", self.hub)
        self.assertIn("setReaction(1)", self.hub)
        self.assertIn("setReaction(2)", self.hub)
        self.assertIn("setReaction(3)", self.hub)
        self.assertIn("No contact, injury, takedown", self.hub)
        self.assertIn("no synthetic ai voice", self.hub.lower())

    def test_character_exit_reveal_cinematic_uses_rigged_preview_and_fades(self):
        self.assertIn("FestivalCharacterRevealActivity", self.hub)
        self.assertIn('primaryButton("PLAY CHARACTER EXIT SCENE")', self.hub)
        self.assertIn('android:name="org.speed_dreams.android.FestivalCharacterRevealActivity"',
                      (ROOT / "android/app/src/main/AndroidManifest.xml").read_text(encoding="utf-8"))
        reveal = (JAVA / "FestivalCharacterRevealActivity.java").read_text(encoding="utf-8")
        self.assertIn("preview.setAnimation(2)", reveal)
        self.assertIn('getString("character_gender", "male")', reveal)
        self.assertIn('blackout.animate().alpha(0.0f)', reveal)
        self.assertIn('preview.setPreviewReadyListener', reveal)
        self.assertIn('preview.setAnimation(0)', reveal)
        self.assertIn('removeCallbacksAndMessages(null)', reveal)

    def test_old_free_roam_limitation_is_preserved(self):
        self.assertIn("FREE-ROAM WORLD STREAMING: NOT YET AVAILABLE", self.hub)
        self.assertIn("actual vehicle-exit control", self.hub)
        self.assertIn("gameplay animation system are not connected", self.hub)


if __name__ == "__main__":
    unittest.main()

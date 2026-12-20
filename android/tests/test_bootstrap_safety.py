import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[2]
SOURCE = ROOT / "android/app/src/main/java/org/speed_dreams/android/BootstrapActivity.java"


class BootstrapSafetyTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.text = SOURCE.read_text(encoding="utf-8")

    def test_retry_workers_are_serialized(self):
        start = self.text.index("private void startInstall()")
        thread = self.text.index('new Thread(() -> {', start)
        guard = self.text.index("if (installRunning)", start)
        set_running = self.text.index("installRunning = true;", guard)
        self.assertLess(guard, set_running)
        self.assertLess(set_running, thread)
        self.assertIn("installRunning = false;", self.text)

    def test_complete_install_requires_all_runtime_roots(self):
        for directory in ('"cars"', '"tracks"', '"drivers"', '"config"', '"data"'):
            self.assertIn(directory, self.text)
        marker = self.text.index("marker.createNewFile()")
        validation = self.text.index("validateInstalledData(data);")
        self.assertLess(validation, marker)
        self.assertIn("marker.isFile() && hasCompleteGameData(data)", self.text)

    def test_storage_is_checked_before_first_extraction_entry(self):
        space = self.text.index("staging.getUsableSpace()")
        required = self.text.index("expectedTotalBytes + safetyMarginBytes", space)
        entries = self.text.index("Set<String> seenPaths", required)
        self.assertLess(space, required)
        self.assertLess(required, entries)
        self.assertIn("128L * 1024L * 1024L", self.text)


if __name__ == "__main__":
    unittest.main()

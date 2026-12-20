import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[2]
SOURCE = ROOT / "android/app/src/main/java/org/speed_dreams/android/BootstrapActivity.java"


class BootstrapInstallerUiTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.text = SOURCE.read_text(encoding="utf-8")

    def test_extraction_progress_is_determinate_and_byte_based(self):
        self.assertIn("progress.setIndeterminate(false)", self.text)
        self.assertIn("updateInstallProgress(copiedBytes, expectedTotalBytes)", self.text)
        self.assertIn("long expectedTotalBytes = 0", self.text)
        self.assertIn("formatBytes(completed)", self.text)
        self.assertIn("written; checking per-file CRCs", self.text)

    def test_missing_archive_offers_copy_path_and_retry(self):
        self.assertIn("getObbDir().getAbsolutePath()", self.text)
        self.assertIn("copyPathButton.setVisibility(View.VISIBLE)", self.text)
        self.assertIn("retryButton.setVisibility(View.VISIBLE)", self.text)
        self.assertIn("ClipData.newPlainText", self.text)

    def test_failed_install_can_be_retried(self):
        self.assertIn("retryButton.setOnClickListener(view -> startInstall())", self.text)
        self.assertIn("Installation failed", self.text)
        self.assertIn("retryButton.setEnabled(true)", self.text)

    def test_archive_integrity_guards_remain_before_activation(self):
        crc_check = self.text.index("if (crc.getValue() != entry.getCrc())")
        activation = self.text.index("if (!staging.renameTo(destination))")
        self.assertLess(crc_check, activation)
        self.assertIn("seenPaths.add(name)", self.text)
        self.assertIn("target.getCanonicalPath().startsWith(root)", self.text)


if __name__ == "__main__":
    unittest.main()

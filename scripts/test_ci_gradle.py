"""Exercise the real Gradle wrapper with controlled transport/test failures."""
import os
from pathlib import Path
import subprocess
from tempfile import TemporaryDirectory
import unittest

WRAPPER = Path(__file__).resolve().parent / "ci_gradle.sh"
FAKE_GRADLE = """#!/bin/bash
printf 'call\\n' >> "$COUNT_FILE"
case "$SCENARIO" in
  transient) if [ "$(wc -l < "$COUNT_FILE")" -lt 2 ]; then printf 'Could not resolve dependency\\nReceived status code 503 from server\\n'; exit 17; fi;;
  compile) printf 'Could not resolve dependency\\nReceived status code 503 from server\\ne: Kotlin compile failed\\n'; exit 23;;
  test) printf 'Could not resolve dependency\\nSocketTimeoutException\\nAssertionError\\n'; exit 31;;
  persistent) printf 'Could not GET resource\\nReceived status code 503 from server\\n'; exit 17;;
  unrelated) printf 'SocketTimeoutException\\n'; exit 9;;
esac
"""


class GradleRetryTest(unittest.TestCase):
    def test_only_dependency_transport_failures_are_retried(self):
        cases = (
            ("transient", ":app:assembleDebug", 0, 2),
            ("compile", ":app:compileDebugKotlin", 23, 1),
            ("test", ":app:connectedDebugAndroidTest", 31, 1),
            ("persistent", ":app:assembleDebug", 17, 3),
            ("unrelated", ":app:assembleDebug", 9, 1),
            ("persistent", ":app:testDebugUnitTest", 17, 1),
        )
        with TemporaryDirectory() as directory:
            root = Path(directory)
            for name, content in (("gradle", FAKE_GRADLE), ("sleep", "#!/bin/bash\nexit 0\n")):
                executable = root / name
                executable.write_text(content, encoding="utf-8")
                executable.chmod(0o755)
            count = root / "count"
            for scenario, task, code, calls in cases:
                with self.subTest(scenario=scenario, task=task):
                    count.write_text("", encoding="utf-8")
                    env = dict(os.environ, PATH=f"{root}:{os.environ['PATH']}",
                               COUNT_FILE=str(count), SCENARIO=scenario)
                    result = subprocess.run(["bash", str(WRAPPER), task], env=env,
                                            capture_output=True, text=True, timeout=10)
                    self.assertEqual(result.returncode, code, result.stdout + result.stderr)
                    self.assertEqual(len(count.read_text().splitlines()), calls)


if __name__ == "__main__":
    unittest.main()

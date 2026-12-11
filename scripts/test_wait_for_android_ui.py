import unittest
from unittest.mock import Mock

from wait_for_android_ui import ReadinessError, focused_home, home_package, wait_for_ui

HOME = "com.google.android.apps.nexuslauncher"
FOCUSED = f"  mCurrentFocus=Window{{abc u0 {HOME}/.NexusLauncherActivity}}\n  mFocusedApp=ActivityRecord{{abc u0 {HOME}/.NexusLauncherActivity t1}}"
ANR = "12-11 10:31:04.586 562 2285 I am_anr : [0,1159,com.google.android.apps.nexuslauncher]"


class AndroidUiReadinessTest(unittest.TestCase):
    def fake_adb(self, windows, events=None):
        samples = iter(windows)
        events = iter(events) if events is not None else None

        def run(*args):
            if args[0] == "logcat":
                return next(events) if events is not None else "--------- beginning of events"
            if args[1:3] == ("cmd", "package"):
                return f"priority=0\n{HOME}/.NexusLauncherActivity\n"
            if args[1:3] == ("wm", "dismiss-keyguard"):
                return ""
            if args[1:3] == ("dumpsys", "window"):
                return next(samples)
            self.fail(f"Unexpected ADB call: {args}")

        return Mock(side_effect=run)

    def test_focus_is_required_for_both_window_and_activity(self):
        self.assertTrue(focused_home(FOCUSED, HOME))
        self.assertFalse(focused_home("mCurrentFocus=null\n" + FOCUSED.splitlines()[1], HOME))
        self.assertFalse(focused_home(FOCUSED.splitlines()[0], HOME))
        self.assertFalse(focused_home(FOCUSED, "com.other"))
        self.assertIsNone(home_package("com.android.settings/.FallbackHome"))

    def test_transient_focus_resets_three_sample_requirement(self):
        run = self.fake_adb([FOCUSED, "mCurrentFocus=null", FOCUSED, FOCUSED, FOCUSED])
        wait_for_ui(run, pause=lambda _: None, attempts=5)
        self.assertEqual(sum(c.args[1:3] == ("dumpsys", "window") for c in run.call_args_list), 5)
        self.assertEqual(sum(c.args[1:3] == ("wm", "dismiss-keyguard") for c in run.call_args_list), 1)

    def test_existing_boot_anr_fails_before_input_or_focus_checks(self):
        run = self.fake_adb([], events=[ANR])
        with self.assertRaisesRegex(ReadinessError, "ANR before instrumentation"):
            wait_for_ui(run, pause=lambda _: None)
        self.assertEqual(run.call_count, 1)

    def test_anr_at_final_readiness_sample_fails_closed(self):
        run = self.fake_adb([FOCUSED] * 3, events=["", "", "", ANR])
        with self.assertRaisesRegex(ReadinessError, "ANR before instrumentation"):
            wait_for_ui(run, pause=lambda _: None)

    def test_unfocused_launcher_never_passes(self):
        run = self.fake_adb(["mCurrentFocus=null"] * 4)
        with self.assertRaisesRegex(ReadinessError, "No stable focused home"):
            wait_for_ui(run, pause=lambda _: None, attempts=4)


if __name__ == "__main__":
    unittest.main()

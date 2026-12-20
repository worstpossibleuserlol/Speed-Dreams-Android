import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[2]
SOURCE = ROOT / "engine/speed-dreams-code/src/modules/graphic/ssggraph/grsmoke.cpp"


class SmokeParticleGuardTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.text = SOURCE.read_text(encoding="utf-8")

    def body(self, signature, next_marker):
        start = self.text.rindex(signature)
        end = self.text.index(next_marker, start)
        return self.text[start:end]

    def test_smoke_count_is_bounded_and_allocation_is_checked(self):
        body = self.body("grInitSmoke(const int index)", "/**")
        self.assertIn("std::isfinite((double)configuredSmokeCount)", body)
        self.assertIn("configuredSmokeCount >= MAX_SMOKE_NUMBER", body)
        self.assertLess(body.index("if (!timeSmoke || !timeFire || !smokeList)"),
                        body.index("memset(timeSmoke"))
        self.assertIn("new (std::nothrow)", body)

    def test_reinitialization_releases_existing_timer_resources(self):
        body = self.body("grInitSmoke(const int index)", "/**")
        ready = body.index("grSmokeCarCount == index && index > 0")
        cleanup = body.index("grShutdownSmoke();", ready)
        allocation = body.index("new (std::nothrow)", cleanup)
        self.assertLess(ready, cleanup)
        self.assertLess(cleanup, allocation)

    def test_per_car_indexes_are_checked_before_timer_access(self):
        body = self.body("grAddSmoke(tCarElt *car, const double t)", "/**")
        guard = body.index("car->index >= grSmokeCarCount")
        wheel_timer = body.index("timeSmoke[car->index * 4 + i]")
        fire_timer = body.index("timeFire[index]")
        self.assertLess(guard, wheel_timer)
        self.assertLess(guard, fire_timer)
        self.assertIn("!timeSmoke || !timeFire ||\n        !smokeList", body)

    def test_missing_surface_and_track_data_are_safe(self):
        body = self.body("grAddSmoke(tCarElt *car, const double t)", "/**")
        self.assertIn("car->priv.wheel[i].seg->surface &&", body)
        self.assertIn("car->priv.wheel[i].seg->surface->material", body)
        self.assertIn("grTrack ? grTrack->local.water : 0", body)
        self.assertLess(body.index("sd.Init(0.8f"), body.index("if (car->priv.wheel[i].seg"))

    def test_exhaust_instrument_is_validated_before_dereference(self):
        body = self.body("grAddSmoke(tCarElt *car, const double t)", "/**")
        guard = body.index("if (curInst->monitored &&")
        read = body.index("*(curInst->monitored)", guard)
        self.assertLess(guard, read)
        self.assertIn("std::fabs((double)curInst->maxValue) > 1e-8", body)

    def test_smoke_update_and_shutdown_tolerate_partial_state(self):
        update = self.body("grUpdateSmoke(const double t)", "/**")
        self.assertIn("!smokeList || !SmokeAnchor", update)
        self.assertIn("!it->smoke || !it->smoke->isAlive()", update)
        shutdown = self.body("grShutdownSmoke()", "void ssgVtxTableSmoke::copy_from")
        self.assertIn("delete [] timeSmoke", shutdown)
        self.assertIn("delete [] timeFire", shutdown)
        self.assertIn("grSmokeCarCount = 0", shutdown)


if __name__ == "__main__":
    unittest.main()

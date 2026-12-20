/* SPDX-License-Identifier: GPL-2.0-or-later */
#include <cassert>
#include <cmath>
#include <limits>
#include "../../engine/speed-dreams-code/src/modules/graphic/ssggraph/windshield_effects.h"

int main()
{
    using namespace sdwindshield;
    const double nan = std::numeric_limits<double>::quiet_NaN();
    const double inf = std::numeric_limits<double>::infinity();

    // The wiper advances by the same amount over one second at different FPS.
    double phase60 = 0.0;
    double phase30 = 0.0;
    for (int i = 0; i < 60; ++i)
        phase60 = advanceWiperPhase(phase60, 1.0 / 60.0, 0.8);
    for (int i = 0; i < 30; ++i)
        phase30 = advanceWiperPhase(phase30, 1.0 / 30.0, 0.8);
    assert(std::fabs(phase60 - phase30) < 1e-9);

    // Bad frame times do not move or poison the phase; long stalls are capped.
    assert(clampFrameDelta(-1.0) == 0.0);
    assert(clampFrameDelta(nan) == 0.0);
    assert(clampFrameDelta(inf) == 0.0);
    assert(std::fabs(advanceWiperPhase(0.25, 1.0, 1.0)
                   - advanceWiperPhase(0.25, 0.1, 1.0)) < 1e-12);
    assert(std::isfinite(advanceWiperPhase(nan, inf, nan)));

    // Droplets stay in the visible NDC range and drift is bounded.
    for (int i = 0; i <= 100; ++i) {
        const double t = dropletTravel(i * 0.1, 0.07, 0.31);
        const double y = wrappedDropletY(0.7, t);
        assert(std::isfinite(t) && t >= 0.0 && t < 1.0);
        assert(std::isfinite(y) && y >= -1.05 && y <= 1.05);
    }
    assert(dropletTravel(nan, inf, nan) == 0.0);
    assert(safeHorizontalSpeed(-80.0) == 80.0);
    assert(safeHorizontalSpeed(999.0) == 400.0);
    assert(safeHorizontalSpeed(nan) == 0.0);
    assert(safeHorizontalDrift(1000.0) == 0.08);
    assert(safeHorizontalDrift(-1000.0) == -0.08);
    assert(safeHorizontalDrift(nan) == 0.0);

    // Rain-streak phase remains finite for invalid clocks and periods.
    assert(safeStreakPeriod(0.0, 0.02) == 0.02);
    assert(safeStreakPeriod(-1.0, 0.02) == 0.02);
    assert(safeStreakPeriod(nan, 0.02) == 0.02);
    assert(safeStreakPeriod(inf, 0.02) == 0.02);
    assert(safeStreakPhase(nan, 0.0) == 0.0);
    assert(safeStreakPhase(inf, inf) == 0.0);
    assert(safeStreakPhase(-1.0, 0.5) == 0.0);
    for (int i = 0; i < 100; ++i) {
        const double phase = safeStreakPhase(i * 0.137, 0.03 + i * 0.01);
        assert(std::isfinite(phase) && phase >= 0.0 && phase < 1.0);
    }
    assert(safeStreakLength(nan, 0.02, 0.1) == 0.02);
    assert(safeStreakLength(inf, 0.02, 0.1) == 0.02);
    assert(safeStreakLength(100.0, 0.02, 0.1) == 0.1);

    // The wiper only clears beads lying close to the active blade segment.
    assert(wiperBladeCoverage(0.0, 0.0, -0.5, 0.0, 0.5, 0.0, 0.05) > 0.99);
    assert(wiperBladeCoverage(0.0, 0.2, -0.5, 0.0, 0.5, 0.0, 0.05) == 0.0);
    assert(wiperBladeCoverage(0.7, 0.0, -0.5, 0.0, 0.5, 0.0, 0.05) == 0.0);
    assert(wiperBladeCoverage(nan, inf, 0.0, 0.0, 0.0, 0.0, nan) == 0.0);

    // Rain replenishes a bead; a blade pass clears it; dry weather slowly
    // removes what remains after the rain has stopped.
    const double wet = updateDropletWetness(0.2, 1.0, 0.1, 0.0);
    assert(wet > 0.2 && wet <= 1.0);
    const double wiped = updateDropletWetness(wet, 0.0, 0.1, 1.0);
    assert(wiped < wet && wiped == 0.0);
    const double drying = updateDropletWetness(0.5, 0.0, 0.1, 0.0);
    assert(drying < 0.5 && drying > 0.0);
    assert(updateDropletWetness(nan, inf, inf, nan) == 0.0);
    return 0;
}

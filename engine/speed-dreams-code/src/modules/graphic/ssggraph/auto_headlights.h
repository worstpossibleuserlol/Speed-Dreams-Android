/* SPDX-License-Identifier: GPL-2.0-or-later */
#ifndef SD_AUTO_HEADLIGHTS_H
#define SD_AUTO_HEADLIGHTS_H

#include <cmath>

namespace sdautoheadlights {

// TrackLocalInfo::water is a discrete 0..3 level, while rain is a
// discrete 0..3 strength. TR_RAIN_RANDOM (4) is a race setup sentinel,
// not a live rain level, so only actual rain strengths trigger the lights.
inline bool shouldEnableLowBeam(double trackWater, int rainStrength)
{
    const bool standingWater = std::isfinite(trackWater) && trackWater >= 1.0;
    const bool activeRain = rainStrength >= 1 && rainStrength <= 3;
    return standingWater || activeRain;
}

} // namespace sdautoheadlights

#endif // SD_AUTO_HEADLIGHTS_H

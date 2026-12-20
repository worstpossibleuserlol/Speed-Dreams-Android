/* SPDX-License-Identifier: GPL-2.0-or-later */
#ifndef SD_AUTO_HEADLIGHTS_H
#define SD_AUTO_HEADLIGHTS_H

#include <cmath>

namespace sdautoheadlights {

// TrackLocalInfo::water and rain are discrete 0..3 levels. TR_RAIN_RANDOM
// (4) is a race setup sentinel, not a live rain level.
inline bool shouldEnableLowBeam(double trackWater, int rainStrength,
                                double secondsAfterMidnight)
{
    const bool standingWater = std::isfinite(trackWater) && trackWater >= 1.0;
    const bool activeRain = rainStrength >= 1 && rainStrength <= 3;

    // TrackLocalInfo::timeofday is seconds from local midnight.
    const bool validTime = std::isfinite(secondsAfterMidnight) &&
                           secondsAfterMidnight >= 0.0 &&
                           secondsAfterMidnight < 86400.0;
    const bool night = validTime &&
        (secondsAfterMidnight < 6.0 * 3600.0 ||
         secondsAfterMidnight >= 18.0 * 3600.0);

    return standingWater || activeRain || night;
}

} // namespace sdautoheadlights

#endif // SD_AUTO_HEADLIGHTS_H

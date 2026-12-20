/* SPDX-License-Identifier: GPL-2.0-or-later */
#ifndef SD_SKY_FOG_H
#define SD_SKY_FOG_H

#include <algorithm>
#include <cmath>

namespace sdskyfog {

inline double fogDensity(double visibilityMeters, double sqrtMinusLog01)
{
    // Typical track visibility is expressed in metres. A zero/negative
    // value should produce dense but finite fog; an invalid value uses a
    // neutral 10 km fallback rather than poisoning GL state.
    double safeVisibility;
    if (std::isnan(visibilityMeters))
        safeVisibility = 10000.0;
    else if (std::isinf(visibilityMeters))
        safeVisibility = visibilityMeters > 0.0 ? 1000000.0 : 100.0;
    else
        safeVisibility = std::max(100.0, std::min(1000000.0, visibilityMeters));

    const double numerator = std::isfinite(sqrtMinusLog01)
        ? std::max(0.0, std::min(10.0, sqrtMinusLog01))
        : 2.145966026289347;

    const double density = numerator / safeVisibility;
    if (!std::isfinite(density))
        return 0.1;
    return std::max(0.000001, std::min(0.1, density));
}

} // namespace sdskyfog

#endif // SD_SKY_FOG_H

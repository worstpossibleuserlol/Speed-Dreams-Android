/* SPDX-License-Identifier: GPL-2.0-or-later */
#ifndef SD_TIRE_SPRAY_H
#define SD_TIRE_SPRAY_H

#include <algorithm>
#include <cmath>

namespace sdtire_spray {

inline double finiteOrZero(double value)
{
    return std::isfinite(value) ? value : 0.0;
}

inline double clampUnit(double value)
{
    value = finiteOrZero(value);
    return std::max(0.0, std::min(1.0, value));
}

inline double safeSpeed(double speedMetersPerSecond)
{
    return std::max(0.0, std::min(200.0, finiteOrZero(speedMetersPerSecond)));
}

// A little water at parking-lot speeds should not create a large particle
// cloud. Spray ramps in over 4..20 m/s and remains proportional to film.
inline double sprayStrength(double waterFilm, double speedMetersPerSecond)
{
    const double speedFactor = clampUnit((safeSpeed(speedMetersPerSecond) - 4.0) / 16.0);
    return clampUnit(waterFilm) * speedFactor;
}

inline bool shouldEmitWaterSpray(double waterFilm, double speedMetersPerSecond)
{
    return clampUnit(waterFilm) >= 0.04 &&
           safeSpeed(speedMetersPerSecond) >= 5.0 &&
           sprayStrength(waterFilm, speedMetersPerSecond) > 0.02;
}

inline double trailingVelocityFactor(double strength)
{
    return 0.025 + 0.075 * clampUnit(strength);
}

inline double liftVelocity(double strength)
{
    return 0.08 + 0.42 * clampUnit(strength);
}

inline double particleLifetimeFactor(double strength)
{
    return 0.12 + 0.30 * clampUnit(strength);
}

} // namespace sdtire_spray

#endif // SD_TIRE_SPRAY_H

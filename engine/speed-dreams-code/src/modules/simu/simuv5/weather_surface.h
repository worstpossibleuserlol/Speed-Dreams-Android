/* SPDX-License-Identifier: GPL-2.0-or-later */

#ifndef SD_WEATHER_SURFACE_H
#define SD_WEATHER_SURFACE_H

#include <algorithm>
#include <cmath>

namespace sdweather
{
inline double finiteOrZero(double value)
{
    return std::isfinite(value) ? value : 0.0;
}

inline double clampUnit(double value)
{
    value = finiteOrZero(value);
    return std::max(0.0, std::min(1.0, value));
}

// Wear is represented as 0..1, where 1 means no usable tread remains.
// Treat non-finite wear conservatively as a fully worn tyre.
inline double treadDepthFromWear(double currentWear)
{
    if (!std::isfinite(currentWear))
        return 0.0;
    return 1.0 - clampUnit(currentWear);
}

// Per-wheel water film. Rain adds film while tyre speed and tread evacuate it.
// All inputs use SI units except rainIntensity and treadDepth (both 0..1).
inline double updateWaterFilm(double currentFilm, double rainIntensity,
                              double speedMetersPerSecond, double treadDepth,
                              double drainageFactor, double deltaSeconds)
{
    const double dt = std::max(0.0, std::min(finiteOrZero(deltaSeconds), 0.25));
    const double film = clampUnit(currentFilm);
    const double rain = clampUnit(rainIntensity);
    const double tread = clampUnit(treadDepth);
    const double speed = std::max(0.0, std::min(finiteOrZero(speedMetersPerSecond), 200.0));
    const double drainageSetting = std::max(0.0, std::min(finiteOrZero(drainageFactor), 10.0));
    const double drainage = 0.012
        + speed * (0.00025 + tread * 0.0010)
        * (0.5 + drainageSetting * 0.25);
    const double inflow = rain * 0.18;
    return clampUnit(film + (inflow - drainage * (0.35 + film)) * dt);
}

// A bounded high-speed water-film penalty. Worn tread is less able to evacuate
// water, so the penalty rises with film, speed and tread loss.
inline double aquaplaningGripFactor(double waterFilm, double treadDepth,
                                    double speedMetersPerSecond)
{
    const double film = clampUnit(waterFilm);
    const double tread = clampUnit(treadDepth);
    const double speed = std::max(0.0, std::min(finiteOrZero(speedMetersPerSecond), 200.0));
    const double speedFactor = clampUnit((speed - 20.0) / 45.0);
    const double wornTreadFactor = 1.0 - tread * 0.70;
    return 1.0 - std::min(0.35, film * speedFactor * wornTreadFactor * 0.35);
}
} // namespace sdweather

#endif // SD_WEATHER_SURFACE_H

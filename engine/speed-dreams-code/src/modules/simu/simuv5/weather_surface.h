/* SPDX-License-Identifier: GPL-2.0-or-later */

#ifndef SD_WEATHER_SURFACE_H
#define SD_WEATHER_SURFACE_H

#include <algorithm>

namespace sdweather
{
inline double clampUnit(double value)
{
    return std::max(0.0, std::min(1.0, value));
}

// Per-wheel water film. Rain adds film while tyre speed and tread evacuate it.
// All inputs use SI units except rainIntensity and treadDepth (both 0..1).
inline double updateWaterFilm(double currentFilm, double rainIntensity,
                              double speedMetersPerSecond, double treadDepth,
                              double drainageFactor, double deltaSeconds)
{
    const double dt = std::max(0.0, std::min(deltaSeconds, 0.25));
    const double rain = clampUnit(rainIntensity);
    const double tread = clampUnit(treadDepth);
    const double speed = std::max(0.0, speedMetersPerSecond);
    const double drainage = 0.012
        + speed * (0.00025 + tread * 0.0010)
        * (0.5 + std::max(0.0, drainageFactor) * 0.25);
    const double inflow = rain * 0.18;
    return clampUnit(currentFilm + (inflow - drainage * (0.35 + currentFilm)) * dt);
}

// A bounded high-speed water-film penalty. Worn tread is less able to evacuate
// water, so the penalty rises with film, speed and tread loss.
inline double aquaplaningGripFactor(double waterFilm, double treadDepth,
                                    double speedMetersPerSecond)
{
    const double film = clampUnit(waterFilm);
    const double tread = clampUnit(treadDepth);
    const double speed = std::max(0.0, speedMetersPerSecond);
    const double speedFactor = clampUnit((speed - 20.0) / 45.0);
    const double wornTreadFactor = 1.0 - tread * 0.70;
    return 1.0 - std::min(0.35, film * speedFactor * wornTreadFactor * 0.35);
}
} // namespace sdweather

#endif // SD_WEATHER_SURFACE_H

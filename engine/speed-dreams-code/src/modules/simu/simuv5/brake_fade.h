/* SPDX-License-Identifier: GPL-2.0-or-later */
#ifndef SD_BRAKE_FADE_H
#define SD_BRAKE_FADE_H

#include <algorithm>
#include <cmath>

namespace sdbrake {

inline double finiteOrZero(double value)
{
    return std::isfinite(value) ? value : 0.0;
}

inline double clampUnit(double value)
{
    return std::max(0.0, std::min(1.0, finiteOrZero(value)));
}

inline double clampRange(double value, double maximum)
{
    return std::max(0.0, std::min(maximum, finiteOrZero(value)));
}

// Preserves the existing per-step heat/cooling model while constraining
// external physics values before multiplication.
inline double updateTemperature(double currentTemperature,
                                double brakePressure,
                                double rotorRadius,
                                double wheelAngularSpeed,
                                double vehicleSpeed)
{
    const double temperature = clampUnit(currentTemperature);
    const double pressure = clampRange(brakePressure, 2000000.0);
    const double radius = clampRange(rotorRadius, 2.5);
    const double wheelSpeed = clampRange(std::fabs(finiteOrZero(wheelAngularSpeed)), 300.0);
    const double carSpeed = clampRange(std::fabs(finiteOrZero(vehicleSpeed)), 300.0);

    const double cooling = carSpeed * 0.0001 + 0.0002;
    const double heating = pressure * radius * wheelSpeed * 0.00000000005;
    return clampUnit(temperature - cooling + heating);
}

// No fade below 65% of the normalized heat range, then a linear fade
// capped at 28% when the brake reaches the maximum normalized temperature.
inline double fadeFactor(double temperature)
{
    const double heat = clampUnit(temperature);
    const double fadeProgress = clampUnit((heat - 0.65) / 0.35);
    return 1.0 - 0.28 * fadeProgress;
}

} // namespace sdbrake

#endif // SD_BRAKE_FADE_H

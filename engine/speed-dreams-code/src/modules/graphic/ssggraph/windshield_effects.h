/* SPDX-License-Identifier: GPL-2.0-or-later */
#ifndef SD_WINDSHIELD_EFFECTS_H
#define SD_WINDSHIELD_EFFECTS_H

#include <algorithm>
#include <cmath>

namespace sdwindshield {

inline double finiteOr(double value, double fallback)
{
    return std::isfinite(value) ? value : fallback;
}

inline double clampUnit(double value)
{
    if (!std::isfinite(value))
        return 0.0;
    return value < 0.0 ? 0.0 : (value > 1.0 ? 1.0 : value);
}

inline double clampFrameDelta(double deltaSeconds)
{
    if (!std::isfinite(deltaSeconds) || deltaSeconds <= 0.0)
        return 0.0;
    return deltaSeconds > 0.1 ? 0.1 : deltaSeconds;
}

inline double advanceWiperPhase(double phase, double deltaSeconds, double intensity)
{
    if (!std::isfinite(phase))
        phase = 0.0;
    phase -= std::floor(phase);
    const double rate = 0.55 + 1.25 * clampUnit(intensity);
    const double next = phase + clampFrameDelta(deltaSeconds) * rate;
    return next - std::floor(next);
}

inline double dropletTravel(double elapsedSeconds, double speed, double phase)
{
    const double time = std::max(0.0, finiteOr(elapsedSeconds, 0.0));
    const double rate = std::max(0.0, std::min(2.0, finiteOr(speed, 0.0)));
    const double offset = clampUnit(phase);
    const double travel = std::fmod(time * rate + offset, 1.0);
    return std::isfinite(travel) ? travel : 0.0;
}

inline double wrappedDropletY(double baseY, double travel)
{
    double y = finiteOr(baseY, 0.0) - clampUnit(travel) * 1.8;
    while (y < -1.05)
        y += 2.1;
    while (y > 1.05)
        y -= 2.1;
    return y;
}

inline double wiperBladeCoverage(double x, double y,
                                 double pivotX, double pivotY,
                                 double tipX, double tipY,
                                 double halfWidth)
{
    x = finiteOr(x, 0.0);
    y = finiteOr(y, 0.0);
    pivotX = finiteOr(pivotX, 0.0);
    pivotY = finiteOr(pivotY, 0.0);
    tipX = finiteOr(tipX, pivotX);
    tipY = finiteOr(tipY, pivotY);

    const double dx = tipX - pivotX;
    const double dy = tipY - pivotY;
    const double lengthSquared = dx * dx + dy * dy;
    if (!std::isfinite(lengthSquared) || lengthSquared < 1e-8)
        return 0.0;

    const double projection = ((x - pivotX) * dx + (y - pivotY) * dy)
                            / lengthSquared;
    if (projection < 0.0 || projection > 1.0)
        return 0.0;

    const double closestX = pivotX + projection * dx;
    const double closestY = pivotY + projection * dy;
    const double distance = std::sqrt(
        (x - closestX) * (x - closestX) +
        (y - closestY) * (y - closestY));
    const double width = std::max(0.001, std::fabs(finiteOr(halfWidth, 0.045)));
    return clampUnit(1.0 - distance / width);
}

// Persistent per-droplet water state. Rain replenishes beads, natural drying
// removes a small amount, and blade coverage removes water much faster.
inline double updateDropletWetness(double currentWetness, double rainIntensity,
                                   double deltaSeconds, double bladeCoverage)
{
    const double dt = clampFrameDelta(deltaSeconds);
    const double wetness = clampUnit(currentWetness);
    const double rain = clampUnit(rainIntensity);
    const double coverage = clampUnit(bladeCoverage);
    const double replenishment = rain * 0.75 * dt;
    const double drying = (0.025 + (1.0 - rain) * 0.045) * dt;
    const double wiping = coverage * 7.0 * dt;
    return clampUnit(wetness + replenishment - drying - wiping);
}

inline double safeStreakPeriod(double candidatePeriod,
                                  double minimumPeriod)
{
    const double minimum = std::max(0.001,
        std::min(10.0, finiteOr(minimumPeriod, 0.01)));
    const double candidate = finiteOr(candidatePeriod, minimum);
    return std::max(minimum, std::min(10.0, candidate));
}

inline double safeStreakPhase(double elapsedSeconds, double periodSeconds)
{
    const double period = safeStreakPeriod(periodSeconds, 0.001);
    const double elapsed = std::max(0.0, finiteOr(elapsedSeconds, 0.0));
    const double phase = std::fmod(elapsed, period) / period;
    if (!std::isfinite(phase) || phase < 0.0)
        return 0.0;
    return phase >= 1.0 ? 0.9999999999999999 : phase;
}

inline double safeStreakLength(double candidateLength, double minimumLength,
                               double maximumLength)
{
    const double minimum = std::max(0.0,
        std::min(10.0, finiteOr(minimumLength, 0.0)));
    const double maximum = std::max(minimum,
        std::min(10.0, finiteOr(maximumLength, minimum)));
    const double candidate = finiteOr(candidateLength, minimum);
    return std::max(minimum, std::min(maximum, candidate));
}

inline double safeHorizontalSpeed(double speed)
{
    return std::max(0.0, std::min(400.0, std::fabs(finiteOr(speed, 0.0))));
}

inline double safeHorizontalDrift(double speed)
{
    const double value = finiteOr(speed, 0.0) * 0.0008;
    return std::max(-0.08, std::min(0.08, value));
}

} // namespace sdwindshield

#endif // SD_WINDSHIELD_EFFECTS_H

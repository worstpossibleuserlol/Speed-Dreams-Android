/* SPDX-License-Identifier: GPL-2.0-or-later */
#ifndef SD_TEXTURE_LIMITS_H
#define SD_TEXTURE_LIMITS_H

#include <cstddef>
#include <limits>

namespace sdtexture {

// Bound individual decoded images independently from the source-asset tier.
// This protects Android memory use; high-resolution originals remain on disk
// and are selected/streamed separately by the texture pipeline.
static const size_t MAX_DECODED_TEXTURE_BYTES = 256u * 1024u * 1024u;

inline size_t decodedImageBytes(int width, int height, int channels)
{
    if (width <= 0 || height <= 0 || channels < 1 || channels > 4)
        return 0;

    const size_t w = (size_t)width;
    const size_t h = (size_t)height;
    const size_t c = (size_t)channels;
    const size_t limit = std::numeric_limits<size_t>::max();
    if (w > limit / h)
        return 0;
    const size_t pixels = w * h;
    if (pixels > limit / c)
        return 0;
    return pixels * c;
}

inline bool isSafeDecodedImage(int width, int height, int channels)
{
    const size_t bytes = decodedImageBytes(width, height, channels);
    return bytes > 0 && bytes <= MAX_DECODED_TEXTURE_BYTES;
}

} // namespace sdtexture

#endif // SD_TEXTURE_LIMITS_H

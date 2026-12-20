/* SPDX-License-Identifier: GPL-2.0-or-later */
#include <cassert>
#include <cstddef>
#include <limits>
#include "../../engine/speed-dreams-code/src/modules/graphic/ssggraph/texture_limits.h"

int main()
{
    using namespace sdtexture;
    assert(isSafeDecodedImage(2048, 2048, 4));
    assert(isSafeDecodedImage(8192, 8192, 1));
    assert(isSafeDecodedImage(8192, 8192, 4));
    assert(!isSafeDecodedImage(16384, 8192, 4));
    assert(!isSafeDecodedImage(0, 2048, 4));
    assert(!isSafeDecodedImage(2048, -1, 4));
    assert(!isSafeDecodedImage(2048, 2048, 0));
    assert(!isSafeDecodedImage(2048, 2048, 5));
    assert(decodedImageBytes(2048, 2048, 4) == 16u * 1024u * 1024u);
    assert(decodedImageBytes(std::numeric_limits<int>::max(),
                             std::numeric_limits<int>::max(), 4) == 0);
    return 0;
}

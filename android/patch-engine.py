#!/usr/bin/env python3
"""Apply the Android/GL4ES portability edits to the one pinned engine revision."""

from __future__ import annotations

import argparse
import re
import subprocess
from pathlib import Path


EXPECTED_REVISION = "9a702d031fb09f946865fdcf077e9c2c4886647e"


def replace_exact(path: Path, text: str, old: str, new: str, expected: int = 1) -> str:
    # Check the full replacement first: some replacements intentionally retain
    # the original block inside the new block (for example the desktop #else
    # branch). Checking old first would apply the edit again on every run.
    if text.count(new) >= expected:
        return text
    if old not in text:
        raise RuntimeError(f"Expected source block not found in {path}")
    count = text.count(old)
    if count != expected:
        raise RuntimeError(
            f"Expected {expected} matching block(s) in {path}, found {count}; refusing partial patch"
        )
    return text.replace(old, new)


def replace_texture_function(path: Path, text: str, new: str) -> str:
    """Upgrade either the untouched loader or the earlier Android texture patch."""
    signature = "const char* grssgLoaderOptions::mapTexture(const char* pszSrcFileName) const"
    if text.count(new) >= 1:
        return text
    if text.count(signature) != 1:
        raise RuntimeError(f"Expected one mapTexture function in {path}")
    start = text.index(signature)
    end = text.find("\n}", start)
    if end < 0:
        raise RuntimeError(f"Could not find the end of mapTexture in {path}")
    current = text[start:end + 2]
    baseline_marker = "return iterTex != _mapTextures.end() ? iterTex->second.c_str() : pszSrcFileName;"
    earlier_android_marker = "_autoMappedTexture = target;"
    if baseline_marker not in current and earlier_android_marker not in current:
        raise RuntimeError(
            f"Unexpected mapTexture implementation in {path}; refusing an unverified replacement"
        )
    return text[:start] + new + text[end + 2:]


def load_texture_manifest(path: Path) -> dict[str, list[str]]:
    """Load and validate the 200-material CC0 manifest."""
    groups: dict[str, list[str]] = {
        "asphalt": [],
        "metal": [],
        "tiles": [],
        "terrain": [],
        "stone": [],
        "concrete": [],
        "plastic": [],
        "fabric": [],
        "wood": [],
    }
    seen: set[str] = set()
    for line_number, raw_line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
        line = raw_line.strip()
        if not line or line.startswith("#"):
            continue
        fields = [field.strip() for field in line.split("|")]
        if len(fields) != 4:
            raise RuntimeError(f"{path}:{line_number}: expected four pipe-separated fields")
        category, vendor, material, map_path = fields
        if category not in groups:
            raise RuntimeError(f"{path}:{line_number}: unknown material category {category!r}")
        parts = [vendor, material, *Path(map_path).parts]
        if any(part in ("", ".", "..") for part in parts) or Path(map_path).is_absolute():
            raise RuntimeError(f"{path}:{line_number}: unsafe material path")
        relative_path = f"sd-enhanced/{vendor}/{material}/{map_path}"
        if relative_path in seen:
            raise RuntimeError(f"{path}:{line_number}: duplicate material path {relative_path}")
        seen.add(relative_path)
        groups[category].append(relative_path)

    expected = {
        "asphalt": 23,
        "metal": 18,
        "tiles": 30,
        "terrain": 29,
        "stone": 20,
        "concrete": 20,
        "plastic": 20,
        "fabric": 20,
        "wood": 20,
    }
    actual = {category: len(paths) for category, paths in groups.items()}
    if actual != expected:
        raise RuntimeError(f"Texture manifest count mismatch: {actual}; expected {expected}")
    if sum(actual.values()) != 200:
        raise RuntimeError(f"Texture manifest must contain exactly 200 materials, found {sum(actual.values())}")
    return groups


def render_map_texture_function(groups: dict[str, list[str]]) -> str:
    """Render a deterministic filename-to-material selector for the SSG loader."""
    arrays = (
        ("asphalt", "asphaltTextures"),
        ("metal", "metalTextures"),
        ("tiles", "tileTextures"),
        ("terrain", "terrainTextures"),
        ("stone", "stoneTextures"),
        ("concrete", "concreteTextures"),
        ("plastic", "plasticTextures"),
        ("fabric", "fabricTextures"),
        ("wood", "woodTextures"),
    )
    lines = [
        "const char* grssgLoaderOptions::mapTexture(const char* pszSrcFileName) const",
        "{",
        "    if (!pszSrcFileName)",
        "        return pszSrcFileName;",
        "",
        "    const std::map<std::string, std::string>::const_iterator iterTex =",
        "        _mapTextures.find(pszSrcFileName);",
        "    if (iterTex != _mapTextures.end())",
        "        return iterTex->second.c_str();",
        "    if (!_bEnhancedTrackMaterials)",
        "        return pszSrcFileName;",
        "",
        "    std::string source(pszSrcFileName);",
        "    for (std::string::size_type i = 0; i < source.size(); ++i)",
        "        source[i] = static_cast<char>(std::tolower(static_cast<unsigned char>(source[i])));",
        "",
        "    // Preserve artwork and vehicle-specific maps; only replace environment surfaces.",
        "    if (source.find(\"mark\") != std::string::npos",
        "        || source.find(\"line\") != std::string::npos",
        "        || source.find(\"arrow\") != std::string::npos",
        "        || source.find(\"logo\") != std::string::npos",
        "        || source.find(\"sign\") != std::string::npos",
        "        || source.find(\"number\") != std::string::npos",
        "        || source.find(\"decal\") != std::string::npos",
        "        || source.find(\"pit\") != std::string::npos",
        "        || source.find(\"skid\") != std::string::npos",
        "        || source.find(\"shadow\") != std::string::npos",
        "        || source.find(\"banner\") != std::string::npos",
        "        || source.find(\"billboard\") != std::string::npos",
        "        || source.find(\"flag\") != std::string::npos",
        "        || source.find(\"light\") != std::string::npos",
        "        || source.find(\"tree\") != std::string::npos",
        "        || source.find(\"foliage\") != std::string::npos",
        "        || source.find(\"driver\") != std::string::npos",
        "        || source.find(\"vehicle\") != std::string::npos",
        "        || source.find(\"wheel\") != std::string::npos",
        "        || source.find(\"tire\") != std::string::npos",
        "        || source.find(\"tyre\") != std::string::npos",
        "        || source.find(\"glass\") != std::string::npos",
        "        || source.find(\"window\") != std::string::npos",
        "        || source.find(\"body\") != std::string::npos",
        "        || source.find(\"car\") != std::string::npos",
        "        || source.find(\"rim\") != std::string::npos",
        "        || source.find(\"rubber\") != std::string::npos",
        "        || source.find(\"paint\") != std::string::npos",
        "        || source.find(\"brake\") != std::string::npos",
        "        || source.find(\"chassis\") != std::string::npos",
        "        || source.find(\"interior\") != std::string::npos",
        "        || source.find(\"sponsor\") != std::string::npos",
        "        || source.find(\"plate\") != std::string::npos)",
        "        return pszSrcFileName;",
        "",
    ]
    for category, array_name in arrays:
        lines.append(f"    static const char* {array_name}[] = {{")
        for entry in groups[category]:
            lines.append(f'        "{entry}",')
        lines.extend(["    };", ""])
    lines.extend([
        "    const char** selectedTextures = 0;",
        "    unsigned int selectedTextureCount = 0;",
        "    if (source.find(\"asphalt\") != std::string::npos",
        "        || source.find(\"tarmac\") != std::string::npos",
        "        || source.find(\"road\") != std::string::npos)",
        "    {",
        "        selectedTextures = asphaltTextures;",
        "        selectedTextureCount = sizeof(asphaltTextures) / sizeof(asphaltTextures[0]);",
        "    }",
        "    else if (source.find(\"metal\") != std::string::npos",
        "        || source.find(\"steel\") != std::string::npos",
        "        || source.find(\"barrier\") != std::string::npos",
        "        || source.find(\"guardrail\") != std::string::npos",
        "        || source.find(\"fence\") != std::string::npos",
        "        || source.find(\"railing\") != std::string::npos)",
        "    {",
        "        selectedTextures = metalTextures;",
        "        selectedTextureCount = sizeof(metalTextures) / sizeof(metalTextures[0]);",
        "    }",
        "    else if (source.find(\"stone\") != std::string::npos",
        "        || source.find(\"cobble\") != std::string::npos",
        "        || source.find(\"slate\") != std::string::npos",
        "        || source.find(\"masonry\") != std::string::npos)",
        "    {",
        "        selectedTextures = stoneTextures;",
        "        selectedTextureCount = sizeof(stoneTextures) / sizeof(stoneTextures[0]);",
        "    }",
        "    else if (source.find(\"concrete\") != std::string::npos)",
        "    {",
        "        selectedTextures = concreteTextures;",
        "        selectedTextureCount = sizeof(concreteTextures) / sizeof(concreteTextures[0]);",
        "    }",
        "    else if (source.find(\"tile\") != std::string::npos",
        "        || source.find(\"pavement\") != std::string::npos",
        "        || source.find(\"sidewalk\") != std::string::npos",
        "        || source.find(\"curb\") != std::string::npos",
        "        || source.find(\"kerb\") != std::string::npos)",
        "    {",
        "        selectedTextures = tileTextures;",
        "        selectedTextureCount = sizeof(tileTextures) / sizeof(tileTextures[0]);",
        "    }",
        "    else if (source.find(\"plastic\") != std::string::npos",
        "        || source.find(\"vinyl\") != std::string::npos)",
        "    {",
        "        selectedTextures = plasticTextures;",
        "        selectedTextureCount = sizeof(plasticTextures) / sizeof(plasticTextures[0]);",
        "    }",
        "    else if (source.find(\"fabric\") != std::string::npos",
        "        || source.find(\"cloth\") != std::string::npos",
        "        || source.find(\"upholstery\") != std::string::npos)",
        "    {",
        "        selectedTextures = fabricTextures;",
        "        selectedTextureCount = sizeof(fabricTextures) / sizeof(fabricTextures[0]);",
        "    }",
        "    else if (source.find(\"wood\") != std::string::npos",
        "        || source.find(\"timber\") != std::string::npos)",
        "    {",
        "        selectedTextures = woodTextures;",
        "        selectedTextureCount = sizeof(woodTextures) / sizeof(woodTextures[0]);",
        "    }",
        "    else if (source.find(\"mud\") != std::string::npos",
        "        || source.find(\"gravel\") != std::string::npos",
        "        || source.find(\"rock\") != std::string::npos",
        "        || source.find(\"terrain\") != std::string::npos",
        "        || source.find(\"dirt\") != std::string::npos",
        "        || source.find(\"sand\") != std::string::npos",
        "        || source.find(\"soil\") != std::string::npos",
        "        || source.find(\"pebble\") != std::string::npos",
        "        || source.find(\"ground\") != std::string::npos",
        "        || source.find(\"grass\") != std::string::npos",
        "        || source.find(\"lawn\") != std::string::npos",
        "        || source.find(\"verge\") != std::string::npos",
        "        || source.find(\"field\") != std::string::npos",
        "        || source.find(\"earth\") != std::string::npos)",
        "    {",
        "        selectedTextures = terrainTextures;",
        "        selectedTextureCount = sizeof(terrainTextures) / sizeof(terrainTextures[0]);",
        "    }",
        "",
        "    if (!selectedTextures || selectedTextureCount == 0)",
        "        return pszSrcFileName;",
        "",
        "    // FNV-1a provides repeatable variation without changing source data or physics.",
        "    unsigned int textureHash = 2166136261U;",
        "    for (std::string::size_type i = 0; i < source.size(); ++i)",
        "    {",
        "        textureHash ^= static_cast<unsigned char>(source[i]);",
        "        textureHash *= 16777619U;",
        "    }",
        "    return selectedTextures[textureHash % selectedTextureCount];",
        "}",
    ])
    return "\n".join(lines)


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("engine_dir", type=Path)
    args = parser.parse_args()
    engine = args.engine_dir.resolve()

    required_engine_files = (
        "CMakeLists.txt",
        "cmake/checks.cmake",
        "cmake/options.cmake",
        "src/libs/tgfclient/CMakeLists.txt",
        "src/libs/tgfclient/guiscreen.cpp",
        "src/modules/graphic/ssggraph/grloadac.h",
        "src/modules/graphic/ssggraph/grloadac.cpp",
        "src/modules/graphic/ssggraph/grmain.cpp",
        "src/main/CMakeLists.txt",
        "src/main/main.cpp",
        "src/libs/tgf/module.cpp",
    )
    missing = [name for name in required_engine_files if not (engine / name).is_file()]
    if missing:
        raise SystemExit(f"Engine source is incomplete: {missing}")

    engine_git = engine / ".git"
    if engine_git.exists():
        revision = subprocess.check_output(
            ["git", "-C", str(engine), "rev-parse", "HEAD"], text=True
        ).strip()
    else:
        # main vendors the upstream archive as ordinary files, so there is no
        # nested .git directory. Validate the exact source pin via provenance.
        project_root = Path(__file__).resolve().parents[1]
        provenance = project_root / "docs" / "ENGINE_SOURCE.md"
        if not provenance.is_file():
            raise SystemExit(f"Cannot verify vendored engine source: missing {provenance}")
        match = re.search(
            r"(?m)^- Pinned commit: `([0-9a-f]{40})`$",
            provenance.read_text(encoding="utf-8"),
        )
        if not match:
            raise SystemExit(f"Cannot read the pinned engine commit from {provenance}")
        revision = match.group(1)

    if revision != EXPECTED_REVISION:
        raise SystemExit(
            f"Wrong engine source revision: {revision}\nExpected: {EXPECTED_REVISION}. "
            "No files were changed."
        )

    material_groups = load_texture_manifest(
        Path(__file__).resolve().with_name("texture-materials.txt")
    )

    staged: dict[Path, str] = {}

    # SDL's static Android archive contains both GLES 1.x and GLES 2.x
    # renderer objects. Its legacy renderer references GLES 1.1/OES symbols;
    # Speed Dreams' SDL-linked targets also need GL4ES for desktop GL entry
    # points. Link the compatibility library after SDL2 for every such target.
    path = engine / "cmake/thirdpartydeps.cmake"
    text = path.read_text(encoding="utf-8")
    text = replace_exact(
        path,
        text,
        "    TARGET_LINK_LIBRARIES(${TARGET} ${SDL2_LIBRARY})",
        "    TARGET_LINK_LIBRARIES(${TARGET} ${SDL2_LIBRARY})\n"
        "    IF(ANDROID)\n"
        "      TARGET_LINK_LIBRARIES(${TARGET} GL)\n"
        "    ENDIF(ANDROID)",
    )
    # The legacy FindSDL2_mixer module links a raw static archive path and
    # drops vcpkg's static Vorbis dependency. Use the exported config targets.
    mixer_old = """MACRO(ADD_SDL2_MIXER_LIBRARY TARGET)

  FIND_PACKAGE(SDL2_mixer)

  IF(SDL2_MIXER_FOUND)
    TARGET_LINK_LIBRARIES(@TARGET@ @MIXER_LIBRARY@)
  ELSE(SDL2_MIXER_FOUND)
    MESSAGE(FATAL_ERROR "Cannot find SDL2_mixer library")
  ENDIF(SDL2_MIXER_FOUND)

ENDMACRO(ADD_SDL2_MIXER_LIBRARY TARGET)"""
    mixer_new = """MACRO(ADD_SDL2_MIXER_LIBRARY TARGET)
  IF(ANDROID)
    FIND_PACKAGE(SDL2_mixer CONFIG REQUIRED)
    FIND_PACKAGE(Vorbis CONFIG REQUIRED)
    IF(TARGET SDL2_mixer::SDL2_mixer)
      TARGET_LINK_LIBRARIES(@TARGET@ SDL2_mixer::SDL2_mixer)
    ELSEIF(TARGET SDL2_mixer::SDL2_mixer-static)
      TARGET_LINK_LIBRARIES(@TARGET@ SDL2_mixer::SDL2_mixer-static)
    ELSE()
      MESSAGE(FATAL_ERROR "vcpkg SDL2_mixer CMake target was not exported")
    ENDIF()
    TARGET_LINK_LIBRARIES(@TARGET@ Vorbis::vorbisfile)
  ELSE()
    FIND_PACKAGE(SDL2_mixer)
    IF(SDL2_MIXER_FOUND)
      TARGET_LINK_LIBRARIES(@TARGET@ @MIXER_LIBRARY@)
    ELSE(SDL2_MIXER_FOUND)
      MESSAGE(FATAL_ERROR "Cannot find SDL2_mixer library")
    ENDIF(SDL2_MIXER_FOUND)
  ENDIF()
ENDMACRO(ADD_SDL2_MIXER_LIBRARY TARGET)"""
    mixer_old = mixer_old.replace("@TARGET@", "$" + "{TARGET}").replace("@MIXER_LIBRARY@", "$" + "{SDL2_MIXER_LIBRARY}")
    mixer_new = mixer_new.replace("@TARGET@", "$" + "{TARGET}").replace("@MIXER_LIBRARY@", "$" + "{SDL2_MIXER_LIBRARY}")
    text = replace_exact(path, text, mixer_old, mixer_new)
    staged[path] = text

    # Skip X11 discovery on Android, but retain the Unix libdl check.
    path = engine / "cmake/checks.cmake"
    text = path.read_text(encoding="utf-8")
    text = replace_exact(
        path,
        text,
        "\t\t# X11.\n\t\tCHECK_X11_LIBRARIES()\n",
        "\t\t# Android uses SDL's native surface; it has no X11 dependency.\n"
        "\t\tIF(NOT ANDROID)\n"
        "\t\t\tCHECK_X11_LIBRARIES()\n"
        "\t\tENDIF()\n",
    )
    staged[path] = text

    # Do not enable XRandR or desktop GL extension prototypes for Android.
    path = engine / "cmake/options.cmake"
    text = path.read_text(encoding="utf-8")
    text = replace_exact(
        path,
        text,
        '    IF(UNIX)\n      SET(OPTION_XRANDR true CACHE BOOL "XrandR")\n'
        '      SET(OPTION_GLEXTPROTOTYPES true CACHE BOOL "Enable prototypes in glext.h")\n',
        '    IF(UNIX AND NOT ANDROID)\n      SET(OPTION_XRANDR true CACHE BOOL "XrandR")\n'
        '      SET(OPTION_GLEXTPROTOTYPES true CACHE BOOL "Enable prototypes in glext.h")\n',
    )
    text = replace_exact(
        path,
        text,
        "    ENDIF(UNIX)\n",
        "    ENDIF(UNIX AND NOT ANDROID)\n",
        expected=1,
    )
    staged[path] = text

    # Use the GL4ES finder and avoid X11 linkage in tgfclient.
    path = engine / "src/libs/tgfclient/CMakeLists.txt"
    text = path.read_text(encoding="utf-8")
    text = replace_exact(
        path,
        text,
        "IF(UNIX AND NOT HAIKU)\n    ADD_X11_LIBRARY(tgfclient)\n"
        "    IF(OPTION_XRANDR)\n        ADD_XRANDR_LIBRARY(tgfclient)\n"
        "    ENDIF(OPTION_XRANDR)\nENDIF(UNIX AND NOT HAIKU)",
        "IF(UNIX AND NOT HAIKU AND NOT ANDROID)\n    ADD_X11_LIBRARY(tgfclient)\n"
        "    IF(OPTION_XRANDR)\n        ADD_XRANDR_LIBRARY(tgfclient)\n"
        "    ENDIF(OPTION_XRANDR)\nENDIF(UNIX AND NOT HAIKU AND NOT ANDROID)",
    )
    text = replace_exact(
        path,
        text,
        "IF(OPENGL_FOUND)\n    TARGET_LINK_LIBRARIES(tgfclient ${OPENGL_LIBRARY})\nENDIF(OPENGL_FOUND)",
        "IF(OPENGL_FOUND)\n    TARGET_LINK_LIBRARIES(tgfclient ${OPENGL_LIBRARY})\nENDIF(OPENGL_FOUND)\n\n"
        "IF(ANDROID)\n    target_link_libraries(tgfclient speed_dreams_glu_compat)\nENDIF()",
    )
    staged[path] = text

    # SDLActivity loads a shared library and calls SDL_main; desktop builds
    # keep SDL_MAIN_HANDLED and the ordinary executable entry point.
    path = engine / "src/main/main.cpp"
    text = path.read_text(encoding="utf-8")
    text = replace_exact(
        path,
        text,
        "#define SDL_MAIN_HANDLED",
        "#if !defined(__ANDROID__)\n"
        "#define SDL_MAIN_HANDLED\n"
        "#else\n"
        "#include <SDL_main.h>\n"
        "#endif",
    )
    staged[path] = text

    # Add GL4ES setup and request a GLES 2.0 context from SDL.
    path = engine / "src/libs/tgfclient/guiscreen.cpp"
    text = path.read_text(encoding="utf-8")
    text = replace_exact(
        path,
        text,
        '#include "glfeatures.h"\n',
        '#include "glfeatures.h"\n\n'
        '#if defined(__ANDROID__)\n'
        '#include <gl4esinit.h>\n'
        'SDL_Window* GfScrGetMainWindow();\n'
        'static bool GfScrGL4ESInitialized = false;\n'
        'static void* GfScrGL4ESGetProcAddress(const char* name)\n'
        '{\n    return SDL_GL_GetProcAddress(name);\n}\n'
        'static void GfScrGL4ESGetMainFBSize(int* width, int* height)\n'
        '{\n'
        '    int w = 0, h = 0;\n'
        '    SDL_Window* window = GfScrGetMainWindow();\n'
        '    if (window) SDL_GL_GetDrawableSize(window, &w, &h);\n'
        '    if (width) *width = w;\n'
        '    if (height) *height = h;\n'
        '}\n'
        'static void GfScrInitGL4ES()\n'
        '{\n'
        '    if (GfScrGL4ESInitialized) return;\n'
        '    set_getprocaddress(GfScrGL4ESGetProcAddress);\n'
        '    set_getmainfbsize(GfScrGL4ESGetMainFBSize);\n'
        '    initialize_gl4es();\n'
        '    GfScrGL4ESInitialized = true;\n'
        '}\n'
        '#endif\n',
    )

    desktop_context = (
        "#else\n"
        "    // Version d'OpenGL\n"
        "    SDL_GL_SetAttribute(SDL_GL_CONTEXT_MAJOR_VERSION, 2);\n"
        "    SDL_GL_SetAttribute(SDL_GL_CONTEXT_MINOR_VERSION, 1);\n"
        "    SDL_GL_SetAttribute(SDL_GL_CONTEXT_PROFILE_MASK, SDL_GL_CONTEXT_PROFILE_COMPATIBILITY);\n"
    )
    android_context = (
        "#elif defined(__ANDROID__)\n"
        "    // GL4ES exposes the legacy GL API over an SDL-created GLES 2.0 context.\n"
        "    SDL_GL_SetAttribute(SDL_GL_CONTEXT_MAJOR_VERSION, 2);\n"
        "    SDL_GL_SetAttribute(SDL_GL_CONTEXT_MINOR_VERSION, 0);\n"
        "    SDL_GL_SetAttribute(SDL_GL_CONTEXT_PROFILE_MASK, SDL_GL_CONTEXT_PROFILE_ES);\n"
        "#else\n"
        "    // Version d'OpenGL\n"
        "    SDL_GL_SetAttribute(SDL_GL_CONTEXT_MAJOR_VERSION, 2);\n"
        "    SDL_GL_SetAttribute(SDL_GL_CONTEXT_MINOR_VERSION, 1);\n"
        "    SDL_GL_SetAttribute(SDL_GL_CONTEXT_PROFILE_MASK, SDL_GL_CONTEXT_PROFILE_COMPATIBILITY);\n"
    )
    text = replace_exact(path, text, desktop_context, android_context, expected=2)

    text = replace_exact(
        path,
        text,
        "    if (!(GLContext = SDL_GL_CreateContext(GfuiWindow)))\n"
        "    {\n"
        '        GfLogError("SDL_GL_CreateContext failed: %s\\n", SDL_GetError());\n'
        "        return nullptr;\n"
        "    }\n",
        "    if (!(GLContext = SDL_GL_CreateContext(GfuiWindow)))\n"
        "    {\n"
        '        GfLogError("SDL_GL_CreateContext failed: %s\\n", SDL_GetError());\n'
        "        return nullptr;\n"
        "    }\n"
        "#if defined(__ANDROID__)\n"
        "    GfScrInitGL4ES();\n"
        "#endif\n",
    )
    text = replace_exact(
        path,
        text,
        "bool gfScrAAOpenGLSetup()\n{\n    bool bSupported = false;",
        "bool gfScrAAOpenGLSetup()\n{\n"
        "#if defined(__ANDROID__)\n"
        "    // The Android EGL config chooses sample buffers; skip the desktop probe window.\n"
        "    return false;\n"
        "#else\n"
        "    bool bSupported = false;",
    )
    text = replace_exact(
        path,
        text,
        "    return bSupported;\n}\n\nvoid gfScrBaseOpenGLSetup()",
        "    return bSupported;\n#endif\n}\n\nvoid gfScrBaseOpenGLSetup()",
    )
    text = replace_exact(
        path,
        text,
        "    else\n    {\n        SDL_GL_MakeCurrent(GfuiWindow,GLContext);\n    }\n    return true;\n}",
        "    else\n    {\n        SDL_GL_MakeCurrent(GfuiWindow,GLContext);\n#if defined(__ANDROID__)\n"
        "        GfScrInitGL4ES();\n#endif\n"
        "    }\n    return true;\n}",
    )
    staged[path] = text

    # Android's Bionic libc does not expose the glibc pthread affinity
    # extension. Let Android's scheduler place game threads on the appropriate
    # cores instead of pinning them to a fixed CPU.
    path = engine / "src/libs/tgf/linuxspec.cpp"
    text = path.read_text(encoding="utf-8")
    text = replace_exact(
        path,
        text,
        "#elif defined(linux) || defined(__linux__) || defined(__FreeBSD__)",
        "#elif defined(ANDROID) || defined(__ANDROID__)\n"
        "\tGfLogInfo(\"Android manages thread placement; leaving affinity to the OS scheduler.\\n\");\n"
        "\treturn true;\n"
        "#elif defined(linux) || defined(__linux__) || defined(__FreeBSD__)",
    )
    # Bionic exposes sched_setaffinity rather than glibc's
    # pthread_setaffinity_np. Use the calling-thread form on Android.
    text = replace_exact(
        path,
        text,
        "#include <pthread.h>",
        "#if defined(ANDROID) || defined(__ANDROID__)\n"
        "#include <sched.h>\n"
        "#endif\n"
        "#include <pthread.h>",
    )
    text = replace_exact(
        path,
        text,
        "if (pthread_setaffinity_np(hCurrThread, sizeof(nThreadAffinityMask), &nThreadAffinityMask))",
        "#if defined(ANDROID) || defined(__ANDROID__)\n"
        "if (sched_setaffinity(0, sizeof(nThreadAffinityMask), &nThreadAffinityMask))\n"
        "#else\n"
        "if (pthread_setaffinity_np(hCurrThread, sizeof(nThreadAffinityMask), &nThreadAffinityMask))\n"
        "#endif",
    )
    # Guard the entire pthread-specific affinity implementation. Android's
    # Bionic headers do not declare pthread_setaffinity_np; leave CPU placement
    # to the OS scheduler rather than compiling the desktop extension.
    text = replace_exact(
        path,
        text,
        "\t// Get the handle for the current thread.",
        "#if !defined(ANDROID) && !defined(__ANDROID__)\n"
        "\t// Get the handle for the current thread.",
    )
    text = replace_exact(
        path,
        text,
        "\treturn true;\n\n\t// Anything else ... not supported.",
        "\treturn true;\n"
        "#else\n"
        "\tGfLogInfo(\"Android manages thread placement; leaving affinity to the OS scheduler.\\n\");\n"
        "\treturn true;\n"
        "#endif\n\n"
        "\t// Anything else ... not supported.",
    )
    staged[path] = text

    # Legacy robot modules still arrive with desktop paths such as
    # <libdir>/drivers/dandroid/dandroid.so. Android stores JNI libraries flat
    # in nativeLibraryDir, so resolve the basename when the nested path is absent.
    loadAnchor = """linuxModLoad(unsigned int /* gfid */, const char *sopath, tModList **modlist)
{
\ttSOHandle handle;
\ttModList* curMod;
"""
    loadReplacement = loadAnchor + """#if defined(__ANDROID__)
\tchar flatModulePath[SOPathLenMax];
\tconst char* flatModuleName = strrchr(sopath, '/');
\tflatModuleName = flatModuleName ? flatModuleName + 1 : sopath;
\tsnprintf(flatModulePath, sizeof(flatModulePath), "%s%s", GfLibDir(), flatModuleName);
\tif (!GfFileExists(sopath) && GfFileExists(flatModulePath))
\t\tsopath = flatModulePath;
#endif
"""
    text = replace_exact(path, text, loadAnchor, loadReplacement)

    infoAnchor = """linuxModInfo(unsigned int /* gfid */, const char *sopath, tModList **modlist)
{
\ttSOHandle handle;
\ttModList *curMod;
\tint       infoSts = 0;
"""
    infoReplacement = infoAnchor + """#if defined(__ANDROID__)
\tchar flatModulePath[SOPathLenMax];
\tconst char* flatModuleName = strrchr(sopath, '/');
\tflatModuleName = flatModuleName ? flatModuleName + 1 : sopath;
\tsnprintf(flatModulePath, sizeof(flatModulePath), "%s%s", GfLibDir(), flatModuleName);
\tif (!GfFileExists(sopath) && GfFileExists(flatModulePath))
\t\tsopath = flatModulePath;
#endif
"""
    text = replace_exact(path, text, infoAnchor, infoReplacement)
    staged[path] = text

    # Android extracts no plug-ins to writable app storage. The app's
    # arm64-v8a JNI directory already contains every engine .so. Preserve the
    # standard module path first, then fall back to the flat nativeLibraryDir.
    path = engine / "src/libs/tgf/module.cpp"
    text = path.read_text(encoding="utf-8")
    text = replace_exact(
        path,
        text,
        """	ossModLibPathName << GfLibDir() << "modules/" << strModCatName << "/"
					  <<  strModName << DLLEXT;

	return GfFileExists(ossModLibPathName.str().c_str());""",
        """	ossModLibPathName << GfLibDir() << "modules/" << strModCatName << "/"
					  <<  strModName << DLLEXT;

#ifdef __ANDROID__
	if (!GfFileExists(ossModLibPathName.str().c_str()))
	{
		std::ostringstream ossFlatLibPath;
		ossFlatLibPath << GfLibDir() << strModName << DLLEXT;
		return GfFileExists(ossFlatLibPath.str().c_str());
	}
#endif
	return GfFileExists(ossModLibPathName.str().c_str());""",
    )
    text = replace_exact(
        path,
        text,
        """	ossModLibPathName << GfLibDir() << strModPathName << "/" <<  strModName << DLLEXT;

	return load(ossModLibPathName.str());""",
        """	ossModLibPathName << GfLibDir() << strModPathName << "/" <<  strModName << DLLEXT;

#ifdef __ANDROID__
	if (!GfFileExists(ossModLibPathName.str().c_str()))
	{
		std::ostringstream ossFlatLibPath;
		ossFlatLibPath << GfLibDir() << strModName << DLLEXT;
		if (GfFileExists(ossFlatLibPath.str().c_str()))
			return load(ossFlatLibPath.str());
	}
#endif
	return load(ossModLibPathName.str());""",
    )
    staged[path] = text

    # Integrate selected CC0 2K material colour maps into the live SSG track loader.
    path = engine / "src/modules/graphic/ssggraph/grloadac.h"
    text = path.read_text(encoding="utf-8")
    old = "\tvoid addTextureMapping(const char* pszSrcFileName, const char* pszTgtFileName);\n"
    new = old + "\tvoid enableEnhancedTrackMaterials(bool enabled = true);\n"
    text = replace_exact(path, text, old, new)
    old = "\tbool _bTextureMapping;\n"
    new = (
        old
        + "\tbool _bEnhancedTrackMaterials;\n"
        + "\tmutable std::string _autoMappedTexture;\n"
    )
    text = replace_exact(path, text, old, new)
    staged[path] = text

    path = engine / "src/modules/graphic/ssggraph/grloadac.cpp"
    text = path.read_text(encoding="utf-8")
    text = replace_exact(
        path,
        text,
        "#include <cctype>\n",
        "#include <cctype>\n#include <cstdio>\n#include <cstring>\n#include <tgf.h>\n",
    )
    text = replace_exact(
        path,
        text,
        """void grssgLoaderOptions::makeTexturePath(char* path, const char *fname) const
{
    ulFindFile(path, texture_dir, fname, 0) ;
}""",
        """void grssgLoaderOptions::makeTexturePath(char* path, const char *fname) const
{
#if defined(__ANDROID__)
    // Project CC0 material maps live in the Android data root, outside the
    // legacy PLIB texture search list used by installed desktop builds.
    if (fname && std::strncmp(fname, "sd-enhanced/", 12) == 0 && GfDataDir()) {
        std::snprintf(path, 1024, "%stextures/%s", GfDataDir(), fname);
        if (GfFileExists(path))
            return;
    }
#endif
    ulFindFile(path, texture_dir, fname, 0) ;
}""",
    )
    text = replace_exact(
        path,
        text,
        ": ssgLoaderOptions(), _bTextureMipMap(bTextureMipMap), _bTextureMapping(false)",
        ": ssgLoaderOptions(), _bTextureMipMap(bTextureMipMap), _bTextureMapping(false),\n"
        "  _bEnhancedTrackMaterials(false), _autoMappedTexture()",
    )
    old = """void grssgLoaderOptions::addTextureMapping(const char* pszSrcFileName, const char* pszTgtFileName)
{
    _mapTextures[pszSrcFileName] = pszTgtFileName;
    _bTextureMapping = true;
}

bool grssgLoaderOptions::textureMapping() const"""
    new = """void grssgLoaderOptions::addTextureMapping(const char* pszSrcFileName, const char* pszTgtFileName)
{
    _mapTextures[pszSrcFileName] = pszTgtFileName;
    _bTextureMapping = true;
}

void grssgLoaderOptions::enableEnhancedTrackMaterials(bool enabled)
{
    _bEnhancedTrackMaterials = enabled;
    _bTextureMapping = enabled || !_mapTextures.empty();
}

bool grssgLoaderOptions::textureMapping() const"""
    text = replace_exact(path, text, old, new)
    old = """const char* grssgLoaderOptions::mapTexture(const char* pszSrcFileName) const
{
    const std::map<std::string, std::string>::const_iterator iterTex =
        _mapTextures.find(pszSrcFileName);
    return iterTex != _mapTextures.end() ? iterTex->second.c_str() : pszSrcFileName;
}"""
    new = render_map_texture_function(material_groups)
    text = replace_texture_function(path, text, new)
    staged[path] = text

    path = engine / "src/modules/graphic/ssggraph/grmain.cpp"
    text = path.read_text(encoding="utf-8")
    text = replace_exact(
        path,
        text,
        "    grssgSetCurrentOptions(&options);",
        "#if defined(__ANDROID__) && defined(SD_ENHANCED_TRACK_MATERIALS)\n"
        "    // Enable only when the optional 200-map payload is staged with the app.\n"
        "    options.enableEnhancedTrackMaterials();\n"
        "#endif\n\n"
        "    grssgSetCurrentOptions(&options);",
    )
    staged[path] = text

    # Build the SDL Android entry point as libmain.so. SDLActivity loads this
    # library and invokes SDL_main; JNI_OnLoad is retained from static SDL2.
    path = engine / "src/main/CMakeLists.txt"
    text = path.read_text(encoding="utf-8")
    text = replace_exact(
        path,
        text,
        "configure_file(${CMAKE_SOURCE_DIR}/cmake/${PROJECT_NAME}.rc.in.cmake\n\t\t${CMAKE_CURRENT_BINARY_DIR}/${PROJECT_NAME}.rc)",
        "configure_file(${CMAKE_CURRENT_LIST_DIR}/../../cmake/${PROJECT_NAME}.rc.in.cmake\n\t\t${CMAKE_CURRENT_BINARY_DIR}/${PROJECT_NAME}.rc)",
    )
    text = replace_exact(
        path,
        text,
        "SD_ADD_EXECUTABLE(${_TARGET_NAME} ${_SOURCES})",
        "IF(ANDROID)\n"
        "    ADD_LIBRARY(${_TARGET_NAME} SHARED ${_SOURCES})\n"
        "    SET_TARGET_PROPERTIES(${_TARGET_NAME} PROPERTIES\n"
        "        OUTPUT_NAME main\n"
        "        LIBRARY_OUTPUT_DIRECTORY \"${CMAKE_BINARY_DIR}/lib\")\n"
        "    TARGET_COMPILE_DEFINITIONS(${_TARGET_NAME} PRIVATE main=SDL_main)\n"
        "    TARGET_LINK_OPTIONS(${_TARGET_NAME} PRIVATE \"-Wl,-u,JNI_OnLoad\")\n"
        "ELSE()\n"
        "    SD_ADD_EXECUTABLE(${_TARGET_NAME} ${_SOURCES})\n"
        "ENDIF(ANDROID)",
    )
    text = replace_exact(
        path,
        text,
        "IF(UNIX)\n    SD_INSTALL_FILES(MAN",
        "IF(UNIX AND NOT ANDROID)\n    SD_INSTALL_FILES(MAN",
    )
    text = replace_exact(
        path,
        text,
        "ENDIF(UNIX)\n\nSD_INSTALL_FILES(BIN TARGETS ${_TARGET_NAME})",
        "ENDIF(UNIX AND NOT ANDROID)\n\nSD_INSTALL_FILES(BIN TARGETS ${_TARGET_NAME})",
    )
    staged[path] = text

    # Use SDL's Android internal files directory for Speed Dreams' writable
    # settings and installed module/data trees.
    path = engine / "src/main/main.cpp"
    text = path.read_text(encoding="utf-8")
    text = replace_exact(
        path,
        text,
        "#include <sstream>\n",
        "#include <sstream>\n"
        "#ifdef __ANDROID__\n"
        "#include <SDL_system.h>\n"
        "#include <vector>\n"
        "#endif\n",
    )
    # SDLActivity resolves the exported SDL_main symbol by its C name.
    # The per-target main=SDL_main compile definition renames main below;
    # declare C linkage and default visibility before the definition.
    text = replace_exact(
        path,
        text,
        "int\nmain(int argc, char *argv[])\n{",
        "#if defined(__ANDROID__)\n"
        "extern \"C\" __attribute__((visibility(\"default\"))) int main(int argc, char *argv[])\n"
        "#else\n"
        "int\nmain(int argc, char *argv[])\n"
        "#endif\n{",
    )
    text = replace_exact(
        path,
        text,
        "pApp->initialize(/*bLoggingEnabled=*/true, argc, argv);",
        "#ifdef __ANDROID__\n"
        "    const char* internalStorage = SDL_AndroidGetInternalStoragePath();\n"
        "    if (!internalStorage || !*internalStorage) {\n"
        "        std::cerr << \"Could not resolve Android internal storage\" << std::endl;\n"
        "        return 1;\n"
        "    }\n"
        "    const std::string runtimeRoot = std::string(internalStorage) + \"/speed-dreams\";\n"
        "    std::vector<std::string> androidArgs;\n"
        "    androidArgs.reserve(static_cast<std::size_t>(argc) + 9);\n"
        "    androidArgs.push_back(argv[0] ? argv[0] : \"speed-dreams\");\n"
        "    androidArgs.push_back(\"--localdir\"); androidArgs.push_back(runtimeRoot + \"/user\");\n"
        "    androidArgs.push_back(\"--libdir\"); androidArgs.push_back(runtimeRoot + \"/lib/\");\n"
        "    androidArgs.push_back(\"--bindir\"); androidArgs.push_back(runtimeRoot + \"/bin\");\n"
        "    androidArgs.push_back(\"--datadir\"); androidArgs.push_back(runtimeRoot + \"/share/games/speed-dreams-2\");\n"
        "    for (int i = 1; i < argc; ++i) androidArgs.push_back(argv[i]);\n"
        "    std::vector<char*> androidArgv;\n"
        "    androidArgv.reserve(androidArgs.size() + 1);\n"
        "    for (std::string& arg : androidArgs) androidArgv.push_back(&arg[0]);\n"
        "    androidArgv.push_back(nullptr);\n"
        "    argc = static_cast<int>(androidArgs.size());\n"
        "    argv = androidArgv.data();\n"
        "#endif\n"
        "    pApp->initialize(/*bLoggingEnabled=*/true, argc, argv);",
    )
    staged[path] = text

    # All replacements are validated before any source file is written.
    for path, text in staged.items():
        path.write_text(text, encoding="utf-8", newline="\n")

    print("Applied Android GLES2 + GL4ES compatibility edits.")
    print("Engine revision:", revision)
    print("Texture manifest: 200 deterministic 2K diffuse-material entries validated.")
    print("Changed files:", len(staged))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

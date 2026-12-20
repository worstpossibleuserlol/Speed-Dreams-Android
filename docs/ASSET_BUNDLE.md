# Downloadable photorealism asset bundle

The pinned CC0 material, HDRI and showcase-model sources are bundled by the
GitHub Actions workflow `Build photorealism asset bundle`.

The workflow checks out the exact submodule revisions recorded by `.gitmodules`
and the repository tree. It intentionally excludes the separately licensed
Speed Dreams base-data repository; that content must remain governed by its
upstream license and redistribution terms.

## Download

Open the repository's **Releases** page and choose the release named
`photorealism-assets-<commit>`. Download every `photorealism-assets.tar.zst.part-*`
file and `SHA256SUMS`.

The files are numbered chunks of one compressed archive. To reconstruct and
verify the archive on Linux:

    cat photorealism-assets.tar.zst.part-* > photorealism-assets.tar.zst
    sha256sum -c SHA256SUMS
    zstd -d photorealism-assets.tar.zst -o photorealism-assets.tar
    tar -xf photorealism-assets.tar

The archive retains the `assets/vendor/` directory layout and the original
upstream license/notice files.

## Scope and limits

This bundle contains source assets, not a finished game installation. It does
not claim that the showcase GLB is a drivable vehicle, that every catalog car
has been converted, or that the PBR shader prototypes are integrated into the
renderer. Engine integration and Android device validation remain separate work.

The workflow splits the bundle into 1,800 MiB release assets so individual
uploads remain below GitHub's per-release-asset size limit. The workflow fails
rather than silently publishing a partial bundle if a pinned source cannot be
retrieved or packaged.

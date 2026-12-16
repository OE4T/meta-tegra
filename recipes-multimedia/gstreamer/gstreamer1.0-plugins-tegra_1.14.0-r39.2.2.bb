DESCRIPTION = "Dummy recipe for Tegra gstreamer plugins metapackage"
LICENSE = "MIT"

PLUGINS = "\
    gstreamer1.0-plugins-nvarguscamerasrc \
    gstreamer1.0-plugins-nvcompositor \
    gstreamer1.0-plugins-nvdrmvideosink \
    gstreamer1.0-plugins-nveglgles \
    gstreamer1.0-plugins-nvipcpipeline \
    gstreamer1.0-plugins-nvjpeg \
    gstreamer1.0-plugins-nvtee \
    gstreamer1.0-plugins-nvunixfd \
    gstreamer1.0-plugins-nvv4l2camerasrc \
    gstreamer1.0-plugins-nvvidconv \
    gstreamer1.0-plugins-nvvideo4linux2 \
    ${@bb.utils.contains('DISTRO_FEATURES', 'x11', 'gstreamer1.0-plugins-nvvideosinks', '', d)} \
    gstreamer1.0-plugins-tegra-binaryonly \
"
DEPENDS = "${PLUGINS}"

inherit features_check

REQUIRED_DISTRO_FEATURES = "opengl"

do_fetch[noexec] = True
do_unpack[noexec] = True
do_patch[noexec] = True
do_configure[noexec] = True
do_compile[noexec] = True
do_install[noexec] = True

COMPATIBLE_MACHINE = "(tegra)"
PACKAGE_ARCH = "${TEGRA_PKGARCH}"

PACKAGES = "${PN} ${PN}-dev"
ALLOW_EMPTY:${PN} = True
RDEPENDS:${PN} = "${PLUGINS}"

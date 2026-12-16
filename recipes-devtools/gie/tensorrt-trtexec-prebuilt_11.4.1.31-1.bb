DESCRIPTION = "NVIDIA TensorRT Prebuilt Plugins for deep learning"
LICENSE = "LicenseRef-Proprietary"

inherit l4t_deb_pkgfeed features_check

HOMEPAGE = "http://developer.nvidia.com/tensorrt"

L4T_DEB_GROUP = "tensorrt"

SRC_COMMON_DEBS = "\
    libnvinfer-bin_${PV}+cuda13.4_arm64.deb;downloadfilename=libnvinfer-bin_${PV}+cuda13.4_arm64.deb;name=bin;subdir=tensorrt \
"

BINSHA256SUM = "2cf4082bac5c0245fe9b479b32ab663e1a77914bd5b17f8feeb21367262cc31a"

SRC_URI[bin.sha256sum] = "${BINSHA256SUM}"

COMPATIBLE_MACHINE = "(tegra)"

REQUIRED_DISTRO_FEATURES = "opengl"

LIC_FILES_CHKSUM = "file://usr/share/doc/libnvinfer-bin/copyright;md5=85d3e8c5b94689733a8f3c790762d581"

require tensorrt-version.inc

S = "${UNPACKDIR}/tensorrt"

DEPENDS = "cuda-cudart cudnn tensorrt-core tensorrt-plugins libcublas"

RDEPENDS:${PN} += "tensorrt tensorrt-dispatch tensorrt-lean tensorrt-plugins-prebuilt"

do_configure() {
    :
}

do_compile() {
    :
}

do_install() {
    install -d ${D}${prefix}/src/tensorrt/bin
    install -m 0755 ${S}/usr/bin/trtexec ${D}${prefix}/src/tensorrt/bin/
}

FILES:${PN} = "${prefix}/src/tensorrt/bin"

PROVIDES = "tensorrt-trtexec"
RPROVIDES:${PN} = "tensorrt-trtexec"
RCONFLICTS:${PN} = "tensorrt-trtexec"
RPROVIDES:${PN}-dev = "tensorrt-trtexec-dev"
RCONFLICTS:${PN}-dev = "tensorrt-trtexec-dev"

INHIBIT_PACKAGE_STRIP = True
INHIBIT_PACKAGE_DEBUG_SPLIT = True
INHIBIT_SYSROOT_STRIP = True

PACKAGE_ARCH = "${TEGRA_PKGARCH}"

CVE_PRODUCT = "nvidia:tensorrt"
CVE_VERSION = "${BASEVER}"

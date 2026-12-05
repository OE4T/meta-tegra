DESCRIPTION = "NVIDIA TensorRT Core (GPU Inference Engine) for deep learning"
LICENSE = "Apache-2.0 AND LicenseRef-Proprietary"

require tensorrt.inc

PROVIDES += "tensorrt-core"

LIC_FILES_CHKSUM += "file://usr/lib/aarch64-linux-gnu/cmake/TensorRT-Enterprise/TensorRT-EnterpriseConfig.cmake;endline=9;md5=14d54fb3ea301f1c84e4ef122d008253"

SRC_COMMON_DEBS += "\
    libnvinfer11_${PV}+cuda13.4_arm64.deb;downloadfilename=libnvinfer11_${PV}+cuda13.4_arm64.deb;name=lib;subdir=tensorrt \
    libnvinfer-dev_${PV}+cuda13.4_arm64.deb;downloadfilename=libnvinfer-dev_${PV}+cuda13.4_arm64.deb;name=dev;subdir=tensorrt \
    libnvinfer-cmake-dev_${PV}+cuda13.4_arm64.deb;downloadfilename=libnvinfer-cmake-dev_${PV}+cuda13.4_arm64.deb;name=cmakedev;subdir=tensorrt \
"

SRC_URI[lib.sha256sum] = "9c278096e89d5ef9bd670e3be3933037e49faa5c483c5224007c45feda57c5b2"
SRC_URI[dev.sha256sum] = "08fef71b28c45173cce297e49df2cf1f5a53d8e59d9bab084fef46a3fc3ec608"
SRC_URI[cmakedev.sha256sum] = "00f9d7988c6cdc34e5449616d2953eef190447497db3aa8f553b52693d68eff0"

do_install() {
    install -d ${D}${libdir}
    install -m 0644 ${S}/usr/lib/aarch64-linux-gnu/libnvinfer.so.${BASEVER} ${D}${libdir}
    install -m 0644 ${S}/usr/lib/aarch64-linux-gnu/libnvinfer_builder_resource_*.so.${BASEVER} ${D}${libdir}

    ln -s libnvinfer.so.${BASEVER} ${D}${libdir}/libnvinfer.so.${MAJVER}
    ln -s libnvinfer.so.${BASEVER} ${D}${libdir}/libnvinfer.so

    install -d ${D}${libdir}/cmake/TensorRT-Enterprise
    install -m 0644 ${S}/usr/lib/aarch64-linux-gnu/cmake/TensorRT-Enterprise/*.cmake ${D}${libdir}/cmake/TensorRT-Enterprise
    sed -i -e 's,lib/aarch64-linux-gnu,${baselib},g' \
        -e 's,include/aarch64-linux-gnu,include,g' \
        -e 's,\.so\.${BASEVER},.so.${MAJVER},g' \
        -e '/^list(APPEND _cmake_import_check_/d' \
        -e '0,/_IMPORT_PREFIX}" PATH)/{//d}' \
        ${D}${libdir}/cmake/TensorRT-Enterprise/*.cmake
}

DEPENDS += "tensorrt-headers"

# TensorRT loads the DLA runtime and compiler dynamically.
RDEPENDS:${PN}:append:tegra234 = " libcudla tensorrt-dla-compiler"

# NVIDIA's deb bundles one builder resource per GPU arch (sm75..sm120 +
# PTX, ~2GB). Split each into its own package and pull in only the target SoC's
# arch via RDEPENDS, instead of installing all of them.
PACKAGES_DYNAMIC += "^${PN}-builder-resource-.*"

python split_builder_resources() {
    do_split_packages(d, d.expand('${libdir}'),
                      r'^libnvinfer_builder_resource_(.*)\.so\..*$',
                      d.expand('${PN}-builder-resource-%s'),
                      'TensorRT builder resource for %s',
                      allow_dirs=False, prepend=True)
}
PACKAGESPLITFUNCS =+ "split_builder_resources"

# The resource the builder loads is not simply sm<compute-capability>: the SBSA
# deb ships no sm_87, and on orin, tensorrt apparently loads sm_86.
# Select per SoC.
TENSORRT_BUILDER_RESOURCE_ARCH ?= "${TEGRA_CUDA_ARCHITECTURE}"
TENSORRT_BUILDER_RESOURCE_ARCH:tegra234 = "86"
RDEPENDS:${PN} += "${PN}-builder-resource-sm${TENSORRT_BUILDER_RESOURCE_ARCH}"

PACKAGE_ARCH = "${SOC_FAMILY_PKGARCH}"

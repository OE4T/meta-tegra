SUMMARY = "NVIDIA Vulkan Safety Critical core driver library"
HOMEPAGE = "https://developer.nvidia.com/embedded/jetpack"
LICENSE = "LicenseRef-Proprietary"
LIC_FILES_CHKSUM:tegra234 = "file://usr/share/doc/nvidia-l4t-vulkan-sc-nvgpu/copyright;md5=2efa2b52d37f190602d403961e089024"
LIC_FILES_CHKSUM:tegra264 = "file://usr/share/doc/nvidia-l4t-vulkan-sc-openrm/copyright;md5=bf057ebea50d20e3884056bebc851ce6"

COMPATIBLE_MACHINE = "(tegra234|tegra264)"

inherit l4t_deb_pkgfeed features_check

REQUIRED_DISTRO_FEATURES = "vulkan"

MAINSUM:tegra234 = "3901921ee08d994a5319a9d201bd5b730a2a19ca0a32796b412631895081bf5f"
MAINSUM:tegra264 = "012dc11564ec2aed1f34862528d6d1b47e02060df62cd2fd6c38df4f9a7639ff"

SRC_SOC_DEBS:tegra234 = "${@l4t_deb_pkgname(d, 'vulkan-sc-nvgpu')};subdir=${BP};name=main"
SRC_SOC_DEBS:tegra264 = "${@l4t_deb_pkgname(d, 'vulkan-sc-openrm')};subdir=${BP};name=main"

SRC_URI[main.sha256sum] = "${MAINSUM}"

S = "${UNPACKDIR}/${BP}"

do_configure[noexec] = True
do_compile[noexec] = True

do_install:tegra234() {
    install -d ${D}${libdir}
    install -m 0644 ${S}/opt/nvidia/l4t-gpu-libs/nvgpu/libnvidia-vksc-core.so.${L4T_LIB_VERSION} ${D}${libdir}/
    ln -sf libnvidia-vksc-core.so.${L4T_LIB_VERSION} ${D}${libdir}/libnvidia-vksc-core.so.1
    ln -sf libnvidia-vksc-core.so.1 ${D}${libdir}/libnvidia-vksc-core.so
}

do_install:tegra264() {
    install -d ${D}${libdir}
    install -m 0644 ${S}/opt/nvidia/l4t-gpu-libs/openrm/libnvidia-vksc-openrm.so.${L4T_LIB_VERSION} ${D}${libdir}/
    ln -sf libnvidia-vksc-openrm.so.${L4T_LIB_VERSION} ${D}${libdir}/libnvidia-vksc-openrm.so.1
    ln -sf libnvidia-vksc-openrm.so.1 ${D}${libdir}/libnvidia-vksc-openrm.so
    ln -sf libnvidia-vksc-openrm.so.${L4T_LIB_VERSION} ${D}${libdir}/libnvidia-vksc-core.so.1
    ln -sf libnvidia-vksc-core.so.1 ${D}${libdir}/libnvidia-vksc-core.so
}

FILES_SOLIBSDEV = ""
SOLIBS = ".so*"

INHIBIT_PACKAGE_STRIP = True
INHIBIT_SYSROOT_STRIP = True
INHIBIT_PACKAGE_DEBUG_SPLIT = True
INSANE_SKIP = "dev-so ldflags"
RDEPENDS:${PN} += "tegra-libraries-core tegra-libraries-eglcore tegra-libraries-nvsci"

PACKAGE_ARCH = "${SOC_FAMILY_PKGARCH}"

DESCRIPTION = "Dummy recipe for bringing in CUDA tools and libraries"
LICENSE = "MIT"

DEPENDS = " \
    cuda-command-line-tools \
    cuda-compiler \
    cuda-libraries \
    cuda-nvml \
"

do_fetch[noexec] = True
do_unpack[noexec] = True
do_patch[noexec] = True
do_configure[noexec] = True
do_compile[noexec] = True
do_install[noexec] = True

COMPATIBLE_MACHINE:class-target = "tegra"
PACKAGE_ARCH:class-target = "${TEGRA_PKGARCH}"

PACKAGES = "${PN} ${PN}-dev"
ALLOW_EMPTY:${PN} = True
RDEPENDS:${PN} = "cuda-command-line-tools cuda-compiler cuda-libraries-dev cuda-nvml-dev"
INSANE_SKIP:${PN} = "dev-deps"
BBCLASSEXTEND = "native nativesdk"

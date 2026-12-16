DESCRIPTION = "Dummy recipe for bringing in CUDA command-line tools"
LICENSE = "MIT"

PR = "r1"

CUDA_COMPONENTS = "cuda-cupti cuda-gdb cuda-nvdisasm cuda-nvtx cuda-sanitizer"
DEPENDS = "${CUDA_COMPONENTS}"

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
RDEPENDS:${PN} = "${CUDA_COMPONENTS}"
BBCLASSEXTEND = "native nativesdk"

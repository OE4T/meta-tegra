DESCRIPTION = "Dummy recipe for bringing in CUDA libraries"
LICENSE = "MIT"

CUDA_COMPONENTS = " \
    cuda-cudart \
    cuda-nvrtc \
    libcublas \
    libcufft \
    libcufile \
    libcurand \
    libcusolver \
    libcusparse \
    libnpp\
    libnvjitlink \
    libnvfatbin \
    libnvjpeg \
"

CUDA_COMPONENTS:append:class-target = " libcudla"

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
RDEPENDS:${PN}-dev = "${@' '.join(['%s-dev' % pkg for pkg in d.getVar('CUDA_COMPONENTS').split()])} cuda-nvml-dev cuda-nvcc-headers cuda-cccl cuda-crt"
BBCLASSEXTEND = "native nativesdk"

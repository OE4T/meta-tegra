require tegra-binaries-${PV}.inc
require tegra-shared-binaries.inc

COMPATIBLE_MACHINE = "(tegra)"

do_fetch[noexec] = True
do_unpack[noexec] = True
do_patch[noexec] = True
do_configure[noexec] = True
do_compile[noexec] = True

do_install() {
    install -D -t ${D}${base_bindir} -m 0755 ${S}/tools/kernel_flash/bin/aarch64/adbd64
}

PACKAGE_ARCH = "${MACHINE_ARCH}"

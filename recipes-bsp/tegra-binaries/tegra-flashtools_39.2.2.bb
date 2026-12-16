LICENSE = "LicenseRef-Proprietary"
LIC_FILES_CHKSUM = "file://Tegra_Software_License_Agreement-Tegra-Linux.txt;md5=376d20bd5275442226fcdf54e4844ddf"

SRC_URI = "\
    ${L4T_URI_BASE}/${L4T_BSP_PREFIX}_Linux_R${L4T_VERSION}_aarch64.tbz2 \
    file://0001-Convert-BUP_generator.py-to-Python3.patch \
    file://0002-Convert-gen_tos_part_img.py-to-Python3.patch \
    file://0003-Update-tegra-python-scripts-for-Python3.patch \
    file://0004-Remove-xxd-dependency-from-l4t_sign_image.sh.patch \
    file://0005-Rework-logging-in-l4t_sign_image.sh.patch \
    file://0006-Fix-location-of-bsp_version-file-in-l4t_bup_gen.func.patch \
    file://0007-Fix-bootburn_t264_py-path-in-tegraflash.py.patch \
    file://0008-bootburn-force-fork-start-method.patch \
"
SRC_URI[sha256sum] = "63d3d9927cd9bcb7ae515eccf735a73e81b167aab6a101b79c72c2e17d4ffa07"

inherit l4t_bsp

S = "${UNPACKDIR}/Linux_for_Tegra"
B = "${WORKDIR}/build"

COMPATIBLE_HOST = "(x86_64.*)"
COMPATIBLE_HOST:class-native = ""

INHIBIT_DEFAULT_DEPS = True
DEPENDS = "tegra-helper-scripts python3-pyyaml"

do_compile[noexec] = True

BINDIR = "${bindir}/tegra-flash"

do_install() {
    install -d ${D}${BINDIR}
    install -m 0755 ${S}/bootloader/chkbdinfo ${D}${BINDIR}
    install -m 0755 ${S}/bootloader/fiptool ${D}${BINDIR}
    install -m 0755 ${S}/bootloader/tegrabct_v2 ${D}${BINDIR}
    install -m 0755 ${S}/bootloader/tegradevflash_v2 ${D}${BINDIR}
    install -m 0755 ${S}/bootloader/tegrahost_v2 ${D}${BINDIR}
    install -m 0755 ${S}/bootloader/tegraparser_v2 ${D}${BINDIR}
    install -m 0755 ${S}/bootloader/tegrarcm_v2 ${D}${BINDIR}
    install -m 0755 ${S}/bootloader/tegrasign_v3* ${D}${BINDIR}
    install -m 0755 ${S}/bootloader/tegraopenssl ${D}${BINDIR}
    install -m 0755 ${S}/bootloader/xmss-sign ${D}${BINDIR}
    install -d ${D}${BINDIR}/pyfdt
    install -m 0644 ${S}/bootloader/pyfdt/*.py ${D}${BINDIR}/pyfdt/
    install -m 0755 ${S}/bootloader/tegraflash*.py ${D}${BINDIR}
    install -m 0755 ${S}/bootloader/ed25519.py ${D}${BINDIR}
    install -m 0644 ${S}/bootloader/t234.py ${D}${BINDIR}
    install -m 0755 ${S}/bootloader/dtbcheck.py ${D}${BINDIR}
    install -m 0755 ${S}/bootloader/sw_memcfg_overlay.pl ${D}${BINDIR}
    sed -i -e's,^#!/usr/bin/perl,#!/usr/bin/env perl,' ${D}${BINDIR}/sw_memcfg_overlay.pl
    install -m 0755 ${S}/bootloader/BUP_generator.py ${D}${BINDIR}
    install -m 0644 ${S}/bootloader/l4t_bup_gen.func ${D}${BINDIR}

    install -m 0644 ${S}/bootloader/odmsign.func ${D}${BINDIR}

    install -m 0755 ${S}/bootloader/mksparse ${D}${BINDIR}
    install -m 0755 ${S}/bootloader/mkbootimg ${D}${BINDIR}

    install -m 0755 ${S}/nv_tegra/tos-scripts/gen_tos_part_img.py ${D}${BINDIR}

    install -m 0755 ${S}/l4t_sign_image.sh ${D}${BINDIR}
    sed -i -e's,^\(L4T_BOOTLOADER_DIR=.*\)/bootloader,\1,' ${D}${BINDIR}/l4t_sign_image.sh
    install -m 0755 ${S}/create_l4t_bsp_images.py ${D}${BINDIR}/
    cp -R --no-dereference --preserve=links,mode,timestamps ${S}/unified_flash ${D}${BINDIR}/
}

RDEPENDS:${PN} = "tegra-helper-scripts python3-pyyaml bash"

INHIBIT_PACKAGE_STRIP = True
INHIBIT_PACKAGE_DEBUG_SPLIT = True
INHIBIT_SYSROOT_STRIP = True
# Some of the prebuilt tools are for 32-bit x86 instead of x86-64
INSANE_SKIP:${PN} = "arch"

BBCLASSEXTEND = "native nativesdk"

require optee-l4t.inc
TEGRA_SRC_SUBARCHIVE_OPTS = "--strip-components=1 optee/optee_os"

LICENSE = "BSD-2-Clause & Proprietary"
LIC_FILES_CHKSUM = " \
    file://LICENSE;md5=21712c598e942c57c6afd1e8148d2459 \
    file://LICENSE.NVIDIA;md5=5c5fdb4106f8f874e7f96eed38030b85 \
"

SRC_URI:append = " file://0001-core-Fix-GCC-15-build-errors.patch;striplevel=2"

OPTEEMACHINE ?= "invalid"
OPTEEMACHINE:tegra ?= "tegra"

OPTEE_ARCH = "null"
OPTEE_ARCH:aarch64 = "arm64"

NV_CCC_PREBUILT = "${S}/prebuilt/${OPTEE_NV_PLATFORM}/libcommon_crypto.a"
NV_OPTEE_PRIVATE_PREBUILT = ""
NV_OPTEE_PRIVATE_PREBUILT:tegra264 = "${S}/prebuilt/${OPTEE_NV_PLATFORM}/liboptee_private.a"

S = "${UNPACKDIR}/optee_os"
B = "${WORKDIR}/build"

CFLAGS[unexport] = "1"
LDFLAGS[unexport] = "1"
CPPFLAGS[unexport] = "1"
AS[unexport] = "1"
LD[unexport] = "1"

do_configure[noexec] = "1"

EXTRA_OEMAKE += "\
    PLATFORM=${OPTEEMACHINE} \
    PLATFORM_FLAVOR=${OPTEE_NV_PLATFORM} \
    CROSS_COMPILE_core=${HOST_PREFIX} \
    CROSS_COMPILE_ta_${OPTEE_ARCH}=${HOST_PREFIX} \
    ${@' NV_CCC_PREBUILT=${NV_CCC_PREBUILT}' if d.getVar('NV_CCC_PREBUILT') else ''} \
    ${@' NV_OPTEE_PRIVATE_PREBUILT=${NV_OPTEE_PRIVATE_PREBUILT}' if d.getVar('NV_OPTEE_PRIVATE_PREBUILT') else ''} \
    ${@d.getVar('FTPM_CFG') if bb.utils.to_boolean(d.getVar('OPTEE_ENABLE_FTPM')) else ''} \
"

do_compile() {
    oe_runmake -C ${S} all
}
do_compile[cleandirs] = "${B}"

INHIBIT_PACKAGE_STRIP = "1"
INHIBIT_SYSROOT_STRIP = "1"

require optee-cve.inc

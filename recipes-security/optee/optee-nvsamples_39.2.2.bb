DESCRIPTION = "NVIDIA OP-TEE sample applications for Jetson platforms"
HOMEPAGE = "https://developer.nvidia.com/embedded"
LICENSE = "BSD-2-Clause"
LICENSE:tegra264 = "BSD-2-Clause & BSD-3-Clause"
LIC_FILES_CHKSUM = "file://LICENSE;md5=6938d70d5e5d49d31049419e85bb82f8"
LIC_FILES_CHKSUM:append:tegra264 = " file://tpm-dispatcher/LICENSE;md5=a98bfb3a03ef0e0f79f4b85231a60964"

require optee-l4t.inc
TEGRA_SRC_SUBARCHIVE_OPTS = "--strip-components=1 optee/samples"

SRC_URI += " \
    file://0001-Update-makefiles-for-OE-builds.patch \
    file://0002-tpm-dispatcher-Update-makefiles-for-OE-builds.patch \
    file://0003-tpm-dispatcher-Reopen-fTPM-during-Linux-handoff.patch \
    file://0004-tpm-dispatcher-Enable-supplicant-enumeration.patch \
"

DEPENDS += "optee-os-tadevkit optee-client"
DEPENDS:append:libc-musl = " argp-standalone"

LDADD:append:libc-musl = " -L${STAGING_LIBDIR} -largp"

export LDADD

S = "${UNPACKDIR}/samples"
B = "${WORKDIR}/build"

# Build the samples consumed by do_install instead of discovering new apps.
OPTEE_NV_SAMPLE_APPS = "cpubl-payload-dec hwkey-agent luks-srv pkcs11-sample ${@'ftpm-helper' if bb.utils.to_boolean(d.getVar('OPTEE_ENABLE_FTPM')) else ''}"
OPTEE_NV_SAMPLE_APPS:append:tegra264 = "${@' tpm-dispatcher' if bb.utils.to_boolean(d.getVar('OPTEE_ENABLE_FTPM')) else ''}"
EXTRA_OEMAKE += "CROSS_COMPILE=${HOST_PREFIX} SAMPLE_APPS_LIST='${OPTEE_NV_SAMPLE_APPS}'"

do_compile() {
    oe_runmake -C ${S} all
}
do_compile[cleandirs] = "${B}"

do_install() {
    install -d ${D}${nonarch_base_libdir}/optee_armtz
    install -m 0644 ${B}/ta/hwkey-agent/82154947-c1bc-4bdf-b89d-04f93c0ea97c.ta ${D}${nonarch_base_libdir}/optee_armtz
    oe_runmake -C ${S}/hwkey-agent/host install DESTDIR="${D}"

    install -D -m 0755 ${B}/early_ta/luks-srv/b83d14a8-7128-49df-9624-35f14f65ca6c.stripped.elf -t ${D}${includedir}/optee/early_ta/luks-srv
    install -D -m 0755 ${B}/early_ta/cpubl-payload-dec/0e35e2c9-b329-4ad9-a2f5-8ca9bbbd7713.stripped.elf -t ${D}${includedir}/optee/early_ta/cpubl-payload-dec
    oe_runmake -C ${S}/luks-srv/host install DESTDIR="${D}"

    if ${@'true' if bb.utils.to_boolean(d.getVar('OPTEE_ENABLE_FTPM')) else 'false'}; then
        install -D -m 0755 ${B}/early_ta/ftpm-helper/a6a3a74a-77cb-433a-990c-1dfb8a3fbc4c.stripped.elf -t ${D}${includedir}/optee/early_ta/ftpm-helper
        oe_runmake -C ${S}/ftpm-helper/host install DESTDIR="${D}"
    fi

    oe_runmake -C ${S}/pkcs11-sample/host install DESTDIR="${D}"
}

do_install:append:tegra264() {
    if ${@'true' if bb.utils.to_boolean(d.getVar('OPTEE_ENABLE_FTPM')) else 'false'}; then
        install -D -m 0755 ${B}/early_ta/tpm-dispatcher/bc50d971-d4c9-42c4-82cb-343fb7f37896.stripped.elf -t ${D}${includedir}/optee/early_ta/tpm-dispatcher
        oe_runmake -C ${S}/tpm-dispatcher/host install DESTDIR="${D}"
    fi
}

PACKAGES =+ "${PN}-luks-srv ${PN}-hwkey-agent ${@'${PN}-ftpm-helper' if bb.utils.to_boolean(d.getVar('OPTEE_ENABLE_FTPM')) else ''} ${PN}-pkcs11-sample"
PACKAGE_BEFORE_PN:append:tegra264 = "${@' ${PN}-tpm-dispatcher' if bb.utils.to_boolean(d.getVar('OPTEE_ENABLE_FTPM')) else ''}"
FILES:${PN}-hwkey-agent = "${nonarch_base_libdir}/optee_armtz/82154947-c1bc-4bdf-b89d-04f93c0ea97c.ta ${sbindir}/nvhwkey-app"
FILES:${PN}-luks-srv = "${sbindir}/nvluks-srv-app"
FILES:${PN}-ftpm-helper = "${sbindir}/nvftpm-helper-app"
FILES:${PN}-pkcs11-sample = "${sbindir}/nvpkcs11-sample-app"
FILES:${PN}-tpm-dispatcher = "${sbindir}/nvtpm-dispatcher-test"
LICENSE:${PN}-tpm-dispatcher = "BSD-3-Clause"
ALLOW_EMPTY:${PN} = "1"
RDEPENDS:${PN} = " \
    ${PN}-luks-srv \
    ${PN}-hwkey-agent \
    ${PN}-pkcs11-sample \
    ${@'${PN}-ftpm-helper kernel-module-tpm-ftpm-tee optee-ftpm' if bb.utils.to_boolean(d.getVar('OPTEE_ENABLE_FTPM')) else ''} \
"
RDEPENDS:${PN}:append:tegra264 = "${@' ${PN}-tpm-dispatcher' if bb.utils.to_boolean(d.getVar('OPTEE_ENABLE_FTPM')) else ''}"
RRECOMMENDS:${PN} = " ${@ 'tegra-configs-udev' if bb.utils.to_boolean(d.getVar('OPTEE_ENABLE_FTPM')) else ''}"
INHIBIT_SYSROOT_STRIP = "1"
INSANE_SKIP:${PN} = "already-stripped"

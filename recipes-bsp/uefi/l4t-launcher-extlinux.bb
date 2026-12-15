DESCRIPTION = "Generate an extlinux.conf for use with L4TLauncher UEFI application"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

COMPATIBLE_MACHINE = "(tegra)"

DEPENDS = "tegra-flashtools-native dtc-native"

TEGRA_UEFI_SIGNING_CLASS ??= "tegra-uefi-signing"

inherit l4t-extlinux-config kernel-artifact-names python3native ${TEGRA_UEFI_SIGNING_CLASS}

KERNEL_ARGS ??= ""
DTBFILE ?= "${@os.path.basename(d.getVar('KERNEL_DEVICETREE').split()[0])}"
EXTERNAL_KERNEL_DEVICETREE ?= "${@'${RECIPE_SYSROOT}/boot/devicetree' if d.getVar('PREFERRED_PROVIDER_virtual/dtb') else ''}"

# Need to handle:
#  a) Kernel with no initrd/initramfs
#  b) Kernel with bundled initramfs
#  c) Kernel with separate initrd
def compute_dependencies(d):
    deps = "virtual/kernel:do_deploy"
    initramfs_image = d.getVar('INITRAMFS_IMAGE') or ''
    if initramfs_image != '' and not d.getBool('INITRAMFS_IMAGE_BUNDLE'):
        deps += " %s:do_image_complete" % initramfs_image
    return deps


PATH =. "${STAGING_BINDIR_NATIVE}/tegra-flash:"

do_configure() {
    :
}

do_compile() {
    if [ -n "${INITRAMFS_IMAGE}" ]; then
        if [ "${@d.getBool('INITRAMFS_IMAGE_BUNDLE')}" = "True" ]; then
	    cp -L ${DEPLOY_DIR_IMAGE}/${KERNEL_IMAGETYPE}-${INITRAMFS_LINK_NAME}.bin ${B}/${KERNEL_IMAGETYPE}
	else
	    cp -L ${DEPLOY_DIR_IMAGE}/${KERNEL_IMAGETYPE}-${MACHINE}.bin ${B}/${KERNEL_IMAGETYPE}
	    cp -L ${DEPLOY_DIR_IMAGE}/${INITRAMFS_IMAGE}-${MACHINE}.cpio.gz ${B}/initrd
	fi
    else
	cp -L ${DEPLOY_DIR_IMAGE}/${KERNEL_IMAGETYPE}-${MACHINE}.bin ${B}/${KERNEL_IMAGETYPE}
    fi
}
do_compile[depends] += "${@compute_dependencies(d)}"
do_compile[dirs] = "${B}"

python do_copy_dtb_overlays() {
   import glob

   if d.getVar('L4T_UBOOT_EXTLINUX_FDT'):
        oe4t.dtbutils.copy_dtb_files(d.getVar('L4T_UBOOT_EXTLINUX_FDT'),
                                          d.getVar('B'), d)

   if d.getVar('UBOOT_EXTLINUX_FDTOVERLAYS'):
        oe4t.dtbutils.copy_dtb_files(d.getVar('UBOOT_EXTLINUX_FDTOVERLAYS'),
                                          d.getVar('B'), d)

   if d.getVar('L4T_UBOOT_EXTLINUX_EXTRA_FDTS'):
        oe4t.dtbutils.copy_dtb_files(d.getVar('L4T_UBOOT_EXTLINUX_EXTRA_FDTS'),
                                          d.getVar('B'), d)

   extern_root = d.getVar('EXTERNAL_KERNEL_DEVICETREE')
   if extern_root and os.path.isdir(extern_root):
       dtbs = [os.path.basename(f) for f in glob.glob(os.path.join(extern_root, '*.dtb'))]
       if dtbs:
           oe4t.dtbutils.copy_dtb_files(' '.join(dtbs), d.getVar('B'), d)
       dtbos = [os.path.basename(f) for f in glob.glob(os.path.join(extern_root, '*.dtbo'))]
       if dtbos:
           oe4t.dtbutils.copy_dtb_files(' '.join(dtbos), d.getVar('B'), d)
}
do_copy_dtb_overlays[dirs] = "${B}"
do_copy_dtb_overlays[depends] += "virtual/kernel:do_deploy"
do_copy_dtb_overlays[depends] += "${@'virtual/dtb:do_populate_sysroot' if d.getVar('PREFERRED_PROVIDER_virtual/dtb') else ''}"
do_copy_dtb_overlays[depends] += "${@'virtual/dtbo:do_populate_sysroot' if d.getVar('PREFERRED_PROVIDER_virtual/dtbo') else ''}"

addtask copy_dtb_overlays after do_configure before do_sign_files

sign_extlinux_files() {
    while [ $# -gt 0 ]; do
        tegra_uefi_split_sign "$1"
        shift
    done
}

do_sign_files() {
    local files_to_sign="extlinux.conf"
    if [ -n "${L4T_UBOOT_EXTLINUX_FDT}" ]; then
        files_to_sign="$files_to_sign ${L4T_UBOOT_EXTLINUX_FDT}"
    fi
    if [ -n "${UBOOT_EXTLINUX_FDTOVERLAYS}" ]; then
        files_to_sign="$files_to_sign ${UBOOT_EXTLINUX_FDTOVERLAYS}"
    fi
    if [ -n "${L4T_UBOOT_EXTLINUX_EXTRA_FDTS}" ]; then
        files_to_sign="$files_to_sign ${L4T_UBOOT_EXTLINUX_EXTRA_FDTS}"
    fi
    if [ -n "${INITRAMFS_IMAGE}" -a "${@d.getBool('INITRAMFS_IMAGE_BUNDLE')}" != "True" ]; then
        files_to_sign="$files_to_sign initrd"
    fi
    sign_extlinux_files $files_to_sign
}
do_sign_files[dirs] = "${B}"
do_sign_files[depends] += "${TEGRA_UEFI_SIGNING_TASKDEPS}"
do_sign_files[file-checksums] += "${TEGRA_UEFI_SIGNING_FILECHECKSUMS}"

addtask sign_files after do_compile do_create_extlinux_config do_copy_dtb_overlays before do_install

do_install() {
    install -d ${D}${L4T_EXTLINUX_BASEDIR}/extlinux
    install -m 0644 ${B}/${KERNEL_IMAGETYPE} ${D}${L4T_EXTLINUX_BASEDIR}/
    install -d ${D}${L4T_EXTLINUX_BASEDIR}/dtb
    if [ -n "${L4T_UBOOT_EXTLINUX_FDT}" ]; then
        install -m 0644 ${B}/${L4T_UBOOT_EXTLINUX_FDT}* ${D}${L4T_EXTLINUX_BASEDIR}/dtb/
    fi
    if [ -n "${UBOOT_EXTLINUX_FDTOVERLAYS}" ]; then
        for overlay in ${UBOOT_EXTLINUX_FDTOVERLAYS}; do
            install -m 0644 ${B}/${overlay}* ${D}${L4T_EXTLINUX_BASEDIR}/
        done
    fi
    if [ -n "${L4T_UBOOT_EXTLINUX_EXTRA_FDTS}" ]; then
        for fdt in ${L4T_UBOOT_EXTLINUX_EXTRA_FDTS}; do
            install -m 0644 ${B}/${fdt}* ${D}${L4T_EXTLINUX_BASEDIR}/dtb/
        done
    fi
    for dtb in ${B}/*.dtb; do
        [ -f "$dtb" ] && install -m 0644 "$dtb" ${D}${L4T_EXTLINUX_BASEDIR}/dtb/
    done
    for dtbo in ${B}/*.dtbo; do
        [ -f "$dtbo" ] && install -m 0644 "$dtbo" ${D}${L4T_EXTLINUX_BASEDIR}/
    done
    if [ -n "${INITRAMFS_IMAGE}" -a "${@d.getBool('INITRAMFS_IMAGE_BUNDLE')}" != "True" ]; then
        install -m 0644 ${B}/initrd* ${D}${L4T_EXTLINUX_BASEDIR}/
    fi
    install -m 0644 ${B}/extlinux.conf* ${D}${L4T_EXTLINUX_BASEDIR}/extlinux/
}

# Configured DTBs and overlays will be put in the main package. All other staged
# DTBs and DTBOs go into the dtb-extra package (e.g. for jetson-io).
PACKAGES += "${PN}-dtb-extra"
FILES:${PN}-dtb-extra = "${L4T_EXTLINUX_BASEDIR}/dtb/* ${L4T_EXTLINUX_BASEDIR}/*.dtbo"
FILES:${PN} = " \
    ${L4T_EXTLINUX_BASEDIR}/${KERNEL_IMAGETYPE} \
    ${L4T_EXTLINUX_BASEDIR}/extlinux \
    ${L4T_EXTLINUX_BASEDIR}/initrd* \
    ${@' '.join([d.getVar('L4T_EXTLINUX_BASEDIR') + '/dtb/' + f + '*' for f in (d.getVar('L4T_UBOOT_EXTLINUX_FDT') or '').split() + (d.getVar('L4T_UBOOT_EXTLINUX_EXTRA_FDTS') or '').split()])} \
    ${@' '.join([d.getVar('L4T_EXTLINUX_BASEDIR') + '/' + f + '*' for f in (d.getVar('UBOOT_EXTLINUX_FDTOVERLAYS') or '').split()])} \
"
PACKAGE_ARCH = "${MACHINE_ARCH}"

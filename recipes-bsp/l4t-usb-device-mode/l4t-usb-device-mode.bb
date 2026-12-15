DESCRIPTION = "Configuration for setting up L4T USB device mode gadgets"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = "\
    file://70-l4t-usb-gadget.network \
    file://70-l4tbr0.network \
    file://l4tbr0.netdev \
    file://98-usb-gadget-tty.rules \
    file://serial-getty@ttyGS0.service.d/no-tty-reset.conf \
"

COMPATIBLE_MACHINE = "(tegra)"

inherit features_check

REQUIRED_DISTRO_FEATURES = "systemd"

S = "${UNPACKDIR}"

do_configure[noexec] = True
do_compile[noexec] = True

do_install() {
    install -d ${D}${sysconfdir}/systemd/network
    install -m 0644 ${S}/l4tbr0.netdev ${D}${sysconfdir}/systemd/network/
    install -m 0644 ${S}/70-l4tbr0.network ${D}${sysconfdir}/systemd/network/
    install -m 0644 ${S}/70-l4t-usb-gadget.network ${D}${sysconfdir}/systemd/network/
    install -d ${D}${sysconfdir}/udev/rules.d
    install -m 0644 ${S}/98-usb-gadget-tty.rules ${D}${sysconfdir}/udev/rules.d/
    install -d ${D}${systemd_system_unitdir}/serial-getty@ttyGS0.service.d
    install -m 0644 ${S}/serial-getty@ttyGS0.service.d/no-tty-reset.conf ${D}${systemd_system_unitdir}/serial-getty@ttyGS0.service.d/
}

FILES:${PN} += "${systemd_system_unitdir}/serial-getty@ttyGS0.service.d/no-tty-reset.conf"

L4T_USBGX_DEPENDS ?= "libusbgx-tegra"

RDEPENDS:${PN} = "${L4T_USBGX_DEPENDS}"
RRECOMMENDS:${PN} = "kernel-module-ucsi-ccg"

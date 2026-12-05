require edk2-firmware.inc
require edk2-firmware-core-tegra-39.2.1.inc
require conf/image-uefi.conf

LICENSE .= " AND LicenseRef-Proprietary"

LIC_FILES_CHKSUM += "file://../edk2-platforms/License.txt;md5=2b415520383f7964e96700ae12b4570a"
LIC_FILES_CHKSUM += "file://../edk2-nvidia/LICENSE;md5=52d8683e3d65a77ef84cc863e3f24f25"
LIC_FILES_CHKSUM += "file://../edk2-nvidia-non-osi/Silicon/NVIDIA/Drivers/NvGopDriver/NOTICE.nvgop-chips-platform.efi;md5=06d7391520aeeb988e2265dbb859286c"
LIC_FILES_CHKSUM += "file://../edk2-nvidia-non-osi/Silicon/NVIDIA/Drivers/NvGopDriver/NOTICE.nvgop-gb1xx-platform.efi;md5=9e5f17821be35eed9a8cd2c7fc05897d"

inherit python3native

DEPENDS += "dtc-native python3-kconfiglib-native"

SRC_URI_EDK2_PLATFORMS = "git://github.com/NVIDIA/edk2-platforms.git;protocol=https;branch=r39.2.1-updates"
SRC_URI_EDK2_NVIDIA = "git://github.com/NVIDIA/edk2-nvidia.git;protocol=https;branch=r39.2.1-updates"
SRC_URI_EDK2_NONOSI = "git://github.com/NVIDIA/edk2-non-osi.git;protocol=https;branch=r39.2.1-updates"
SRC_URI_EDK2_NVIDIA_NONOSI = "git://github.com/NVIDIA/edk2-nvidia-non-osi.git;protocol=https;branch=r39.2.1-updates"

SRCREV_edk2-non-osi = "c07d24e45c87d175ad1dc5d74b2c7feed9356503"
SRCREV_edk2-nvidia = "7e9f9ec4de8d979807683a7b4605a15ec3299b89"
SRCREV_edk2-nvidia-non-osi = "a7f635e781e067613b5080da22bd563072718cb6"
SRCREV_edk2-platforms = "30c062833913616d54e2101c9d3157e955de1054"

SRC_URI += "\
    ${SRC_URI_EDK2_PLATFORMS};name=edk2-platforms;destsuffix=edk2-tegra/edk2-platforms \
    ${SRC_URI_EDK2_NONOSI};name=edk2-non-osi;destsuffix=edk2-tegra/edk2-non-osi \
    ${SRC_URI_EDK2_NVIDIA};name=edk2-nvidia;destsuffix=edk2-tegra/edk2-nvidia \
    ${SRC_URI_EDK2_NVIDIA_NONOSI};name=edk2-nvidia-non-osi;destsuffix=edk2-tegra/edk2-nvidia-non-osi \
"

SRCREV_FORMAT = "edk2_edk2-platforms_edk2-non-osi_edk2-nvidia_edk2-nvidia-non-osi"

SRC_URI += "\
    file://0001-Update-tools_def.template-for-toolchain-differences.patch \
    file://0002-PrePi-use-GCC5-instead-of-GCC-in-build-options.patch;patchdir=../edk2-nvidia \
    file://0003-BaseTools-StringFuncs-fix-gcc-16-warning.patch \
    file://0004-BaseTools-EfiRom-fix-compiler-warning.patch \
    file://0005-MdeModulePkg-CustomizedDisplayLib-fix-gcc-16-warning.patch \
    file://0006-MdeModulePkg-SmbiosMeasurementDxe-fix-gcc-16-warning.patch \
    file://0007-MdeModulePkg-DisplayEngineDxe-fix-gcc-16-warning.patch \
    file://0008-MdeModulePkg-VarCheckHiiLib-fix-gcc-16-warning.patch \
    file://0009-MdeModulePkg-CapsuleOnDiskLoadPei-fix-gcc-16-warning.patch \
    file://0010-NetworkPkg-Add-PXE-ICMP-fragment-copy-tests.patch \
    file://0011-NetworkPkg-UefiPxeBcDxe-Fix-ICMP-buffer-overflow-in-.patch \
    file://0012-NetworkPkg-UefiPxeBcDxe-Clear-ICMP-error-buffer-befo.patch \
    file://0013-EmbeddedPkg-AndroidBootImgLib-Pass-AppendArgs-the-buf.patch \
"

TEGRA_UEFI_VERBOSE_LOGGING ??= "0"
SRC_URI += "${@'file://debugprint.cfg' if bb.utils.to_boolean(d.getVar('TEGRA_UEFI_VERBOSE_LOGGING')) else ''}"

S = "${UNPACKDIR}/edk2-tegra/edk2"

COMPATIBLE_MACHINE = "(tegra)"

S_EDK2_NVIDIA = "${@os.path.normpath(os.path.join(d.getVar('S'), '../edk2-nvidia'))}"

# A bit of a hack here... S is the 'edk2' subtree, and all of the other
# subtrees are prefixed 'edk2', and this happens to work out nicely for
# the debug prefix mapping if we just put 'edk2' as last component of
# TARGET_DBGSRC_DIR.
TARGET_DBGSRC_DIR = "/usr/src/debug/${PN}/${PV}/edk2"

export DEBUG_PREFIX_MAP
# We've patched the tools_def template to pick ths flag up from the
# environment, so we don't end up with `date` commands inserted into
# makefiles for setting the RTC epoch.
export SOURCE_DATE_EPOCH_FLAG = "-DBUILD_EPOCH=${SOURCE_DATE_EPOCH}"

# NVIDIA has some additional tools_def definitions, which get added
# like this as part of the stuart build setup.
apply_tools_def_updates() {
    if [ -e ${S_EDK2_NVIDIA}/Silicon/NVIDIA/tools_def.inc ]; then
        echo "!include Silicon/NVIDIA/tools_def.inc" >> ${S}/Conf/tools_def.txt
    fi
}

# derived from edk2-nvidia/Silicon/NVIDIA/edk2nv/stuart/settings.py
def nvidia_edk2_packages_path(d):
    paths = ':'.join([os.path.normpath(os.path.join(d.getVar('S'), '../{}'.format(m))) for m in ['edk2/BaseTools', 'edk2', 'edk2-platforms', 'edk2-nvidia',
                                                                                                 'edk2-nvidia-non-osi', 'edk2-non-osi',
                                                                                                 'edk2-platforms/Features',
                                                                                                 'edk2-platforms/Features/Intel/OutOfBandManagement']])
    paths += ':' + os.path.normpath(os.path.join(d.getVar('B'), 'nvidia-config', 'Tegra', '${EDK2_PLATFORM}'))
    return paths

do_configure[dirs] =+ "${B}/nvidia-config/Tegra/${EDK2_PLATFORM}"
do_compile[dirs] =+ "${B}/nvidia-config/Tegra/${EDK2_PLATFORM}"

PACKAGES_PATH = "${@nvidia_edk2_packages_path(d)}"

# BUILD_* taken from Silicon/NVIDIA/edk2nv/stuart/settings.py and
#                    builder.py, plus Platform/NVIDIA/Tegra/PlatformBuild.py
EDK2_EXTRA_BUILD = '-D "BUILDID_STRING=v${PV}" -D "BUILD_DATE_TIME=${@format_build_date(d)}" -D "BUILD_PROJECT_TYPE=EDK2"'
TEGRA_BUILD_GUID = '-D "BUILD_GUID=$(cat ${B}/nvidia-config/Tegra/${EDK2_PLATFORM}/PLATFORM_GUID)" -D "BUILD_NAME=${EDK2_PLATFORM}"'

def format_build_date(d):
    import datetime
    return datetime.datetime.fromtimestamp(int(d.getVar("SOURCE_DATE_EPOCH")), datetime.timezone.utc).replace(microsecond=0).isoformat()

def config_fragments(d):
    import oe.patch
    return ' '.join([frag_file for frag_file in oe.patch.src_patches(d, all=True, expand=True) if os.path.splitext(frag_file)[1] == ".cfg"])

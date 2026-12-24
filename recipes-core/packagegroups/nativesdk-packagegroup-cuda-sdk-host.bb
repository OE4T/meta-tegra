SUMMARY = "Host packages for CUDA SDK toolchain"

inherit packagegroup
inherit_defer nativesdk

PACKAGEGROUP_DISABLE_COMPLEMENTARY = True

RDEPENDS:${PN} = "\
    nativesdk-cuda-compiler \
    nativesdk-cuda-cccl \
"

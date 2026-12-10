DESCRIPTION = "NVIDIA TensorRT Plugins for deep learning"
HOMEPAGE = "http://developer.nvidia.com/tensorrt"
LICENSE = "Apache-2.0 AND BSD-3-Clause AND MIT"
LIC_FILES_CHKSUM = " \
  file://LICENSE;md5=71ce4a0fbbf2400c862ffbac094c7f4c \
  file://third_party/cub/LICENSE.TXT;md5=20d1414b801e2a130d7d546685105508 \
  file://parsers/onnx/third_party/onnx/LICENSE;md5=3b83ef96387f14655fc854ddc3c6bd57 \
  file://parsers/onnx/LICENSE;md5=aa3e92f9f2b6da1568c23ceaec468692 \
"

inherit cuda cmake pkgconfig

SRC_REPO = "github.com/NVIDIA/TensorRT.git;protocol=https"
SRCBRANCH = "release/11.4"
SRC_URI = "gitsm://${SRC_REPO};branch=${SRCBRANCH} \
    file://0001-CMakeLists.txt-fix-cross-compilation-issues.patch \
"

# v11.4 tag
SRCREV = "16ed0636df41e4a27d46f82d9028fc50fadc7200"

DEPENDS += "zlib cuda-cudart cuda-culibos cuda-nvrtc protobuf protobuf-native tensorrt"

COMPATIBLE_MACHINE = "(tegra)"

PACKAGECONFIG ??= " \
    plugin \
    parsers \
"
PACKAGECONFIG[plugin] = "-DBUILD_PLUGINS=ON,-DBUILD_PLUGINS=OFF,"
PACKAGECONFIG[parsers] = "-DBUILD_PARSERS=ON,-DBUILD_PARSERS=OFF,"

EXTRA_OECMAKE = '-DBUILD_SAMPLES=OFF \
  -DCMAKE_CUDA_ARCHITECTURES="${CUDA_ARCHITECTURES}" \
  -DTRT_BUILD_ALLOW_CCACHE=OFF \
  -DProtobuf_PROTOC_EXECUTABLE="${STAGING_BINDIR_NATIVE}/protoc" \
  -DONNX_CUSTOM_PROTOC_EXECUTABLE="${STAGING_BINDIR_NATIVE}/protoc" \
  -DONNX_USE_PROTOBUF_SHARED_LIBS=ON \
  -DCMAKE_FIND_PACKAGE_PREFER_CONFIG=ON \
'

EXTRA_OECMAKE:append:tegra264 = " -DTRT_BUILD_INCLUDE_BERT_QKV_PLUGIN=OFF"

LDFLAGS += "-Wl,--no-undefined"

CXXFLAGS += "-idirafter ${S}/include"
CUDAFLAGS += "-Xcompiler -idirafter,${S}/include"

do_install:append() {
    install -d ${D}${includedir}
    install -m 0644 ${S}/include/NvInferPlugin.h ${D}${includedir}
    install -m 0644 ${S}/include/NvInferPluginUtils.h ${D}${includedir}
    install -m 0644 ${S}/include/NvOnnxConfig.h ${D}${includedir}
    install -m 0644 ${S}/parsers/onnx/NvOnnxParser.h ${D}${includedir}
}

RDEPENDS:${PN} += "cudnn libcublas"

CVE_PRODUCT = "nvidia:tensorrt"

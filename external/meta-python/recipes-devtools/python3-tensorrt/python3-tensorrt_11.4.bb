SUMMARY = "Python bindings for TensorRT"
HOMEPAGE = "http://developer.nvidia.com/tensorrt"
LICENSE = "LicenseRef-Proprietary"
LIC_FILES_CHKSUM = "file://python/packaging/bindings_wheel/LICENSE.txt;md5=0f58ca2991dd21e8f5c268a18ac2535b"

DEPENDS = "python3-pybind11 tensorrt-core tensorrt-plugins"

COMPATIBLE_MACHINE = "(tegra)"

inherit cmake cuda python3-dir python3targetconfig

SRC_REPO = "github.com/NVIDIA/TensorRT.git;protocol=https"
SRCBRANCH = "release/${PV}"
SRC_URI = "gitsm://${SRC_REPO};branch=${SRCBRANCH} \
           file://0001-Fixups-for-cross-building-in-OE.patch \
    "

# v${PV} tag
SRCREV = "16ed0636df41e4a27d46f82d9028fc50fadc7200"

EXTRA_OECMAKE = "-DBUILD_PYTHON=ON -DBUILD_PLUGINS=OFF -DBUILD_PARSERS=OFF -DBUILD_SAMPLES=OFF \
                 -DCMAKE_CUDA_ARCHITECTURES=${CUDA_ARCHITECTURES} \
                 -DTRT_BUILD_ALLOW_CCACHE=OFF \
                 -DTRT_BUILD_PYTHON_PY_VERSIONS=${PYTHON_BASEVERSION} \
                 -DTRT_BUILD_PYTHON_EXTERNALS_PATH=${STAGING_INCDIR} \
                 -DCMAKE_BUILD_TYPE=Release "

OECMAKE_TARGET_COMPILE = "tensorrt_bindings_tensorrt_${PYTHON_BASEVERSION}"

CXXFLAGS += "${CUDA_CXXFLAGS}"
CXXFLAGS += "-idirafter ${S}/include"

do_install() {
    TRT_MAJOR=$(awk '/^#define TRT_MAJOR_ENTERPRISE/ {print $3}' ${STAGING_INCDIR}/NvInferVersion.h)
    TRT_MINOR=$(awk '/^#define TRT_MINOR_ENTERPRISE/ {print $3}' ${STAGING_INCDIR}/NvInferVersion.h)
    TRT_PATCH=$(awk '/^#define TRT_PATCH_ENTERPRISE/ {print $3}' ${STAGING_INCDIR}/NvInferVersion.h)
    TRT_MAJMINPATCH=${TRT_MAJOR}.${TRT_MINOR}.${TRT_PATCH}

    install -d ${D}${PYTHON_SITEPACKAGES_DIR}/tensorrt
    cd ${S}/python/packaging/bindings_wheel/tensorrt
    for f in __init__.py plugin/*.py; do
        ${PYTHON} ${S}/python/scripts/process_wheel_template.py \
            --src-dir ${S}/python/packaging/bindings_wheel/tensorrt \
            --dst-dir ${D}${PYTHON_SITEPACKAGES_DIR}/tensorrt \
            --filepath $f \
            --trt-module tensorrt \
            --trt-py-version ${TRT_MAJMINPATCH} \
            --cuda-version ${CUDA_VERSION} \
            --trt-version ${TRT_MAJMINPATCH} \
            --plugin-disabled 0 \
            --trt-nvinfer-name nvinfer \
            --trt-onnxparser-name nvonnxparser
    done
    chmod 0644 ${D}${PYTHON_SITEPACKAGES_DIR}/tensorrt/__init__.py ${D}${PYTHON_SITEPACKAGES_DIR}/tensorrt/plugin/*.py
    install -m 0755 ${B}/python/tensorrt_bindings-py${PYTHON_BASEVERSION}/tensorrt.so ${D}${PYTHON_SITEPACKAGES_DIR}/tensorrt/
}

FILES:${PN} += "${PYTHON_SITEPACKAGES_DIR}"

RDEPENDS:${PN} = "python3-core python3-ctypes python3-numpy tensorrt-plugins"

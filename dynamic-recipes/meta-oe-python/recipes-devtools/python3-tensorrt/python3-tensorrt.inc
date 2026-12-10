HOMEPAGE = "http://developer.nvidia.com/tensorrt"
LICENSE = "LicenseRef-Proprietary"
LIC_FILES_CHKSUM = "file://python/packaging/bindings_wheel/LICENSE.txt;md5=0f58ca2991dd21e8f5c268a18ac2535b"

FILESEXTRAPATHS:prepend := "${THISDIR}/python3-tensorrt:"

DEPENDS = "python3-pybind11"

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

TRT_PY_MODULE ?= "tensorrt"
TRT_PY_TEMPLATES ?= "__init__.py"

OECMAKE_TARGET_COMPILE = "tensorrt_bindings_${TRT_PY_MODULE}_${PYTHON_BASEVERSION}"

CXXFLAGS += "${CUDA_CXXFLAGS}"
CXXFLAGS += "-idirafter ${S}/include"

do_install() {
    TRT_MAJOR=$(awk '/^#define TRT_MAJOR_ENTERPRISE/ {print $3}' ${STAGING_INCDIR}/NvInferVersion.h)
    TRT_MINOR=$(awk '/^#define TRT_MINOR_ENTERPRISE/ {print $3}' ${STAGING_INCDIR}/NvInferVersion.h)
    TRT_PATCH=$(awk '/^#define TRT_PATCH_ENTERPRISE/ {print $3}' ${STAGING_INCDIR}/NvInferVersion.h)
    TRT_MAJMINPATCH=${TRT_MAJOR}.${TRT_MINOR}.${TRT_PATCH}
    dst=${D}${PYTHON_SITEPACKAGES_DIR}/${TRT_PY_MODULE}

    install -d $dst
    cd ${S}/python/packaging/bindings_wheel/tensorrt
    for f in ${TRT_PY_TEMPLATES}; do
        ${PYTHON} ${S}/python/scripts/process_wheel_template.py \
            --src-dir ${S}/python/packaging/bindings_wheel/tensorrt \
            --dst-dir $dst \
            --filepath $f \
            --trt-module ${TRT_PY_MODULE} \
            --trt-py-version ${TRT_MAJMINPATCH} \
            --cuda-version ${CUDA_VERSION} \
            --trt-version ${TRT_MAJMINPATCH} \
            --plugin-disabled 0 \
            --trt-nvinfer-name nvinfer \
            --trt-onnxparser-name nvonnxparser
        chmod 0644 $dst/$f
    done
    install -m 0755 ${B}/python/${TRT_PY_MODULE}_bindings-py${PYTHON_BASEVERSION}/${TRT_PY_MODULE}.so $dst/
}

FILES:${PN} += "${PYTHON_SITEPACKAGES_DIR}"

RDEPENDS:${PN} = "python3-core python3-ctypes python3-numpy"

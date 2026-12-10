SUMMARY = "Python bindings for TensorRT"

require python3-tensorrt.inc

DEPENDS += "tensorrt-core tensorrt-plugins"

TRT_PY_TEMPLATES = "__init__.py plugin/*.py"

RDEPENDS:${PN} += "tensorrt-plugins"

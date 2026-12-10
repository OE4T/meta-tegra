SUMMARY = "Python bindings for the TensorRT dispatch runtime"

require python3-tensorrt.inc

DEPENDS += "tensorrt-core tensorrt-dispatch"

TRT_PY_MODULE = "tensorrt_dispatch"

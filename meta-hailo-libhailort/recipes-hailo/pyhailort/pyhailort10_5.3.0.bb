DESCRIPTION = "pyhailort - hailo's python API for the Hailo-10H/15/Mars (HailoRT 5.3), built from \
               source against the target's own Python. Installed into \
               ${libdir}/hailort10/site-packages rather than site-packages, so that it can share \
               a rootfs with pyhailort (HailoRT 4.23, Hailo-8): both call their package \
               hailo_platform. Code that drives a Hailo-10H puts that directory first on sys.path; \
               the 'hailo10' command does so for the hailo CLI."

LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://../../../../LICENSE;md5=800c77403398cedcbbbcd86d37f5e0ff \
                    file://../../../../LICENSE-3RD-PARTY.md;md5=eb78bffb175a3f2be317bb4c45fedecf"

SRC_URI = "git://git@github.com/hailo-ai/hailort.git;protocol=https;branch=master"
SRCREV = "d503417f2a0db186a838390fb08690c4ea0f415e"

S = "${UNPACKDIR}/${BB_GIT_DEFAULT_DESTSUFFIX}/hailort/libhailort/bindings/python/platform"

inherit pkgconfig hailort-base python3native setuptools3

DEPENDS += "python3-wheel-native libhailort10 python3-pybind11 git-native"
RDEPENDS:${PN} += "libhailort10 python3-future python3-importlib-metadata python3-netifaces \
                   python3-appdirs python3-contextlib2 python3-netaddr \
                   python3-argcomplete python3-numpy python3-setuptools"

# The Hailo-10H binding's import path. Must match HAILORT10_SITE_PACKAGES in
# demo-celebrity-face-match's ai.py.
HAILORT10_SITE_PACKAGES = "${libdir}/hailort10/site-packages"

# HailoRT master FetchContent-pulls pybind11 2.13.6, which predates CPython 3.14
# support; build against the sysroot's pybind11 instead, as pyhailort_4.23.0.bb
# does (there for NumPy 2). The file sits outside S, hence not a SRC_URI patch.
do_configure:prepend() {
    cat > ${UNPACKDIR}/${BB_GIT_DEFAULT_DESTSUFFIX}/hailort/cmake/external/pybind11.cmake <<'EOFCMAKE'
cmake_minimum_required(VERSION 3.11.0)

# Patched by pyhailort10_5.3.0.bb: use the pybind11 from the Yocto sysroot
# instead of FetchContent'ing 2.13.6 from github.
find_package(pybind11 REQUIRED CONFIG)
EOFCMAKE
}

do_compile:prepend() {
    # these cmake params should have been propagated directly to cmake. However, we inherit setuptools3 and setup.py
    # is responsible for cmake execution. These params must pass to setup.py the ENV variable, and from there, pass to
    # cmake.

    # allow linkage against HailoRT
    export HailoRT_DIR=${STAGING_LIBDIR}/cmake/HailoRT
    # allow linkage against pybind11
    export PYTHON_INCLUDE_DIRS=${STAGING_INCDIR}/python${PYTHON_BASEVERSION}
    # define the toolchain file -- cmake.bbclass generates it in WORKDIR, and
    # since scarthgap UNPACKDIR is a separate directory (WORKDIR/sources-unpack)
    export CMAKE_TOOLCHAIN_FILE=${WORKDIR}/toolchain.cmake
}

# Move the package out of site-packages and turn the hailo CLI into hailo10,
# which finds it there. Plain 'hailo' stays with pyhailort, for the Hailo-8.
do_install:append() {
    install -d ${D}${HAILORT10_SITE_PACKAGES}
    mv ${D}${PYTHON_SITEPACKAGES_DIR}/* ${D}${HAILORT10_SITE_PACKAGES}/
    rmdir --ignore-fail-on-non-empty -p ${D}${PYTHON_SITEPACKAGES_DIR}

    if [ -f ${D}${bindir}/hailo ]; then
        sed -e '1s|^#!.*|#!/usr/bin/env python3|' \
            -e "1a import sys; sys.path.insert(0, '${HAILORT10_SITE_PACKAGES}')" \
            ${D}${bindir}/hailo > ${D}${bindir}/hailo10
        chmod 0755 ${D}${bindir}/hailo10
        rm ${D}${bindir}/hailo
    fi
}

FILES:${PN} += "${HAILORT10_SITE_PACKAGES} ${bindir}/hailo10"

# prevents the following error:
# pyhailort-... do_package: QA Issue: File '..._pyhailort...so' from pyhailort was already stripped, this will prevent future debugging! [already-stripped]
INSANE_SKIP:${PN} += "already-stripped"

# Git sources unpack to ${UNPACKDIR}/${BB_GIT_DEFAULT_DESTSUFFIX}: wrynose's
# bitbake.conf sets that to ${BP} (and its insane check rejects a literal
# S = "${UNPACKDIR}/${BB_GIT_DEFAULT_DESTSUFFIX}"); scarthgap/walnascar do not define it and unpack to
# "git", which the default below matches.
BB_GIT_DEFAULT_DESTSUFFIX ?= "git"

# CMake 4 (wrynose) dropped compatibility with cmake_minimum_required < 3.5,
# which the bundled third-party sources still declare; see pyhailort_4.23.0.bb.
export CMAKE_POLICY_VERSION_MINIMUM = "3.5"

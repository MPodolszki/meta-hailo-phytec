DESCRIPTION = "libhailort - hailo's API for running inference on the Hailo-10H/15/Mars chips \
               (HailoRT master branch, see hailo-ai/hailort README: master no longer supports \
               Hailo-8). Recipe/package name is libhailort10 purely so bitbake can carry this \
               alongside the Hailo-8 build (libhailort_4.23.0.bb, PN libhailort) as two separate \
               recipes; phytec-hailo-image.bb's HAILO_CHIP flag ever only pulls in ONE of the two \
               into a given image, so the installed files use the same canonical libhailort.so / \
               ${includedir}/hailort / cmake/HailoRT names either way, matching upstream Hailo \
               documentation and example apps. \
               the recipe compiles libhailort and copies it on the target device's root file system"

LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://hailort/LICENSE;md5=800c77403398cedcbbbcd86d37f5e0ff \
                    file://hailort/LICENSE-3RD-PARTY.md;md5=eb78bffb175a3f2be317bb4c45fedecf"

SRC_URI = "git://git@github.com/hailo-ai/hailort.git;protocol=https;branch=master"
SRCREV = "d503417f2a0db186a838390fb08690c4ea0f415e"

S = "${UNPACKDIR}/${BB_GIT_DEFAULT_DESTSUFFIX}"

inherit hailort-base
OECMAKE_TARGET_COMPILE = "libhailort"
HAILORT_INCLUDE_STAGING_DIR = "${D}${includedir}"
HAILORT_EXPORT_DIR = "${D}${libdir}/cmake/HailoRT"
RDEPENDS:${PN} += "libatomic"

do_install:append() {
  install -d ${D}${libdir}
  install -m 0755 ${LIB_SRC_DIR}/libhailort.so.${PV} ${D}${libdir}
  ln -s -r ${D}${libdir}/libhailort.so.${PV} ${D}${libdir}/libhailort.so

  install -d ${HAILORT_INCLUDE_STAGING_DIR}
  cp -r ${S}/hailort/libhailort/include/* ${HAILORT_INCLUDE_STAGING_DIR}/

  install -d ${HAILORT_EXPORT_DIR}
  # Only the exported config files - cmake_install.cmake carries build paths (buildpaths QA)
  install -m 0644 ${B}/hailort/libhailort/src/HailoRTConfig.cmake ${B}/hailort/libhailort/src/HailoRTConfigVersion.cmake ${HAILORT_EXPORT_DIR}
  install -m 0644 ${B}/hailort/libhailort/src/CMakeFiles/Export/**/*.cmake ${HAILORT_EXPORT_DIR}
}

FILES:${PN} += "${libdir}/libhailort.so.${PV}"
FILES:${PN}-dev += "${includedir}/hailort ${includedir}/hailort/* ${libdir}/libhailort.so"

# debian.bbclass names these after libhailort.so, i.e. libhailort-dev etc.,
# the same as the Hailo-8 recipe's. Keep the recipe name so both can be built
# for one machine (phytec-accelerator-image ships both runtimes).
DEBIAN_NOAUTONAME:${PN}-dev = "1"
DEBIAN_NOAUTONAME:${PN}-dbg = "1"
DEBIAN_NOAUTONAME:${PN}-src = "1"
DEBIAN_NOAUTONAME:${PN}-staticdev = "1"
DEBIAN_NOAUTONAME:${PN}-doc = "1"
DEBIAN_NOAUTONAME:${PN}-locale = "1"

# Git sources unpack to ${UNPACKDIR}/${BB_GIT_DEFAULT_DESTSUFFIX}: wrynose's
# bitbake.conf sets that to ${BP} (and its insane check rejects a literal
# S = "${UNPACKDIR}/${BB_GIT_DEFAULT_DESTSUFFIX}"); scarthgap/walnascar do not define it and unpack to
# "git", which the default below matches.
BB_GIT_DEFAULT_DESTSUFFIX ?= "git"

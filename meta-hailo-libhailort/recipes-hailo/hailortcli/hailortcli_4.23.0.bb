DESCRIPTION = "hailortcli - command line utility wrapper for libhailort operations on Hailo-8/8L/8R \
               (fw controls, measurements, inference and more). Kept as hailortcli (not \
               hailort8cli) so it matches existing Hailo-8 documentation and scripts - the \
               Hailo-10/15 build is the one renamed to hailort10cli instead \
               (hailort10cli_5.3.0.bb)."

LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://hailort/LICENSE;md5=ed57bbf10be0c74ecf2c80710208b2b3 \
                    file://hailort/LICENSE-3RD-PARTY.md;md5=87f8edc8e3d5342f8b0614df5bae3b58"

SRC_URI = "git://git@github.com/hailo-ai/hailort.git;protocol=https;branch=hailo8"
SRCREV = "08f088d3b443c7846af067269ce998c6d5d91449"

S = "${UNPACKDIR}/${BB_GIT_DEFAULT_DESTSUFFIX}"

inherit hailort-base

RDEPENDS:${PN} += "libhailort"
OECMAKE_TARGET_COMPILE = "hailortcli"

do_install:append() {
  install -d ${D}${bindir}
  install -m 0755 ${BIN_SRC_DIR}/hailortcli ${D}${bindir}
}

FILES:${PN} += "${bindir}/hailortcli"

# Git sources unpack to ${UNPACKDIR}/${BB_GIT_DEFAULT_DESTSUFFIX}: wrynose's
# bitbake.conf sets that to ${BP} (and its insane check rejects a literal
# S = "${UNPACKDIR}/${BB_GIT_DEFAULT_DESTSUFFIX}"); scarthgap/walnascar do not define it and unpack to
# "git", which the default below matches.
BB_GIT_DEFAULT_DESTSUFFIX ?= "git"
